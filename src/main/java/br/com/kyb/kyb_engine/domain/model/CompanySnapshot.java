package br.com.kyb.kyb_engine.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CompanySnapshot(
        String cnpj,
        String legalName,
        String tradeName,
        String registrationStatus,
        LocalDate openingDate,
        Integer mainCnae,
        String mainCnaeDescription,
        BigDecimal shareCapital,
        String state,
        String city,
        List<Partner> partners,
        String sourceProvider
) {
    public CompanySnapshot {
        partners = partners != null ? List.copyOf(partners) : List.of();
    }

    public record Partner(String name, String qualification) {}
}
