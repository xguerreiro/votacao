package br.com.coop.votacao.model;

import br.com.coop.votacao.enums.OpcaoVotoEnum;

public record OpcaoContagemModel (
    OpcaoVotoEnum opcao,
    long total){
}