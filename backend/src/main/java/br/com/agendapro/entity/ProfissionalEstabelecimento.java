package br.com.agendapro.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "profissional_estabelecimento")
public class ProfissionalEstabelecimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "profissional_id", nullable = false)
    private Profissional profissional;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "estabelecimento_id", nullable = false)
    private Estabelecimento estabelecimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrigemVinculo origem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusVinculo status = StatusVinculo.PENDENTE;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "criado_por_id", nullable = false)
    private Usuario criadoPor;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    private LocalDateTime respondidoEm;

    private LocalDateTime expiraEm;

    protected ProfissionalEstabelecimento() {
    }

    public ProfissionalEstabelecimento(
            Profissional profissional,
            Estabelecimento estabelecimento,
            OrigemVinculo origem,
            Usuario criadoPor,
            LocalDateTime expiraEm) {
        this.profissional = profissional;
        this.estabelecimento = estabelecimento;
        this.origem = origem;
        this.criadoPor = criadoPor;
        this.expiraEm = expiraEm;
    }

    public Long getId() {
        return id;
    }

    public Profissional getProfissional() {
        return profissional;
    }

    public Estabelecimento getEstabelecimento() {
        return estabelecimento;
    }

    public OrigemVinculo getOrigem() {
        return origem;
    }

    public StatusVinculo getStatus() {
        return status;
    }

    public Usuario getCriadoPor() {
        return criadoPor;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getRespondidoEm() {
        return respondidoEm;
    }

    public LocalDateTime getExpiraEm() {
        return expiraEm;
    }

    public void aceitar() {
        this.status = StatusVinculo.ATIVO;
        this.respondidoEm = LocalDateTime.now();
    }

    public void recusar() {
        this.status = StatusVinculo.RECUSADO;
        this.respondidoEm = LocalDateTime.now();
    }

    public void encerrar() {
        this.status = StatusVinculo.ENCERRADO;
        this.respondidoEm = LocalDateTime.now();
    }
}
