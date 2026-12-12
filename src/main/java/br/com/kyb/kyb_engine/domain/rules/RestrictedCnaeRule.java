package br.com.kyb.kyb_engine.domain.rules;

import br.com.kyb.kyb_engine.domain.model.CompanySnapshot;
import br.com.kyb.kyb_engine.domain.model.RuleFinding;
import org.apache.tomcat.util.digester.Rule;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

@Component
@Order(3)
public class RestrictedCnaeRule implements RiskRule {

    private static final Set<Integer> HIGH_RISK_CNAES = Set.of(
            6499999, // Outras atividades de serviços financeiros não especificadas
            6619399, // Outras atividades auxiliares dos serviços financeiros
            9200301, // Casas de bingo e exploração de jogos de azar
            4681801  // Comércio atacadista de álcool carburante, biodiesel e combustíveis
    );

    @Override
    public Optional<RuleFinding> evaluate(CompanySnapshot snapshot) {
        Integer mainCnae = snapshot.mainCnae();
        if (mainCnae != null && HIGH_RISK_CNAES.contains(mainCnae)) {
            return Optional.of(new RuleFinding(
                    45,
                    false,
                    "CNAE principal sujeito a diligência regulatória reforçada: " + mainCnae
            ));
        }
        return Optional.empty();
    }
}
