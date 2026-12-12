package br.com.kyb.kyb_engine.domain.rules;

import br.com.kyb.kyb_engine.domain.model.CompanySnapshot;
import br.com.kyb.kyb_engine.domain.model.RuleFinding;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(1)
public class RegistrationStatusRule implements RiskRule {

    @Override
    public Optional<RuleFinding> evaluate(CompanySnapshot snapshot) {
        String status = snapshot.registrationStatus();
        if (status == null || !status.trim().equalsIgnoreCase("ATIVA")) {
            String formatted = (status == null || status.isBlank()) ? "NÃO INFORMADA" : status.toUpperCase();
            return Optional.of(new RuleFinding(
                    100,
                    true,
                    "Situação cadastral irregular na Receita Federal: " + formatted
            ));
        }

        return Optional.empty();
    }
}
