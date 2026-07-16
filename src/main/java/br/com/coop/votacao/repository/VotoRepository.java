package br.com.coop.votacao.repository;

import br.com.coop.votacao.entity.Voto;
import br.com.coop.votacao.model.OpcaoContagemModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VotoRepository extends JpaRepository<Voto, Long> {
    boolean existsByPautaIdAndAssociadoId(Long pautaId, String associadoId);

    @Query(" select v.opcao as opcao, count(v) as total " +
            "  from Voto v " +
            " where v.pauta.id = :pautaId " +
            "group by v.opcao")
    List<OpcaoContagemModel> contarPorOpcao(@Param("pautaId") Long pautaId);
}
