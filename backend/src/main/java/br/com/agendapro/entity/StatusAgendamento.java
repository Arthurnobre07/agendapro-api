package br.com.agendapro.entity;

import java.util.EnumSet;
import java.util.Set;

public enum StatusAgendamento {
    PENDENTE,
    CONFIRMADO,
    CONCLUIDO,
    CANCELADO;

    /** Status que mantêm o horário ocupado. Agendamento cancelado libera a agenda. */
    public static final Set<StatusAgendamento> OCUPAM_HORARIO =
            EnumSet.of(PENDENTE, CONFIRMADO, CONCLUIDO);
}
