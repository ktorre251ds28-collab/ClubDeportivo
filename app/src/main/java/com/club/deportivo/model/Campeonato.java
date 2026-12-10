package com.club.deportivo.model;

import androidx.annotation.NonNull;

/**
 * Fila de la tabla campeonato.
 */
public class Campeonato {
    public int idCampeonato;
    public String denominacion;
    public String temporada;
    public int anio;
    public String fechaInicio;
    public String fechaFin;
    public int puntosVictoria = 3;
    public int puntosEmpate = 1;
    public EstadoCampeonato estado = EstadoCampeonato.EN_CURSO;

    @NonNull
    @Override
    public String toString() {
        return denominacion != null ? denominacion : "";
    }
}
