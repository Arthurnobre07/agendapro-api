package br.com.agendapro.entity;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "disponibilidades")
public class Disponibilidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "vinculo_id", nullable = false)
    private ProfissionalEstabelecimento vinculo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DiaSemana diaSemana;

    @Column(nullable = false)
    private LocalTime horaInicio;

    @Column(nullable = false)
    private LocalTime horaFim;

    @Column(nullable = false)
    private Boolean ativo = true;

    protected Disponibilidade() {
    }

    public Disponibilidade(
            ProfissionalEstabelecimento vinculo,
            DiaSemana diaSemana,
            LocalTime horaInicio,
            LocalTime horaFim) {
        this.vinculo = vinculo;
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
    }

    public Long getId() {
        return id;
    }

    public ProfissionalEstabelecimento getVinculo() {
        return vinculo;
    }

    public DiaSemana getDiaSemana() {
        return diaSemana;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFim() {
        return horaFim;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void atualizar(DiaSemana diaSemana, LocalTime horaInicio, LocalTime horaFim, Boolean ativo) {
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        if (ativo != null) {
            this.ativo = ativo;
        }
    }

    public void desativar() {
        this.ativo = false;
    }
}
