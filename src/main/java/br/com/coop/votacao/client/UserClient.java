package br.com.coop.votacao.client;

import br.com.coop.votacao.exception.RegraNegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Bônus 1 - Integração com o sistema externo que informa se o associado
 * pode votar a partir do CPF.
 */
@Component
public class UserClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserClient.class);

    public static final String ABLE_TO_VOTE = "ABLE_TO_VOTE";

    private final RestClient restClient;
    private final boolean enabled;

    public UserClient(
            RestClient.Builder builder,
            @Value("${app.user-info.url}") String baseUrl,
            @Value("${app.user-info.enabled:false}") boolean enabled) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.enabled = enabled;
    }

    public record UserInfoResponse(String status) {
    }

    public void validarPodeVotar(String cpf) {
        if (!enabled) {
            LOGGER.debug("Integração user-info desabilitada; voto liberado para CPF terminando em {}", sufixo(cpf));
            return;
        }
        try {
            UserInfoResponse resposta = restClient.get()
                    .uri("/users/{cpf}", cpf)
                    .retrieve()
                    .body(UserInfoResponse.class);

            if (resposta == null || !ABLE_TO_VOTE.equals(resposta.status())) {
                throw new RegraNegocioException("Associado não está habilitado para votar");
            }
        } catch (HttpClientErrorException.NotFound e) {
            throw new RegraNegocioException("CPF inválido: associado não encontrado");
        } catch (RestClientException e) {
            LOGGER.error("Falha ao consultar serviço user-info: {}", e.getMessage());
            throw new RegraNegocioException("Não foi possível validar o CPF no momento. Tente novamente.");
        }
    }

    private String sufixo(String cpf) {
        return cpf == null || cpf.length() < 3 ? "***" : cpf.substring(cpf.length() - 3);
    }
}
