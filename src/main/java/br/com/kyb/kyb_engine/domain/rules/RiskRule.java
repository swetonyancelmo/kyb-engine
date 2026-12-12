package br.com.kyb.kyb_engine.domain.rules;

import br.com.kyb.kyb_engine.domain.model.CompanySnapshot;
import br.com.kyb.kyb_engine.domain.model.RuleFinding;

import java.util.Optional;

public interface RiskRule {
    Optional<RuleFinding> evaluate(CompanySnapshot snapshot);
}
