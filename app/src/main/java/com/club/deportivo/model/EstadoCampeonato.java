package com.club.deportivo.model;

import androidx.annotation.Nullable;

/**
 * Estado del campeonato.
 */
public enum EstadoCampeonato {
    PLANIFICADO,
    EN_CURSO,
    FINALIZADO;

    @Nullable
    public static EstadoCampeonato desdeBd(@Nullable String valor) {
        if (valor == null) return EN_CURSO;
        for (EstadoCampeonato e : values()) {
            if (e.name().equals(valor)) return e;
        }
        return EN_CURSO;
    }
}
