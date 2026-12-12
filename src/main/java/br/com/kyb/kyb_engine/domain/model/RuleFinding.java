package br.com.kyb.kyb_engine.domain.model;

public record RuleFinding(
        int points,
        boolean hardReject,
        String reason
) {
}
