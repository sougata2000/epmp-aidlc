package com.msil.epmp.epmp_ai.service;

import com.msil.epmp.epmp_ai.adapter.PlanningDraftStore;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.Brief;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.Generation;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.Rating;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.Risk;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.RiskRegister;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.Wbs;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.WorkPackage;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.stream.Collectors;

@Service
public class ProjectPlanningService {

    private static final Logger LOG = LoggerFactory.getLogger(ProjectPlanningService.class);
    private static final Duration GENERATION_TIMEOUT = Duration.ofSeconds(150);
    private static final int MAX_PHASES = 6;
    private static final int MAX_RISKS = 12;
    private static final String WORK_SCHEMA = """
            {
              "type": "object",
              "properties": {
                "title": {"type":"string", "minLength":1, "maxLength":120},
                "deliverable": {"type":"string", "minLength":1, "maxLength":240},
                "start": {"type":"integer", "minimum":0, "maximum":100},
                "end": {"type":"integer", "minimum":0, "maximum":100}
              },
              "required": ["title", "deliverable", "start", "end"],
              "additionalProperties": false
            }
            """;
    private static final String RISK_SCHEMA = """
            {
              "type": "object",
              "properties": {
                "description": {"type":"string", "minLength":1, "maxLength":180},
                "likelihood": {"enum":["LOW", "MEDIUM", "HIGH"]},
                "impact": {"enum":["LOW", "MEDIUM", "HIGH"]},
                "mitigation": {"type":"string", "minLength":1, "maxLength":300},
                "wbs": {"type":"string"}
              },
              "required": ["description", "likelihood", "impact", "mitigation", "wbs"],
              "additionalProperties": false
            }
            """;

    private final ChatClient chatClient;
    private final PromptService prompts;
    private final PlanningDraftStore store;
    private final ObjectMapper mapper;
    private final Validator validator;
    private final ObjectNode wbsSchema;

    public ProjectPlanningService(ChatClient chatClient, PromptService prompts, PlanningDraftStore store,
            ObjectMapper mapper, Validator validator) {
        this.chatClient = chatClient;
        this.prompts = prompts;
        this.store = store;
        this.mapper = mapper;
        this.validator = validator;

        ObjectNode work = (ObjectNode) mapper.readTree(WORK_SCHEMA);
        ObjectNode phase = work.deepCopy();
        phase.withObjectProperty("properties").set("work", arraySchema(work, 4));
        phase.withArrayProperty("required").add("work");
        wbsSchema = arraySchema(phase, MAX_PHASES);
    }

    public Optional<Wbs> findWbs(UUID id) {
        return store.findWbs(id);
    }

    public Optional<RiskRegister> findRisks(UUID id) {
        return store.findRisks(id);
    }

    public Flux<ServerSentEvent<Object>> generateWbs(Brief project) {
        return Flux.defer(() -> {
            UUID id = UUID.randomUUID();
            List<List<WorkPackage>> phases = new ArrayList<>();
            return generate(id, "WBS", Map.of("project", project), wbsSchema, ProposedPhase.class, phase -> {
                if (phases.size() >= MAX_PHASES) {
                    throw new InvalidPlanningOutput("WBS has too many phases");
                }
                String code = Integer.toString(phases.size() + 1);
                WorkPackage parent = schedule(code, phase.title(), phase.deliverable(), phase.start(), phase.end(),
                        project.startDate(), project.endDate());
                List<WorkPackage> rows = new ArrayList<>();
                rows.add(parent);
                for (ProposedWork work : phase.work()) {
                    rows.add(schedule(code + "." + rows.size(), work.title(), work.deliverable(),
                            work.start(), work.end(), parent.startDate(), parent.endDate()));
                }
                phases.add(rows);
                return rows;
            }, () -> {
                var rows = phases.stream().flatMap(List::stream).toList();
                if (rows.isEmpty()) {
                    throw new InvalidPlanningOutput("WBS has no phases");
                }
                store.save(new Wbs(id, project, rows));
                return rows.size();
            });
        });
    }

    public Flux<ServerSentEvent<Object>> generateRisks(Brief project, Wbs wbs) {
        Map<String, Object> input = wbs == null ? Map.of("project", project)
                : Map.of("project", project, "workBreakdown", wbs.rows());
        List<String> workCodes = wbs == null ? List.of() : wbs.rows().stream().map(WorkPackage::code).toList();
        ObjectNode riskItem = (ObjectNode) mapper.readTree(RISK_SCHEMA);
        var codes = riskItem.withObjectProperty("properties").withObjectProperty("wbs").putArray("enum");
        codes.add("project");
        workCodes.forEach(codes::add);
        ObjectNode schema = arraySchema(riskItem, MAX_RISKS);

        return Flux.defer(() -> {
            UUID id = UUID.randomUUID();
            List<Risk> rows = new ArrayList<>();
            return generate(id, "RISKS", input, schema, ProposedRisk.class, candidate -> {
                String wbsCode = candidate.wbs().equals("project") ? null : candidate.wbs();
                if (rows.size() >= MAX_RISKS || (wbsCode != null && !workCodes.contains(wbsCode))) {
                    throw new InvalidPlanningOutput("Invalid risk count or WBS reference");
                }
                Risk risk = new Risk("R-" + (rows.size() + 1), candidate.description(), candidate.likelihood(),
                        candidate.impact(), candidate.mitigation(), wbsCode);
                rows.add(risk);
                return List.of(risk);
            }, () -> {
                if (rows.isEmpty()) {
                    throw new InvalidPlanningOutput("Risk output has no rows");
                }
                store.save(new RiskRegister(id, project, wbs == null ? null : wbs.id(), List.copyOf(rows)));
                return rows.size();
            });
        });
    }

    private <T> Flux<ServerSentEvent<Object>> generate(UUID id, String operation, Map<String, Object> input,
            ObjectNode schema, Class<T> type, Function<T, List<?>> prepareRows, IntSupplier persist) {
        Flux<String> content = Flux.defer(() -> {
            long deadline = System.nanoTime() + GENERATION_TIMEOUT.toNanos();
            return chatClient.prompt()
                    .options(OllamaChatOptions.builder().format(schema).temperature(0.0))
                    .system(prompts.fetchInstruction(operation))
                    .user(mapper.writeValueAsString(input))
                    .stream()
                    .content()
                    .timeout(Mono.delay(GENERATION_TIMEOUT), chunk -> Mono.delay(
                            Duration.ofNanos(Math.max(0, deadline - System.nanoTime()))));
        });

        Flux<ServerSentEvent<Object>> rows = ModelJsonArray.frame(content)
                .map(item -> parse(item, type))
                .concatMapIterable(prepareRows)
                .map(row -> event("row", row));

        return Flux.just(event("started", Map.of("id", id)))
                .concatWith(rows)
                .concatWith(Mono.fromCallable(() -> event("complete", new Generation(id, persist.getAsInt())))
                        .subscribeOn(Schedulers.boundedElastic()))
                .onErrorResume(exception -> {
                    LOG.warn("Planning generation {} ({}) failed: {}", id, operation,
                            exception instanceof InvalidPlanningOutput
                                    ? exception.getMessage() : exception.getClass().getSimpleName());
                    return Mono.just(event("error", Map.of("message",
                            "Could not finish this draft. Please try generating it again.")));
                });
    }

    private ObjectNode arraySchema(ObjectNode item, int maxItems) {
        ObjectNode schema = mapper.createObjectNode();
        schema.put("type", "array");
        schema.put("minItems", 1);
        schema.put("maxItems", maxItems);
        schema.set("items", item);
        return schema;
    }

    private <T> T parse(String item, Class<T> type) {
        T value = mapper.readerFor(type).with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).readValue(item);
        var violations = validator.validate(value);
        if (!violations.isEmpty()) {
            String fields = violations.stream().map(violation -> violation.getPropertyPath().toString())
                    .distinct().sorted().collect(Collectors.joining(", "));
            throw new InvalidPlanningOutput("Planning output has invalid fields: " + fields);
        }
        return value;
    }

    private static WorkPackage schedule(String code, String title, String deliverable, int start, int end,
            LocalDate windowStart, LocalDate windowEnd) {
        if (end < start) {
            throw new InvalidPlanningOutput("Work package ends before it starts");
        }
        long days = ChronoUnit.DAYS.between(windowStart, windowEnd);
        return new WorkPackage(code, title, deliverable,
                windowStart.plusDays(Math.round(days * start / 100.0)),
                windowStart.plusDays(Math.round(days * end / 100.0)));
    }

    private record ProposedPhase(
            @NotBlank @Size(max = 120) String title,
            @NotBlank @Size(max = 240) String deliverable,
            @NotNull @Min(0) @Max(100) Integer start,
            @NotNull @Min(0) @Max(100) Integer end,
            @NotNull @Size(min = 1, max = 4) List<@NotNull @Valid ProposedWork> work) {
    }

    private record ProposedWork(
            @NotBlank @Size(max = 120) String title,
            @NotBlank @Size(max = 240) String deliverable,
            @NotNull @Min(0) @Max(100) Integer start,
            @NotNull @Min(0) @Max(100) Integer end) {
    }

    private record ProposedRisk(
            @NotBlank @Size(max = 180) String description,
            @NotNull Rating likelihood,
            @NotNull Rating impact,
            @NotBlank @Size(max = 300) String mitigation,
            @NotBlank String wbs) {
    }

    private static final class InvalidPlanningOutput extends IllegalStateException {
        private InvalidPlanningOutput(String message) {
            super(message);
        }
    }

    private static ServerSentEvent<Object> event(String name, Object value) {
        return ServerSentEvent.builder(value).event(name).build();
    }
}
