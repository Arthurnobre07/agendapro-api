package br.com.agendapro.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "bloqueios_horario")
public class BloqueioHorario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "vinculo_id", nullable = false)
    private ProfissionalEstabelecimento vinculo;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fim;

    @Size(max = 255)
    @Column(length = 255)
    private String motivo;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    protected BloqueioHorario() {
    }

    public BloqueioHorario(
            ProfissionalEstabelecimento vinculo,
            LocalDateTime inicio,
            LocalDateTime fim,
            String motivo) {
        this.vinculo = vinculo;
        this.inicio = inicio;
        this.fim = fim;
        this.motivo = motivo;
    }

    public Long getId() {
        return id;
    }

    public ProfissionalEstabelecimento getVinculo() {
        return vinculo;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public String getMotivo() {
        return motivo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void atualizar(LocalDateTime inicio, LocalDateTime fim, String motivo) {
        this.inicio = inicio;
        this.fim = fim;
        this.motivo = motivo;
    }
}
