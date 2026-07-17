package br.com.coop.votacao.service;

import br.com.coop.votacao.exception.RecursoNaoEncontradoException;
import br.com.coop.votacao.controller.request.CriarPautaRequest;
import br.com.coop.votacao.entity.Pauta;
import br.com.coop.votacao.repository.PautaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PautaServiceTest {

    @Mock
    private PautaRepository pautaRepository;

    private PautaService pautaService;

    @BeforeEach
    void setUp() {
        pautaService = new PautaService(pautaRepository);
    }

    @Test
    @DisplayName("Deve criar e persistir uma nova pauta")
    void deveCriarPauta() {
        CriarPautaRequest request = new CriarPautaRequest("Aprovar estatuto", "Revisão 2026");
        when(pautaRepository.save(any(Pauta.class))).thenAnswer(inv -> inv.getArgument(0));

        Pauta pauta = pautaService.criar(request);

        assertThat(pauta.getTitulo()).isEqualTo("Aprovar estatuto");
        assertThat(pauta.getDescricao()).isEqualTo("Revisão 2026");
        verify(pautaRepository).save(any(Pauta.class));
    }

    @Test
    @DisplayName("Deve retornar a pauta quando ela existe")
    void deveBuscarPautaExistente() {
        Pauta existente = new Pauta("Pauta X", "desc");
        when(pautaRepository.findById(1L)).thenReturn(Optional.of(existente));

        Pauta pauta = pautaService.buscarPorId(1L);

        assertThat(pauta).isSameAs(existente);
    }

    @Test
    @DisplayName("Deve lançar 404 quando a pauta não existe")
    void deveLancarQuandoPautaInexistente() {
        when(pautaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pautaService.buscarPorId(999L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Pauta não encontrada");
    }
}