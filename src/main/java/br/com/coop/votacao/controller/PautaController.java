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
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/pautas") // Bonus 3 --> versionamento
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

    @Operation(summary = "Cadastra uma nova pauta")
    @PostMapping
    public ResponseEntity<PautaResponse> criarPauta(@Valid @RequestBody CriarPautaRequest request,
                                                    UriComponentsBuilder uriBuilder) {
        PautaResponse response = PautaResponse.from(pautaService.criar(request));
        URI location = uriBuilder.path("/api/v1/pautas/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Busca uma pauta pelo id")
    @GetMapping("/{id}")
    public PautaResponse buscarPauta(@PathVariable Long id) {
        return PautaResponse.from(pautaService.buscarPorId(id));
    }

    @Operation(summary = "Abre a sessão de votação de uma pauta",
            description = "A duração é informada em minutos; quando omitida, o default é 1 minuto.")
    @PostMapping("/{id}/sessao")
    public ResponseEntity<SessaoResponse> abrirSessao(@PathVariable Long id,
                                                      @Valid @RequestBody(required = false) AbrirSessaoRequest request) {
        SessaoResponse response = SessaoResponse.from(sessaoService.abrir(id, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Registra o voto de um associado na pauta",
            description = "Voto SIM ou NAO. Cada associado (identificado pelo CPF) vota uma única vez por pauta.")
    @PostMapping("/{id}/votos")
    public ResponseEntity<VotoResponse> votar(@PathVariable Long id,
                                              @Valid @RequestBody RegistrarVotoRequest request) {
        VotoResponse response = VotoResponse.from(votoService.registrar(id, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Contabiliza os votos e retorna o resultado da votação da pauta")
    @GetMapping("/{id}/resultado")
    public ResultadoResponse resultado(@PathVariable Long id) {
        return votoService.contabilizar(id);
    }
}
