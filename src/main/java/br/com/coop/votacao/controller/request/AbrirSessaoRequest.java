package br.com.coop.votacao.controller.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record AbrirSessaoRequest(
        @Min(value = 1, message = "A duração mínima da sessão é de 1 minuto")
        @Max(value = 1440, message = "A duração máxima da sessão é de 1440 minutos (24h)")
        Long duracaoMinutos
) {
}
