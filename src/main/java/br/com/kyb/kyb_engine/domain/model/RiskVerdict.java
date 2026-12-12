package br.com.kyb.kyb_engine.domain.model;

import java.util.List;

public record RiskVerdict(
        OnboardingStatus status,
        int totalScore,
        List<String> reasons
) {
    public RiskVerdict {
        reasons = reasons != null ? List.copyOf(reasons) : List.of();
    }
}
