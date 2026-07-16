package br.com.coop.votacao.controller.response;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public record ErroResponse(
        LocalDateTime timestamp,
        int status,
        String mensagem
) {
    public static ErroResponse of(HttpStatus status, String mensagem) {
        return new ErroResponse(LocalDateTime.now(), status.value(), mensagem);
    }
}