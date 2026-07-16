package br.com.coop.votacao.controller;

import br.com.coop.votacao.controller.request.CriarPautaRequest;
import br.com.coop.votacao.controller.request.PautaResponse;
import br.com.coop.votacao.service.PautaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController("/v1/pautas")
public class PautaController {
    private final PautaService pautaService;

    public PautaController(PautaService pautaService) {
        this.pautaService = pautaService;
    }

    @PostMapping
    public ResponseEntity<PautaResponse> criarPauta(@Valid @RequestBody CriarPautaRequest request,
                                                    UriComponentsBuilder uriBuilder) {
        PautaResponse response = PautaResponse.from(pautaService.criar(request));
        URI location = uriBuilder.path("/api/v1/pautas/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }
}
