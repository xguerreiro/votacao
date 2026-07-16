package br.com.coop.votacao.controller.response;

public record ResultadoResponse(
        Long pautaId,
        String titulo,
        String statusSessao,
        long votosSim,
        long votosNao,
        long totalVotos,
        String resultado
) {
}