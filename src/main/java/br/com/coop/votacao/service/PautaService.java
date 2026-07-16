package br.com.coop.votacao.service;

import br.com.coop.votacao.controller.exception.RecursoNaoEncontradoException;
import br.com.coop.votacao.controller.request.CriarPautaRequest;
import br.com.coop.votacao.entity.Pauta;
import br.com.coop.votacao.repository.PautaRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PautaService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PautaService.class);

    private final PautaRepository pautaRepository;

    public PautaService(PautaRepository pautaRepository) {
        this.pautaRepository = pautaRepository;
    }

    @Transactional
    public Pauta criar(CriarPautaRequest request) {
        Pauta pauta = pautaRepository.save(new Pauta(request.titulo(), request.descricao()));
        LOGGER.info("Pauta criada: id={}, titulo={}, em={}", pauta.getId(), pauta.getTitulo(), pauta.getDataCriacao());
        return pauta;
    }

    public Pauta buscarPorId(Long id) {
        return pautaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pauta não encontrada: id= " + id));
    }
}
