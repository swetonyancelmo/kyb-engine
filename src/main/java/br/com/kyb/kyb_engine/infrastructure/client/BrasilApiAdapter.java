package br.com.kyb.kyb_engine.infrastructure.client;

import br.com.kyb.kyb_engine.domain.exception.CnpjNotFoundException;
import br.com.kyb.kyb_engine.domain.exception.ExternalProviderException;
import br.com.kyb.kyb_engine.domain.exception.InvalidCnpjException;
import br.com.kyb.kyb_engine.domain.model.CompanySnapshot;
import br.com.kyb.kyb_engine.domain.port.CnpjProviderPort;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class BrasilApiAdapter implements CnpjProviderPort {

    private final RestClient restClient;

    public BrasilApiAdapter(RestClient brasilApiRestClient) {
        this.restClient = brasilApiRestClient;
    }

    @Override
    public CompanySnapshot fetchByCnpj(String cleanCnpj) {
        try {
            BrasilApiResponse response = restClient.get()
                    .uri("/cnpj/v1/{cnpj}", cleanCnpj)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (req, res) -> {
                        throw new CnpjNotFoundException("CNPJ não encontrado na base da Receita: " + cleanCnpj);
                    })
                    .onStatus(status -> status.value() == 400, (req, res) -> {
                        throw new InvalidCnpjException("CNPJ rejeitado pelo provedor externo: " + cleanCnpj);
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        throw new ExternalProviderException("BrasilAPI indisponível (HTTP " + res.getStatusCode().value() + ")");
                    })
                    .body(BrasilApiResponse.class);

            if (response == null) {
                throw new ExternalProviderException("Resposta vazia recebida da BrasilAPI");
            }

            return mapToSnapshot(response);
        } catch (ResourceAccessException ex) {
            throw new ExternalProviderException("Timeout ou falha de rede ao consultar BrasilAPI");
        }
    }

    private CompanySnapshot mapToSnapshot(BrasilApiResponse raw) {
        List<CompanySnapshot.Partner> partners = raw.qsa() == null
                ? List.of()
                : raw.qsa().stream()
                .map(item -> new CompanySnapshot.Partner(item.nomeSocio(), item.qualificacaoSocio()))
                .toList();

        return new CompanySnapshot(
                raw.cnpj(),
                raw.razaoSocial(),
                raw.nomeFantasia(),
                raw.descricaoSituacaoCadastral(),
                raw.dataInicioAtividade(),
                raw.cnaeFiscal(),
                raw.cnaeFiscalDescricao(),
                raw.capitalSocial(),
                raw.uf(),
                raw.municipio(),
                partners,
                "BRASIL_API"
        );
    }

}
