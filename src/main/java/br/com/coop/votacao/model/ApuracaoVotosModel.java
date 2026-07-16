package br.com.coop.votacao.model;

import br.com.coop.votacao.enums.ResultadoVotacaoEnum;

import java.util.List;

public record ApuracaoVotosModel(long sim, long nao) {

    public long total() {
        return sim + nao;
    }

    public ResultadoVotacaoEnum resultado(boolean sessaoAberta) {
        if (sessaoAberta) {
            return ResultadoVotacaoEnum.VOTACAO_EM_ANDAMENTO;
        }
        return switch (Long.compare(sim, nao)) {
            case 1  -> ResultadoVotacaoEnum.APROVADA;
            case -1 -> ResultadoVotacaoEnum.REPROVADA;
            default -> ResultadoVotacaoEnum.EMPATE;
        };
    }

    public static ApuracaoVotosModel de(List<OpcaoContagemModel> contagens) {
        long sim = 0, nao = 0;
        for (OpcaoContagemModel c : contagens) {
            switch (c.opcao()) {
                case SIM -> sim = c.total();
                case NAO -> nao = c.total();
            }
        }
        return new ApuracaoVotosModel(sim, nao);
    }
}