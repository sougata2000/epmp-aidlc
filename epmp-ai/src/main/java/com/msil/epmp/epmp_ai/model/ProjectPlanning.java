package com.msil.epmp.epmp_ai.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class ProjectPlanning {

    private ProjectPlanning() {
    }

    public record Brief(
            @NotBlank @Size(max = 120) String projectName,
            @NotBlank @Size(max = 4000) String description,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate) {
    }

    public record RiskRequest(@Valid Brief project, UUID wbsId) {
    }

    public record WorkPackage(String code, String title, String deliverable, LocalDate startDate, LocalDate endDate) {
    }

    public enum Rating {
        LOW, MEDIUM, HIGH
    }

    public record Risk(String code, String description, Rating likelihood, Rating impact, String mitigation,
                       String wbsCode) {
    }

    public record Wbs(UUID id, Brief project, List<WorkPackage> rows) {
    }

    public record RiskRegister(UUID id, Brief project, UUID wbsId, List<Risk> rows) {
    }

    public record Generation(UUID id, int rowCount) {
    }
}
