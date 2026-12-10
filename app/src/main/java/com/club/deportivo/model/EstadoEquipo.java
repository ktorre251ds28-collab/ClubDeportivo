package com.club.deportivo.model;

import androidx.annotation.Nullable;

/**
 * Estado operacional del equipo.
 */
public enum EstadoEquipo {
    ACTIVO,
    INACTIVO,
    SUSPENDIDO;

    @Nullable
    public static EstadoEquipo desdeBd(@Nullable String valor) {
        if (valor == null) return ACTIVO;
        for (EstadoEquipo e : values()) {
            if (e.name().equals(valor)) return e;
        }
        return ACTIVO;
    }
}
