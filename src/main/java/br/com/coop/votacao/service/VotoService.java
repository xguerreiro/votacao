package br.com.coop.votacao.service;

import br.com.coop.votacao.client.UserClient;
import br.com.coop.votacao.exception.RegraNegocioException;
import br.com.coop.votacao.controller.request.RegistrarVotoRequest;
import br.com.coop.votacao.controller.response.ResultadoResponse;
import br.com.coop.votacao.entity.SessaoVotacao;
import br.com.coop.votacao.entity.Voto;
import br.com.coop.votacao.enums.StatusSessaoEnum;
import br.com.coop.votacao.model.ApuracaoVotosModel;
import br.com.coop.votacao.repository.VotoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class VotoService {

    private static final Logger LOGGER = LoggerFactory.getLogger(VotoService.class);

    private final VotoRepository votoRepository;
    private final SessaoService sessaoService;
    private final UserClient userInfoClient;

    public VotoService(VotoRepository votoRepository,
                       SessaoService sessaoService,
                       UserClient userInfoClient) {
        this.votoRepository = votoRepository;
        this.sessaoService = sessaoService;
        this.userInfoClient = userInfoClient;
    }

    @Transactional
    public Voto registrar(Long pautaId, RegistrarVotoRequest request) {
        SessaoVotacao sessao = sessaoService.buscarPorPauta(pautaId);

        if (!sessao.isAberta(LocalDateTime.now())) {
            throw new RegraNegocioException("A sessão de votação da pauta id=" + pautaId + " não está aberta");
        }

        if (votoRepository.existsByPautaIdAndAssociadoId(pautaId, request.cpfAssociado())) {
            throw new RegraNegocioException("Associado já votou nesta pauta");
        }
        userInfoClient.validarPodeVotar(request.cpfAssociado());

        Voto voto = votoRepository.save(new Voto(sessao.getPauta(), request.cpfAssociado(), request.opcao()));
        LOGGER.info("Voto registrado: pautaId= {}, opcao= {} ", pautaId, request.opcao());
        return voto;
    }

    @Transactional(readOnly = true)
    public ResultadoResponse contabilizar(Long pautaId) {
        SessaoVotacao sessao = sessaoService.buscarPorPauta(pautaId);
        boolean aberta = sessao.isAberta(LocalDateTime.now());

        ApuracaoVotosModel apuracao = ApuracaoVotosModel.de(votoRepository.contarPorOpcao(pautaId));

        return new ResultadoResponse(
                pautaId,
                sessao.getPauta().getTitulo(),
                aberta ? StatusSessaoEnum.ABERTA.toString() : StatusSessaoEnum.ENCERRADA.toString(),
                apuracao.sim(),
                apuracao.nao(),
                apuracao.total(),
                apuracao.resultado(aberta).toString()
        );
    }
}
