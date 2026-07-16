package br.com.coop.votacao.entity;

import br.com.coop.votacao.enums.OpcaoVotoEnum;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "voto")
public class Voto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pauta_id", nullable = false)
    private Pauta pauta;

    @Column(name = "associado_id", nullable = false, length = 20)
    private String associadoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private OpcaoVotoEnum opcao;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dataRegistroVoto;

    public Voto() {
    }

    public Voto(Pauta pauta, String associadoId, OpcaoVotoEnum opcao) {
        this.pauta = pauta;
        this.associadoId = associadoId;
        this.opcao = opcao;
        this.dataRegistroVoto = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Pauta getPauta() {
        return pauta;
    }

    public String getAssociadoId() {
        return associadoId;
    }

    public OpcaoVotoEnum getOpcao() {
        return opcao;
    }

    public LocalDateTime getDataRegistroVoto() {
        return dataRegistroVoto;
    }
}