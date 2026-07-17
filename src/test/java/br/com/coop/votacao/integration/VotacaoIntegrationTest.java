package br.com.coop.votacao.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração ponta a ponta do fluxo de votação,
 * usando H2 em memória (perfil "test").
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VotacaoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private long criarPauta(String titulo) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/pautas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"" + titulo + "\",\"descricao\":\"desc\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

    private void abrirSessao(long pautaId, Long duracaoMinutos) throws Exception {
        var request = post("/api/v1/pautas/" + pautaId + "/sessao");
        if (duracaoMinutos != null) {
            request = request.contentType(MediaType.APPLICATION_JSON)
                    .content("{\"duracaoMinutos\":" + duracaoMinutos + "}");
        }
        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pautaId").value(pautaId))
                .andExpect(jsonPath("$.aberta").value(true));
    }

    @Test
    @DisplayName("Fluxo completo: criar pauta, abrir sessão, votar e consultar resultado")
    void fluxoCompleto() throws Exception {
        long pautaId = criarPauta("Aprovar novo estatuto");
        abrirSessao(pautaId, 10L);

        mockMvc.perform(post("/api/v1/pautas/" + pautaId + "/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cpfAssociado\":\"11111111111\",\"opcao\":\"SIM\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.opcao").value("SIM"));

        mockMvc.perform(post("/api/v1/pautas/" + pautaId + "/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cpfAssociado\":\"22222222222\",\"opcao\":\"NAO\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/pautas/" + pautaId + "/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cpfAssociado\":\"33333333333\",\"opcao\":\"SIM\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/pautas/" + pautaId + "/resultado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.votosSim").value(2))
                .andExpect(jsonPath("$.votosNao").value(1))
                .andExpect(jsonPath("$.totalVotos").value(3))
                .andExpect(jsonPath("$.statusSessao").value("ABERTA"))
                .andExpect(jsonPath("$.resultado").value("VOTACAO_EM_ANDAMENTO"));
    }

    @Test
    @DisplayName("Mesmo associado não pode votar duas vezes na mesma pauta (422)")
    void votoDuplicadoRetorna422() throws Exception {
        long pautaId = criarPauta("Pauta voto duplicado");
        abrirSessao(pautaId, 10L);

        String voto = "{\"cpfAssociado\":\"44444444444\",\"opcao\":\"SIM\"}";

        mockMvc.perform(post("/api/v1/pautas/" + pautaId + "/votos")
                        .contentType(MediaType.APPLICATION_JSON).content(voto))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/pautas/" + pautaId + "/votos")
                        .contentType(MediaType.APPLICATION_JSON).content(voto))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Associado já votou nesta pauta"));
    }

    @Test
    @DisplayName("Votar sem sessão aberta retorna 404 (sessão inexistente)")
    void votoSemSessaoRetorna404() throws Exception {
        long pautaId = criarPauta("Pauta sem sessão");

        mockMvc.perform(post("/api/v1/pautas/" + pautaId + "/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cpfAssociado\":\"55555555555\",\"opcao\":\"SIM\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Abrir sessão duas vezes para a mesma pauta retorna 422")
    void sessaoDuplicadaRetorna422() throws Exception {
        long pautaId = criarPauta("Pauta sessão duplicada");
        abrirSessao(pautaId, 5L);

        mockMvc.perform(post("/api/v1/pautas/" + pautaId + "/sessao"))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    @DisplayName("Pauta inexistente retorna 404")
    void pautaInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/api/v1/pautas/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/pautas/999999/sessao"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Payloads inválidos retornam 400 com detalhes de validação")
    void payloadInvalidoRetorna400() throws Exception {
        // título em branco
        mockMvc.perform(post("/api/v1/pautas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"\"}"))
                .andExpect(status().isBadRequest());

        // CPF fora do formato
        long pautaId = criarPauta("Pauta validação");
        abrirSessao(pautaId, 5L);
        mockMvc.perform(post("/api/v1/pautas/" + pautaId + "/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cpfAssociado\":\"abc\",\"opcao\":\"SIM\"}"))
                .andExpect(status().isBadRequest());

        // opção de voto inexistente (enum inválido -> JSON não legível)
        mockMvc.perform(post("/api/v1/pautas/" + pautaId + "/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cpfAssociado\":\"66666666666\",\"opcao\":\"TALVEZ\"}"))
                .andExpect(status().isBadRequest());
    }
}
