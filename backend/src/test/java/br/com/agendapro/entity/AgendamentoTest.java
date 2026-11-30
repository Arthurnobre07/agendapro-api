package br.com.agendapro.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AgendamentoTest {

    private static final LocalDateTime AGORA = LocalDateTime.of(2030, 1, 7, 8, 0);
    private static final LocalDateTime INICIO = AGORA.plusHours(2);

    private Agendamento agendamento;

    @BeforeEach
    void preparar() {
        // Preço e duração personalizados dispensam um serviço de base.
        ProfissionalServico oferta = new ProfissionalServico(null, null, new BigDecimal("50.00"), 45);
        Usuario cliente = new Usuario("Ana", "ana@exemplo.com", "senha-teste", null);
        agendamento = new Agendamento(cliente, oferta, INICIO, null);
    }

    @Test
    void nascePendenteComPrecoEDuracaoDaOferta() {
        assertEquals(StatusAgendamento.PENDENTE, agendamento.getStatus());
        assertEquals(INICIO.plusMinutes(45), agendamento.getFim());
        assertEquals(new BigDecimal("50.00"), agendamento.getPreco());
    }

    @Test
    void naoConcluiSemConfirmar() {
        assertThrows(IllegalArgumentException.class, () -> agendamento.concluir(INICIO.plusHours(1)));
    }

    @Test
    void naoConcluiAntesDoInicio() {
        agendamento.confirmar(AGORA);
        assertThrows(IllegalArgumentException.class, () -> agendamento.concluir(AGORA));
    }

    @Test
    void reagendarVoltaParaPendente() {
        agendamento.confirmar(AGORA);
        agendamento.reagendar(INICIO.plusDays(1), AGORA);
        assertEquals(StatusAgendamento.PENDENTE, agendamento.getStatus());
        assertEquals(INICIO.plusDays(1).plusMinutes(45), agendamento.getFim());
    }

    @Test
    void canceladoNaoPodeSerReagendado() {
        agendamento.cancelar("Imprevisto", AGORA);
        assertThrows(IllegalArgumentException.class,
                () -> agendamento.reagendar(INICIO.plusDays(1), AGORA));
    }

    @Test
    void soAvaliaAtendimentoConcluido() {
        assertThrows(IllegalArgumentException.class, () -> new Avaliacao(agendamento, 5, null));
        agendamento.confirmar(AGORA);
        agendamento.concluir(INICIO.plusHours(1));
        assertEquals(5, new Avaliacao(agendamento, 5, null).getNota());
    }
}
