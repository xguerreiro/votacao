package br.com.coop.votacao.controller;

import br.com.coop.votacao.controller.request.AbrirSessaoRequest;
import br.com.coop.votacao.controller.request.CriarPautaRequest;
import br.com.coop.votacao.controller.request.RegistrarVotoRequest;
import br.com.coop.votacao.controller.response.PautaResponse;
import br.com.coop.votacao.controller.response.ResultadoResponse;
import br.com.coop.votacao.controller.response.SessaoResponse;
import br.com.coop.votacao.controller.response.VotoResponse;
import br.com.coop.votacao.service.PautaService;
import br.com.coop.votacao.service.SessaoService;
import br.com.coop.votacao.service.VotoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController("/v1/pautas")
public class PautaController {
    private final PautaService pautaService;
    private final SessaoService sessaoService;
    private final VotoService votoService;

    public PautaController(PautaService pautaService,
                           SessaoService sessaoService,
                           VotoService votoService) {
        this.pautaService = pautaService;
        this.sessaoService = sessaoService;
        this.votoService = votoService;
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

    @PostMapping("/{id}/sessao")
    public ResponseEntity<SessaoResponse> abrirSessao(@PathVariable Long id,
                                                      @Valid @RequestBody(required = false) AbrirSessaoRequest request) {
        SessaoResponse response = SessaoResponse.from(sessaoService.abrir(id, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/votos")
    public ResponseEntity<VotoResponse> votar(@PathVariable Long id,
                                              @Valid @RequestBody RegistrarVotoRequest request) {
        VotoResponse response = VotoResponse.from(votoService.registrar(id, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/resultado")
    public ResultadoResponse resultado(@PathVariable Long id) {
        return votoService.contabilizar(id);
    }
}
