package br.com.kyb.kyb_engine.application.service;

import br.com.kyb.kyb_engine.domain.exception.CnpjNotFoundException;
import br.com.kyb.kyb_engine.domain.exception.InvalidCnpjException;
import br.com.kyb.kyb_engine.domain.model.CompanySnapshot;
import br.com.kyb.kyb_engine.domain.model.OnboardingStatus;
import br.com.kyb.kyb_engine.domain.model.RiskVerdict;
import br.com.kyb.kyb_engine.domain.port.CnpjProviderPort;
import br.com.kyb.kyb_engine.domain.validation.CnpjValidator;
import br.com.kyb.kyb_engine.infrastructure.persistence.OnboardingEntity;
import br.com.kyb.kyb_engine.infrastructure.persistence.OnboardingRepository;
import br.com.kyb.kyb_engine.infrastructure.web.CreateOnboardingRequest;
import br.com.kyb.kyb_engine.infrastructure.web.OnboardingResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.List;

@Service
public class OnboardingService {

    private final CnpjProviderPort cnpjProvider;
    private final RiskEvaluationService riskEvaluationService;
    private final OnboardingRepository repository;

    public OnboardingService(
            CnpjProviderPort cnpjProvider,
            RiskEvaluationService riskEvaluationService,
            OnboardingRepository repository
    ) {
        this.cnpjProvider = cnpjProvider;
        this.riskEvaluationService = riskEvaluationService;
        this.repository = repository;
    }

    @Transactional
    public OnboardingResponse create(CreateOnboardingRequest request) {
        String cleanCnpj = CnpjValidator.sanitize(request.cnpj());
        if (!CnpjValidator.isValid(request.cnpj())) {
            throw new InvalidCnpjException("CNPJ inválido: " + request.cnpj());
        }

        CompanySnapshot snapshot = cnpjProvider.fetchByCnpj(cleanCnpj);
        RiskVerdict verdict = riskEvaluationService.evaluate(snapshot);

        OnboardingEntity entity = new OnboardingEntity(
                cleanCnpj,
                snapshot.legalName(),
                verdict.status(),
                verdict.totalScore(),
                verdict.reasons(),
                request.callbackUrl(),
                snapshot
        );

        OnboardingEntity saved = repository.save(entity);
        return OnboardingResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public OnboardingResponse findById(UUID id) {
        return repository.findById(id)
                .map(OnboardingResponse::from)
                .orElseThrow(() -> new CnpjNotFoundException("Solicitação de onboarding não encontrada: " + id));
    }
}
