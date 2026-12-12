package br.com.kyb.kyb_engine.infrastructure.web;

import br.com.kyb.kyb_engine.domain.model.CompanySnapshot;
import br.com.kyb.kyb_engine.domain.model.OnboardingStatus;
import br.com.kyb.kyb_engine.infrastructure.persistence.OnboardingEntity;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OnboardingResponse(
        UUID id,
        String cnpj,
        String companyName,
        OnboardingStatus status,
        int riskScore,
        List<String> riskReasons,
        CompanySnapshot companyData,
        Instant createdAt
) {
    public static OnboardingResponse from(OnboardingEntity entity) {
        return new OnboardingResponse(
                entity.getId(),
                entity.getCnpj(),
                entity.getCompanyName(),
                entity.getStatus(),
                entity.getRiskScore(),
                entity.getRiskReasons(),
                entity.getRawSnapshot(),
                entity.getCreatedAt()
        );
    }
}
