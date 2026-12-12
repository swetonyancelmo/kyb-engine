package br.com.kyb.kyb_engine.application.service;

import br.com.kyb.kyb_engine.domain.model.CompanySnapshot;
import br.com.kyb.kyb_engine.domain.model.OnboardingStatus;
import br.com.kyb.kyb_engine.domain.model.RiskVerdict;
import br.com.kyb.kyb_engine.domain.model.RuleFinding;
import br.com.kyb.kyb_engine.domain.rules.RiskRule;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RiskEvaluationService {

    private static final int MANUAL_REVIEW_THRESHOLD = 50;

    private final List<RiskRule> rules;

    public RiskEvaluationService(List<RiskRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public RiskVerdict evaluate(CompanySnapshot snapshot) {
        List<RuleFinding> findings = rules.stream()
                .map(rule -> rule.evaluate(snapshot))
                .flatMap(Optional::stream)
                .toList();

        int totalScore = findings.stream()
                .mapToInt(RuleFinding::points)
                .sum();

        boolean hasHardReject = findings.stream()
                .anyMatch(RuleFinding::hardReject);

        OnboardingStatus status;
        if (hasHardReject) {
            status = OnboardingStatus.REJECTED;
        } else if (totalScore >= MANUAL_REVIEW_THRESHOLD) {
            status = OnboardingStatus.MANUAL_REVIEW;
        } else {
            status = OnboardingStatus.APPROVED;
        }

        List<String> reasons = findings.isEmpty()
                ? List.of("Nenhum fator de risco identificado na análise automatizada")
                : findings.stream().map(RuleFinding::reason).toList();

        return new RiskVerdict(status, totalScore, reasons);
    }

}
