package br.com.coop.votacao.service;

import br.com.coop.votacao.controller.exception.RegraNegocioException;
import br.com.coop.votacao.controller.exception.RecursoNaoEncontradoException;
import br.com.coop.votacao.controller.request.AbrirSessaoRequest;
import br.com.coop.votacao.entity.Pauta;
import br.com.coop.votacao.entity.SessaoVotacao;
import br.com.coop.votacao.repository.SessaoVotacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class SessaoService {

    private static final Logger LOGGER = LoggerFactory.getLogger(SessaoService.class);

    public static final long DURACAO_DEFAULT_MINUTOS = 1L;

    private final SessaoVotacaoRepository sessaoRepository;
    private final PautaService pautaService;

    public SessaoService(SessaoVotacaoRepository sessaoRepository,
                         PautaService pautaService) {
        this.sessaoRepository = sessaoRepository;
        this.pautaService = pautaService;
    }

    @Transactional
    public SessaoVotacao abrir(Long pautaId, AbrirSessaoRequest request) {
        Pauta pauta = pautaService.buscarPorId(pautaId);

        if (sessaoRepository.existsByPautaId(pautaId)) {
            LOGGER.warn("Sessão já existente para a pauta id= {}", pautaId);
            throw new RegraNegocioException("Já existe uma sessão de votação para a pauta id=" + pautaId);
        }

        long duracao = (request != null && request.duracaoMinutos() != null)
                ? request.duracaoMinutos()
                : DURACAO_DEFAULT_MINUTOS;

        SessaoVotacao sessao = sessaoRepository.save(new SessaoVotacao(pauta, LocalDateTime.now(), duracao));
        LOGGER.info("Sessão aberta: id= {}, pautaId= {}, dataFechamento= {} ", sessao.getId(), pautaId, sessao.getDataFechamento());
        return sessao;
    }

    public SessaoVotacao buscarPorPauta(Long pautaId) {
        return sessaoRepository.findByPautaId(pautaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Não há sessão de votação para a pauta id= " + pautaId));
    }
}