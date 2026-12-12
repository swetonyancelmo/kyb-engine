package br.com.kyb.kyb_engine.domain.rules;

import br.com.kyb.kyb_engine.domain.model.CompanySnapshot;
import br.com.kyb.kyb_engine.domain.model.RuleFinding;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@Order(4)
public class MinimumCapitalRule implements RiskRule {

    private static final BigDecimal MINIMUM_RECOMMENDED_CAPITAL = new BigDecimal("10000.00");

    @Override
    public Optional<RuleFinding> evaluate(CompanySnapshot snapshot) {
        BigDecimal capital = snapshot.shareCapital();
        if (capital == null || capital.compareTo(MINIMUM_RECOMMENDED_CAPITAL) < 0) {
            return Optional.of(new RuleFinding(
                    25,
                    false,
                    "Capital social inferior ao patamar mínimo recomendado de R$ 10.000,00"
            ));
        }

        return Optional.empty();
    }
}
