package br.com.kyb.kyb_engine.domain.port;

import br.com.kyb.kyb_engine.domain.model.CompanySnapshot;

public interface CnpjProviderPort {
    CompanySnapshot fetchByCnpj(String cleanCnpj);
}
