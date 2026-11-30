package br.com.agendapro.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "agendamentos",
        indexes = {
                @Index(name = "idx_agendamento_oferta_inicio", columnList = "profissional_servico_id, inicio"),
                @Index(name = "idx_agendamento_cliente_inicio", columnList = "cliente_id, inicio")
        }
)
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Impede que duas alterações simultâneas do mesmo agendamento se sobrescrevam. */
    @Version
    private Long versao;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Usuario cliente;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "profissional_servico_id", nullable = false)
    private ProfissionalServico oferta;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fim;

    // Preço e duração são copiados da oferta para preservar o histórico.
    @Column(nullable = false)
    private Integer duracaoMinutos;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal preco;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusAgendamento status = StatusAgendamento.PENDENTE;

    @Column(length = 500)
    private String observacao;

    @Column(length = 255)
    private String motivoCancelamento;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    private LocalDateTime atualizadoEm;

    protected Agendamento() {
    }

    public Agendamento(Usuario cliente, ProfissionalServico oferta, LocalDateTime inicio, String observacao) {
        this.cliente = cliente;
        this.oferta = oferta;
        this.duracaoMinutos = oferta.getDuracaoEfetivaMinutos();
        this.preco = oferta.getPrecoEfetivo();
        this.inicio = inicio;
        this.fim = inicio.plusMinutes(duracaoMinutos);
        this.observacao = observacao;
    }

    public void confirmar(LocalDateTime agora) {
        if (status != StatusAgendamento.PENDENTE) {
            throw new IllegalArgumentException("Somente agendamentos pendentes podem ser confirmados.");
        }
        if (!inicio.isAfter(agora)) {
            throw new IllegalArgumentException("O horário deste agendamento já passou.");
        }
        mudarStatus(StatusAgendamento.CONFIRMADO, agora);
    }

    public void cancelar(String motivo, LocalDateTime agora) {
        exigirEmAberto("cancelados");
        this.motivoCancelamento = motivo;
        mudarStatus(StatusAgendamento.CANCELADO, agora);
    }

    public void concluir(LocalDateTime agora) {
        if (status != StatusAgendamento.CONFIRMADO) {
            throw new IllegalArgumentException("Somente agendamentos confirmados podem ser concluídos.");
        }
        if (inicio.isAfter(agora)) {
            throw new IllegalArgumentException("O atendimento ainda não começou.");
        }
        mudarStatus(StatusAgendamento.CONCLUIDO, agora);
    }

    /** O novo horário precisa ser confirmado outra vez. */
    public void reagendar(LocalDateTime novoInicio, LocalDateTime agora) {
        exigirEmAberto("reagendados");
        this.inicio = novoInicio;
        this.fim = novoInicio.plusMinutes(duracaoMinutos);
        mudarStatus(StatusAgendamento.PENDENTE, agora);
    }

    public void exigirEmAberto(String acao) {
        if (status != StatusAgendamento.PENDENTE && status != StatusAgendamento.CONFIRMADO) {
            throw new IllegalArgumentException(
                    "Somente agendamentos pendentes ou confirmados podem ser " + acao + ".");
        }
    }

    private void mudarStatus(StatusAgendamento novo, LocalDateTime agora) {
        this.status = novo;
        this.atualizadoEm = agora;
    }

    public Long getId() { return id; }
    public Usuario getCliente() { return cliente; }
    public ProfissionalServico getOferta() { return oferta; }
    public LocalDateTime getInicio() { return inicio; }
    public LocalDateTime getFim() { return fim; }
    public Integer getDuracaoMinutos() { return duracaoMinutos; }
    public BigDecimal getPreco() { return preco; }
    public StatusAgendamento getStatus() { return status; }
    public String getObservacao() { return observacao; }
    public String getMotivoCancelamento() { return motivoCancelamento; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}
