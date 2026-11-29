package com.msil.epmp.epmp_ai.controller;

import com.msil.epmp.epmp_ai.model.ProjectPlanning.Brief;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.RiskRegister;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.RiskRequest;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.Wbs;
import com.msil.epmp.epmp_ai.service.ProjectPlanningService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ai")
public class ProjectPlanningController {

    private final ProjectPlanningService planning;

    public ProjectPlanningController(ProjectPlanningService planning) {
        this.planning = planning;
    }

    @PostMapping(path = "/wbs", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<Flux<ServerSentEvent<Object>>> generateWbs(@Valid @RequestBody Brief brief) {
        validateDates(brief);
        return stream(planning.generateWbs(brief));
    }

    @PostMapping(path = "/risks", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<Flux<ServerSentEvent<Object>>> generateRisks(@Valid @RequestBody RiskRequest request) {
        if ((request.project() == null) == (request.wbsId() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Supply either a project or a WBS ID.");
        }
        if (request.wbsId() != null) {
            Wbs wbs = requireWbs(request.wbsId());
            return stream(planning.generateRisks(wbs.project(), wbs));
        }
        validateDates(request.project());
        return stream(planning.generateRisks(request.project(), null));
    }

    @GetMapping(path = "/wbs/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Wbs> getWbs(@PathVariable UUID id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(requireWbs(id));
    }

    @GetMapping(path = "/risks/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RiskRegister> getRisks(@PathVariable UUID id) {
        RiskRegister risks = planning.findRisks(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Risk draft not found."));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(risks);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> handleStatus(ResponseStatusException exception) {
        return problem(HttpStatus.valueOf(exception.getStatusCode().value()), exception.getReason());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException exception) {
        var field = exception.getBindingResult().getFieldError();
        String detail = field == null ? "Check the project details."
                : "Check " + field.getField() + ": " + field.getDefaultMessage() + ".";
        return problem(HttpStatus.BAD_REQUEST, detail);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleMalformedRequest() {
        return problem(HttpStatus.BAD_REQUEST, "Use valid JSON with dates in YYYY-MM-DD format and UUIDs for IDs.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> handleInvalidId() {
        return problem(HttpStatus.BAD_REQUEST, "Draft ID must be a UUID.");
    }

    private Wbs requireWbs(UUID id) {
        return planning.findWbs(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "WBS draft not found."));
    }

    private static void validateDates(Brief brief) {
        if (brief.startDate().getYear() < 1 || brief.endDate().getYear() > 9999
                || brief.endDate().isBefore(brief.startDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Use dates between year 0001 and 9999 with an end date on or after the start date.");
        }
    }

    private static ResponseEntity<ProblemDetail> problem(HttpStatus status, String detail) {
        return ResponseEntity.status(status).cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(ProblemDetail.forStatusAndDetail(status, detail));
    }

    private static ResponseEntity<Flux<ServerSentEvent<Object>>> stream(Flux<ServerSentEvent<Object>> events) {
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_EVENT_STREAM)
                .header("X-Accel-Buffering", "no")
                .cacheControl(CacheControl.noStore().noTransform())
                .body(events);
    }
}
