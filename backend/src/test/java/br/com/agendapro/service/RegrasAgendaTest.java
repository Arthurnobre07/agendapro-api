package br.com.agendapro.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegrasAgendaTest {

    private static final LocalDate DIA = LocalDate.of(2030, 1, 7);
    private static final LocalDateTime ANTES = DIA.minusDays(1).atStartOfDay();
    private static final List<RegrasAgenda.Faixa> MANHA =
            List.of(new RegrasAgenda.Faixa(LocalTime.of(9, 0), LocalTime.of(12, 0)));

    private static LocalDateTime as(int hora, int minuto) {
        return DIA.atTime(hora, minuto);
    }

    @Test
    void geraHorariosQueCabemNaFaixa() {
        assertEquals(List.of(as(9, 0), as(10, 0), as(11, 0)),
                RegrasAgenda.horariosLivres(DIA, 60, MANHA, List.of(), ANTES));
    }

    @Test
    void removeHorarioSobrepostoParcialmente() {
        var ocupado = List.of(new RegrasAgenda.Intervalo(as(9, 30), as(10, 15)));
        assertEquals(List.of(as(11, 0)),
                RegrasAgenda.horariosLivres(DIA, 60, MANHA, ocupado, ANTES));
    }

    @Test
    void permiteHorarioEncostadoEmOutro() {
        var ocupado = List.of(new RegrasAgenda.Intervalo(as(10, 0), as(11, 0)));
        assertEquals(List.of(as(9, 0), as(11, 0)),
                RegrasAgenda.horariosLivres(DIA, 60, MANHA, ocupado, ANTES));
    }

    @Test
    void naoOfereceHorarioPassado() {
        assertEquals(List.of(as(11, 0)),
                RegrasAgenda.horariosLivres(DIA, 60, MANHA, List.of(), as(10, 0)));
    }

    @Test
    void naoRepeteHorarioDeFaixasSobrepostas() {
        var faixas = List.of(MANHA.get(0), MANHA.get(0));
        assertEquals(3, RegrasAgenda.horariosLivres(DIA, 60, faixas, List.of(), ANTES).size());
    }

    @Test
    void semHorarioQuandoServicoNaoCabe() {
        assertTrue(RegrasAgenda.horariosLivres(DIA, 240, MANHA, List.of(), ANTES).isEmpty());
    }
}
