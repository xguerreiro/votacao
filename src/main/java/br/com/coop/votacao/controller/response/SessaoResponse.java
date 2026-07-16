package br.com.coop.votacao.controller.response;

import br.com.coop.votacao.entity.SessaoVotacao;

import java.time.LocalDateTime;

public record SessaoResponse(
        Long id,
        Long pautaId,
        LocalDateTime abertura,
        LocalDateTime fechamento,
        boolean aberta
) {

    public static SessaoResponse from(SessaoVotacao sessao) {
        return new SessaoResponse(
                sessao.getId(),
                sessao.getPauta().getId(),
                sessao.getDataAbertura(),
                sessao.getDataFechamento(),
                sessao.isAberta(LocalDateTime.now())
        );
    }
}