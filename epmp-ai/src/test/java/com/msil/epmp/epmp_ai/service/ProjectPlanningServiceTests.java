package com.msil.epmp.epmp_ai.service;

import com.msil.epmp.epmp_ai.adapter.PlanningDraftStore;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.Brief;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.Generation;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.Wbs;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.WorkPackage;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ProjectPlanningServiceTests {

    private static final String PHASE = """
            {"title":"Discovery","deliverable":"Scope","start":0,"end":40,
             "work":[{"title":"Requirements","deliverable":"Baseline","start":50,"end":100}]}""";
    private static final Brief PROJECT = new Brief("Portal", "Review supplier onboarding requirements.",
            LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-31"));

    private final PlanningDraftStore store = mock(PlanningDraftStore.class);

    @Test
    void framesSplitChunksAndSavesTheValidatedRowsBeforeCompletion() {
        List<ServerSentEvent<Object>> events = generate("[" + PHASE.substring(0, 20),
                PHASE.substring(20), "]");

        assertThat(events).extracting(ServerSentEvent::event).containsExactly("started", "row", "row", "complete");
        var saved = ArgumentCaptor.forClass(Wbs.class);
        verify(store).save(saved.capture());
        Generation completion = (Generation) events.getLast().data();
        assertThat(saved.getValue().id()).isEqualTo(completion.id());
        assertThat(completion.rowCount()).isEqualTo(2);
        assertThat(saved.getValue().rows()).extracting(WorkPackage::code).containsExactly("1", "1.1");
        assertThat(saved.getValue().rows().getLast().startDate()).isEqualTo("2026-12-07");
        assertThat(saved.getValue().rows().getLast().endDate()).isEqualTo("2026-12-13");
    }

    @Test
    void reportsAnInvalidChildWithoutSavingThePartialDraft() {
        List<ServerSentEvent<Object>> events = generate("[" + PHASE + ",",
                PHASE.replace("\"end\":100", "\"end\":101") + "]");

        assertThat(events).extracting(ServerSentEvent::event).containsExactly("started", "row", "row", "error");
        verifyNoInteractions(store);
    }

    private List<ServerSentEvent<Object>> generate(String... chunks) {
        ChatClient chat = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(chat.prompt().options(any()).system(anyString()).user(anyString()).stream().content())
                .thenReturn(Flux.fromArray(chunks));
        PromptService prompts = mock(PromptService.class);
        when(prompts.fetchInstruction("WBS")).thenReturn("Draft the WBS.");

        try (var validators = Validation.buildDefaultValidatorFactory()) {
            var service = new ProjectPlanningService(chat, prompts, store,
                    JsonMapper.builder().build(), validators.getValidator());
            return service.generateWbs(PROJECT).collectList().block(Duration.ofSeconds(5));
        }
    }
}
