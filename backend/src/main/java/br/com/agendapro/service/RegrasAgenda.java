package br.com.agendapro.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** Regras de horário sem dependência de banco, para facilitar os testes. */
public final class RegrasAgenda {

    private static final ZoneId FUSO = ZoneId.of("America/Maceio");

    private RegrasAgenda() {
    }

    /** Faixa de atendimento de um dia (disponibilidade). */
    public record Faixa(LocalTime inicio, LocalTime fim) {
    }

    /** Período ocupado: bloqueio ou agendamento. */
    public record Intervalo(LocalDateTime inicio, LocalDateTime fim) {
    }

    public static LocalDateTime agora() {
        return LocalDateTime.now(FUSO);
    }

    /** Intervalos que apenas se encostam (um termina quando o outro começa) não conflitam. */
    public static boolean sobrepoe(Intervalo a, Intervalo b) {
        return a.inicio().isBefore(b.fim()) && a.fim().isAfter(b.inicio());
    }

    public static List<LocalDateTime> horariosLivres(
            LocalDate data,
            int duracaoMinutos,
            List<Faixa> faixas,
            List<Intervalo> ocupados,
            LocalDateTime agora) {

        TreeSet<LocalDateTime> horarios = new TreeSet<>();
        for (Faixa faixa : faixas) {
            LocalDateTime cursor = LocalDateTime.of(data, faixa.inicio());
            LocalDateTime limite = LocalDateTime.of(data, faixa.fim());

            while (!cursor.plusMinutes(duracaoMinutos).isAfter(limite)) {
                Intervalo vaga = new Intervalo(cursor, cursor.plusMinutes(duracaoMinutos));
                if (cursor.isAfter(agora) && ocupados.stream().noneMatch(o -> sobrepoe(vaga, o))) {
                    horarios.add(cursor);
                }
                cursor = cursor.plusMinutes(duracaoMinutos);
            }
        }
        return new ArrayList<>(horarios);
    }
}
