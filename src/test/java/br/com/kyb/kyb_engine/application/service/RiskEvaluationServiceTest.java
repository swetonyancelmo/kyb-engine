package br.com.kyb.kyb_engine.application.service;

import br.com.kyb.kyb_engine.domain.model.CompanySnapshot;
import br.com.kyb.kyb_engine.domain.model.OnboardingStatus;
import br.com.kyb.kyb_engine.domain.model.RiskVerdict;
import br.com.kyb.kyb_engine.domain.rules.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RiskEvaluationServiceTest {

    private RiskEvaluationService evaluationService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-12T10:00:00Z"), ZoneOffset.UTC);
        List<RiskRule> rules = List.of(
                new RegistrationStatusRule(),
                new CompanyAgeRule(fixedClock),
                new RestrictedCnaeRule(),
                new MinimumCapitalRule()
        );
        evaluationService = new RiskEvaluationService(rules);
    }

    @Test
    void shouldApproveMatureActiveCompanyWithHealthyCapital() {
        CompanySnapshot snapshot = buildSnapshot("ATIVA", LocalDate.of(2020, 1, 10), 6201501, new BigDecimal("150000.00"));

        RiskVerdict verdict = evaluationService.evaluate(snapshot);

        assertEquals(OnboardingStatus.APPROVED, verdict.status());
        assertEquals(0, verdict.totalScore());
        assertEquals(1, verdict.reasons().size());
    }

    @Test
    void shouldRejectImmediatelyWhenCompanyIsNotActive() {
        CompanySnapshot snapshot = buildSnapshot("BAIXADA", LocalDate.of(2015, 5, 1), 6201501, new BigDecimal("500000.00"));

        RiskVerdict verdict = evaluationService.evaluate(snapshot);

        assertEquals(OnboardingStatus.REJECTED, verdict.status());
        assertTrue(verdict.reasons().getFirst().contains("BAIXADA"));
    }

    @Test
    void shouldSendToManualReviewWhenCompanyIsNewerThanSixMonths() {
        CompanySnapshot snapshot = buildSnapshot("ATIVA", LocalDate.of(2026, 9, 1), 6201501, new BigDecimal("50000.00"));

        RiskVerdict verdict = evaluationService.evaluate(snapshot);

        assertEquals(OnboardingStatus.MANUAL_REVIEW, verdict.status());
        assertEquals(50, verdict.totalScore());
    }

    @Test
    void shouldAccumulatePointsAcrossModerateRisksIntoManualReview() {
        // 14 meses (20 pts) + capital baixo (25 pts) + CNAE sensível (45 pts) = 90 pts
        CompanySnapshot snapshot = buildSnapshot("ATIVA", LocalDate.of(2025, 10, 1), 6499999, new BigDecimal("2000.00"));

        RiskVerdict verdict = evaluationService.evaluate(snapshot);

        assertEquals(OnboardingStatus.MANUAL_REVIEW, verdict.status());
        assertEquals(90, verdict.totalScore());
        assertEquals(3, verdict.reasons().size());
    }

    private CompanySnapshot buildSnapshot(String status, LocalDate openingDate, int cnae, BigDecimal capital) {
        return new CompanySnapshot(
                "00000000000191",
                "EMPRESA TESTE LTDA",
                "TESTE",
                status,
                openingDate,
                cnae,
                "Desenvolvimento de software",
                capital,
                "PE",
                "Recife",
                List.of(),
                "BRASIL_API"
        );
    }

}
