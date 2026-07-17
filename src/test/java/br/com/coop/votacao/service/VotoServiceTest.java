package br.com.coop.votacao.service;

import br.com.coop.votacao.client.UserClient;
import br.com.coop.votacao.exception.RegraNegocioException;
import br.com.coop.votacao.controller.request.RegistrarVotoRequest;
import br.com.coop.votacao.controller.response.ResultadoResponse;
import br.com.coop.votacao.entity.Pauta;
import br.com.coop.votacao.entity.SessaoVotacao;
import br.com.coop.votacao.entity.Voto;
import br.com.coop.votacao.enums.OpcaoVotoEnum;
import br.com.coop.votacao.model.OpcaoContagemModel;
import br.com.coop.votacao.repository.VotoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VotoServiceTest {

    private static final String CPF = "12345678901";

    @Mock
    private VotoRepository votoRepository;

    @Mock
    private SessaoService sessaoService;

    @Mock
    private UserClient userClient;

    private VotoService votoService;

    private Pauta pauta;

    @BeforeEach
    void setUp() {
        votoService = new VotoService(votoRepository, sessaoService, userClient);
        pauta = new Pauta("Pauta de teste", "Descrição");
    }

    private SessaoVotacao sessaoAberta() {
        return new SessaoVotacao(pauta, LocalDateTime.now(), 10);
    }

    private SessaoVotacao sessaoEncerrada() {
        return new SessaoVotacao(pauta, LocalDateTime.now().minusMinutes(5), 1);
    }

    @Test
    @DisplayName("Deve registrar voto quando a sessão está aberta e o associado ainda não votou")
    void deveRegistrarVoto() {
        when(sessaoService.buscarPorPauta(1L)).thenReturn(sessaoAberta());
        when(votoRepository.existsByPautaIdAndAssociadoId(1L, CPF)).thenReturn(false);
        when(votoRepository.save(any(Voto.class))).thenAnswer(inv -> inv.getArgument(0));

        Voto voto = votoService.registrar(1L, new RegistrarVotoRequest(CPF, OpcaoVotoEnum.SIM));

        assertThat(voto.getOpcao()).isEqualTo(OpcaoVotoEnum.SIM);
        assertThat(voto.getAssociadoId()).isEqualTo(CPF);
        verify(votoRepository).save(any(Voto.class));
    }

    @Test
    @DisplayName("Não deve aceitar voto com a sessão encerrada")
    void naoDeveVotarComSessaoEncerrada() {
        when(sessaoService.buscarPorPauta(1L)).thenReturn(sessaoEncerrada());

        assertThatThrownBy(() -> votoService.registrar(1L, new RegistrarVotoRequest(CPF, OpcaoVotoEnum.SIM)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("não está aberta");

        verify(votoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Não deve aceitar voto duplicado do mesmo associado na mesma pauta")
    void naoDeveVotarDuasVezes() {
        when(sessaoService.buscarPorPauta(1L)).thenReturn(sessaoAberta());
        when(votoRepository.existsByPautaIdAndAssociadoId(1L, CPF)).thenReturn(true);

        assertThatThrownBy(() -> votoService.registrar(1L, new RegistrarVotoRequest(CPF, OpcaoVotoEnum.NAO)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já votou");

        verify(votoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve contabilizar resultado como APROVADA quando SIM > NAO e sessão encerrada")
    void deveContabilizarAprovada() {
        when(sessaoService.buscarPorPauta(1L)).thenReturn(sessaoEncerrada());
        when(votoRepository.contarPorOpcao(1L)).thenReturn(List.of(
                new OpcaoContagemModel(OpcaoVotoEnum.SIM, 7),
                new OpcaoContagemModel(OpcaoVotoEnum.NAO, 3)
        ));

        ResultadoResponse resultado = votoService.contabilizar(1L);

        assertThat(resultado.votosSim()).isEqualTo(7);
        assertThat(resultado.votosNao()).isEqualTo(3);
        assertThat(resultado.totalVotos()).isEqualTo(10);
        assertThat(resultado.statusSessao()).isEqualTo("ENCERRADA");
        assertThat(resultado.resultado()).isEqualTo("APROVADA");
    }

    @Test
    @DisplayName("Deve contabilizar resultado como REPROVADA quando NAO > SIM e sessão encerrada")
    void deveContabilizarReprovada() {
        when(sessaoService.buscarPorPauta(1L)).thenReturn(sessaoEncerrada());
        when(votoRepository.contarPorOpcao(1L)).thenReturn(List.of(
                new OpcaoContagemModel(OpcaoVotoEnum.SIM, 2),
                new OpcaoContagemModel(OpcaoVotoEnum.NAO, 9)
        ));

        ResultadoResponse resultado = votoService.contabilizar(1L);

        assertThat(resultado.votosSim()).isEqualTo(2);
        assertThat(resultado.votosNao()).isEqualTo(9);
        assertThat(resultado.totalVotos()).isEqualTo(11);
        assertThat(resultado.statusSessao()).isEqualTo("ENCERRADA");
        assertThat(resultado.resultado()).isEqualTo("REPROVADA");
    }

    @Test
    @DisplayName("Deve indicar EMPATE quando SIM == NAO e sessão encerrada")
    void deveIndicarEmpate() {
        when(sessaoService.buscarPorPauta(1L)).thenReturn(sessaoEncerrada());
        when(votoRepository.contarPorOpcao(1L)).thenReturn(List.of(
                new OpcaoContagemModel(OpcaoVotoEnum.SIM, 5),
                new OpcaoContagemModel(OpcaoVotoEnum.NAO, 5)
        ));

        ResultadoResponse resultado = votoService.contabilizar(1L);

        assertThat(resultado.totalVotos()).isEqualTo(10);
        assertThat(resultado.statusSessao()).isEqualTo("ENCERRADA");
        assertThat(resultado.resultado()).isEqualTo("EMPATE");
    }

    @Test
    @DisplayName("Deve indicar VOTACAO_EM_ANDAMENTO enquanto a sessão está aberta")
    void deveIndicarVotacaoEmAndamento() {
        when(sessaoService.buscarPorPauta(1L)).thenReturn(sessaoAberta());
        when(votoRepository.contarPorOpcao(1L)).thenReturn(List.of());

        ResultadoResponse resultado = votoService.contabilizar(1L);

        assertThat(resultado.statusSessao()).isEqualTo("ABERTA");
        assertThat(resultado.resultado()).isEqualTo("VOTACAO_EM_ANDAMENTO");
        assertThat(resultado.votosSim()).isZero();
        assertThat(resultado.votosNao()).isZero();
        assertThat(resultado.totalVotos()).isZero();
    }

    @Test
    @DisplayName("Deve apurar corretamente quando apenas uma das opções recebeu votos")
    void deveApurarComApenasUmaOpcao() {
        when(sessaoService.buscarPorPauta(1L)).thenReturn(sessaoEncerrada());
        when(votoRepository.contarPorOpcao(1L)).thenReturn(List.of(
                new OpcaoContagemModel(OpcaoVotoEnum.SIM, 4)
        ));

        ResultadoResponse resultado = votoService.contabilizar(1L);

        assertThat(resultado.votosSim()).isEqualTo(4);
        assertThat(resultado.votosNao()).isZero();
        assertThat(resultado.totalVotos()).isEqualTo(4);
        assertThat(resultado.resultado()).isEqualTo("APROVADA");
    }
}