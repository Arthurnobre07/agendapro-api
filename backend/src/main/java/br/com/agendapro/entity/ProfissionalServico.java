package br.com.agendapro.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "profissional_servico",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_vinculo_servico",
                columnNames = {"vinculo_id", "servico_id"}
        )
)
public class ProfissionalServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "vinculo_id", nullable = false)
    private ProfissionalEstabelecimento vinculo;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "servico_id", nullable = false)
    private Servico servico;

    @DecimalMin("0.0")
    @Column(precision = 12, scale = 2)
    private BigDecimal precoPersonalizado;

    @Min(1)
    private Integer duracaoPersonalizadaMinutos;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    protected ProfissionalServico() {
    }

    public ProfissionalServico(
            ProfissionalEstabelecimento vinculo,
            Servico servico,
            BigDecimal precoPersonalizado,
            Integer duracaoPersonalizadaMinutos) {
        this.vinculo = vinculo;
        this.servico = servico;
        this.precoPersonalizado = precoPersonalizado;
        this.duracaoPersonalizadaMinutos = duracaoPersonalizadaMinutos;
    }

    public Long getId() {
        return id;
    }

    public ProfissionalEstabelecimento getVinculo() {
        return vinculo;
    }

    public Servico getServico() {
        return servico;
    }

    public BigDecimal getPrecoPersonalizado() {
        return precoPersonalizado;
    }

    public Integer getDuracaoPersonalizadaMinutos() {
        return duracaoPersonalizadaMinutos;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public BigDecimal getPrecoEfetivo() {
        return precoPersonalizado != null ? precoPersonalizado : servico.getPreco();
    }

    public Integer getDuracaoEfetivaMinutos() {
        return duracaoPersonalizadaMinutos != null
                ? duracaoPersonalizadaMinutos
                : servico.getDuracaoMinutos();
    }

    public void atualizar(BigDecimal precoPersonalizado, Integer duracaoPersonalizadaMinutos, Boolean ativo) {
        this.precoPersonalizado = precoPersonalizado;
        this.duracaoPersonalizadaMinutos = duracaoPersonalizadaMinutos;
        if (ativo != null) {
            this.ativo = ativo;
        }
    }
}
