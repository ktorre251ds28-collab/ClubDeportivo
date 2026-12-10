package com.club.deportivo.model;

import androidx.annotation.Nullable;

/**
 * Estado de un partido del fixture.
 */
public enum EstadoPartido {
    PROGRAMADO,
    EN_JUEGO,
    FINALIZADO,
    SUSPENDIDO;

    @Nullable
    public static EstadoPartido desdeBd(@Nullable String valor) {
        if (valor == null) return PROGRAMADO;
        for (EstadoPartido e : values()) {
            if (e.name().equals(valor)) return e;
        }
        return PROGRAMADO;
    }
}
