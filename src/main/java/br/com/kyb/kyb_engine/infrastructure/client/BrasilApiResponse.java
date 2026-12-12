package br.com.kyb.kyb_engine.infrastructure.client;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BrasilApiResponse(
        String cnpj,
        @JsonProperty("razao_social") String razaoSocial,
        @JsonProperty("nome_fantasia") String nomeFantasia,
        @JsonProperty("descricao_situacao_cadastral") String descricaoSituacaoCadastral,
        @JsonProperty("data_inicio_atividade") LocalDate dataInicioAtividade,
        @JsonProperty("cnae_fiscal") Integer cnaeFiscal,
        @JsonProperty("cnae_fiscal_descricao") String cnaeFiscalDescricao,
        @JsonProperty("capital_social") BigDecimal capitalSocial,
        String uf,
        String municipio,
        List<QsaItem> qsa
) {
    public record QsaItem(
            @JsonProperty("nome_socio") String nomeSocio,
            @JsonProperty("qualificacao_socio") String qualificacaoSocio
    ) {}
}
