package br.com.coop.votacao.controller;

import br.com.coop.votacao.controller.request.CriarPautaRequest;
import br.com.coop.votacao.controller.response.PautaResponse;
import br.com.coop.votacao.service.PautaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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
        URI location = uriBuilder.path("/v1/pautas/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public PautaResponse buscarPauta(@PathVariable Long id) {
        return PautaResponse.from(pautaService.buscarPorId(id));
    }
}
