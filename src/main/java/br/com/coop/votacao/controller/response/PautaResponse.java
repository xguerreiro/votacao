package br.com.coop.votacao.controller.response;

import br.com.coop.votacao.entity.Pauta;

import java.time.LocalDateTime;

public record PautaResponse(Long id,
                            String titulo,
                            String descricao,
                            LocalDateTime dataCriacao) {

    public static PautaResponse from(Pauta pauta) {
        return new PautaResponse(pauta.getId(), pauta.getTitulo(), pauta.getDescricao(), pauta.getDataCriacao());
    }
}
