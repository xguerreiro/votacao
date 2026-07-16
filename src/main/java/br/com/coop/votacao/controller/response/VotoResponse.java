package br.com.coop.votacao.controller.response;

import br.com.coop.votacao.entity.Voto;
import br.com.coop.votacao.enums.OpcaoVotoEnum;

import java.time.LocalDateTime;

public record VotoResponse(Long id,
                           Long pautaId,
                           String cpfAssociado,
                           OpcaoVotoEnum opcao,
                           LocalDateTime dataRegistroVoto) {
    public static VotoResponse from(Voto voto) {
        return new VotoResponse(
                voto.getId(),
                voto.getPauta().getId(),
                voto.getAssociadoId(),
                voto.getOpcao(),
                voto.getDataRegistroVoto()
        );
    }
}
