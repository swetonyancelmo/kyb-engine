package br.com.kyb.kyb_engine.domain.rules;

import br.com.kyb.kyb_engine.domain.model.CompanySnapshot;
import br.com.kyb.kyb_engine.domain.model.RuleFinding;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Component
@Order(2)
public class CompanyAgeRule implements RiskRule{

    private final Clock clock;

    public CompanyAgeRule(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Optional<RuleFinding> evaluate(CompanySnapshot snapshot) {
        LocalDate openingDate = snapshot.openingDate();
        if (openingDate == null) {
            return Optional.of(new RuleFinding(40, false, "Data de abertura não informada pela Receita"));
        }

        long monthsActive = ChronoUnit.MONTHS.between(openingDate, LocalDate.now(clock));

        if (monthsActive < 6) {
            return Optional.of(new RuleFinding(
                    50,
                    false,
                    "Empresa recém-constituída (" + monthsActive + " meses de atividade; mínimo recomendado: 6 meses)"
            ));
        }

        if (monthsActive < 24) {
            return Optional.of(new RuleFinding(
                    20,
                    false,
                    "Empresa com menos de 2 anos de operação (" + monthsActive + " meses)"
            ));
        }

        return Optional.empty();
    }
}
