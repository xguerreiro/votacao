package br.com.coop.votacao.service;

import br.com.coop.votacao.exception.RecursoNaoEncontradoException;
import br.com.coop.votacao.exception.RegraNegocioException;
import br.com.coop.votacao.controller.request.AbrirSessaoRequest;
import br.com.coop.votacao.entity.Pauta;
import br.com.coop.votacao.entity.SessaoVotacao;
import br.com.coop.votacao.repository.SessaoVotacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessaoServiceTest {

    @Mock
    private SessaoVotacaoRepository sessaoRepository;

    @Mock
    private PautaService pautaService;

    private SessaoService sessaoService;

    private final Pauta pauta = new Pauta("Pauta", "Descrição");

    @BeforeEach
    void setUp() {
        sessaoService = new SessaoService(sessaoRepository, pautaService);
    }

    @Test
    @DisplayName("Deve abrir sessão com duração default de 1 minuto quando não informada")
    void deveAbrirComDuracaoDefault() {
        when(pautaService.buscarPorId(1L)).thenReturn(pauta);
        when(sessaoRepository.existsByPautaId(1L)).thenReturn(false);
        when(sessaoRepository.save(any(SessaoVotacao.class))).thenAnswer(inv -> inv.getArgument(0));

        SessaoVotacao sessao = sessaoService.abrir(1L, null);

        assertThat(Duration.between(sessao.getDataAbertura(), sessao.getDataFechamento()))
                .isEqualTo(Duration.ofMinutes(SessaoService.DURACAO_DEFAULT_MINUTOS));
    }

    @Test
    @DisplayName("Deve abrir sessão com a duração informada")
    void deveAbrirComDuracaoInformada() {
        when(pautaService.buscarPorId(1L)).thenReturn(pauta);
        when(sessaoRepository.existsByPautaId(1L)).thenReturn(false);
        when(sessaoRepository.save(any(SessaoVotacao.class))).thenAnswer(inv -> inv.getArgument(0));

        SessaoVotacao sessao = sessaoService.abrir(1L, new AbrirSessaoRequest(30L));

        assertThat(Duration.between(sessao.getDataAbertura(), sessao.getDataFechamento()))
                .isEqualTo(Duration.ofMinutes(30));
    }

    @Test
    @DisplayName("Não deve abrir uma segunda sessão para a mesma pauta")
    void naoDeveAbrirSessaoDuplicada() {
        when(pautaService.buscarPorId(1L)).thenReturn(pauta);
        when(sessaoRepository.existsByPautaId(1L)).thenReturn(true);

        assertThatThrownBy(() -> sessaoService.abrir(1L, null))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Já existe uma sessão");

        verify(sessaoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve retornar a sessão quando ela existe para a pauta")
    void deveBuscarSessaoPorPauta() {
        SessaoVotacao existente = new SessaoVotacao(pauta, LocalDateTimeHolder.now(), 5);
        when(sessaoRepository.findByPautaId(1L)).thenReturn(Optional.of(existente));

        SessaoVotacao sessao = sessaoService.buscarPorPauta(1L);

        assertThat(sessao).isSameAs(existente);
    }

    @Test
    @DisplayName("Deve lançar 404 quando não há sessão para a pauta")
    void deveLancarQuandoSessaoInexistente() {
        when(sessaoRepository.findByPautaId(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sessaoService.buscarPorPauta(999L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Não há sessão");
    }

    // Pequeno helper só para deixar explícito o import de LocalDateTime no teste acima.
    private static final class LocalDateTimeHolder {
        static java.time.LocalDateTime now() {
            return java.time.LocalDateTime.now();
        }
    }
}