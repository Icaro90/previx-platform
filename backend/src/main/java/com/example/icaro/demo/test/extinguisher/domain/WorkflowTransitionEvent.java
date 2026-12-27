package com.example.icaro.demo.test.extinguisher.domain;

import java.time.Instant;

public record WorkflowTransitionEvent(Long id, WorkflowStage fromStage, WorkflowStage toStage,
                                      String actor, Instant occurredAt,
                                      String responsibleName, String note) {
    public WorkflowTransitionEvent {
        if (fromStage == null || toStage == null || actor == null || actor.isBlank() || occurredAt == null) {
            throw new IllegalArgumentException("Workflow event stages, actor and time are required.");
        }
        actor = actor.trim();
        responsibleName = clean(responsibleName);
        note = clean(note);
        if (actor.length() > 120 || (responsibleName != null && responsibleName.length() > 120)
                || (note != null && note.length() > 1000)) {
            throw new IllegalArgumentException("Workflow event text exceeds the supported length.");
        }
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
