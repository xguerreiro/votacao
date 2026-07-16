package br.com.coop.votacao.controller.request;

import br.com.coop.votacao.enums.OpcaoVotoEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record RegistrarVotoRequest(
        @NotBlank(message = "O identificador do associado (CPF) é obrigatório")
        @Pattern(regexp = "\\d{11}", message = "O CPF deve conter exatamente 11 dígitos numéricos")
        String cpfAssociado,

        @NotNull(message = "A opção de voto é obrigatória (SIM ou NAO)")
        OpcaoVotoEnum opcao
) {
}