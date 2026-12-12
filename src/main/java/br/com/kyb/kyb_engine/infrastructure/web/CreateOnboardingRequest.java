package br.com.kyb.kyb_engine.infrastructure.web;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public record CreateOnboardingRequest(
        @NotBlank(message = "O campo cnpj é obrigatório") String cnpj,
        @URL(message = "callbackUrl deve ser uma URL válida") String callbackUrl
) {
}
