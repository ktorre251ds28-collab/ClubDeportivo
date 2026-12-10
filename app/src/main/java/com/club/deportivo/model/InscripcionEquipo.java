package com.club.deportivo.model;

/**
 * Fila de la tabla inscripcion_equipo (relación N a M entre campeonato y equipo).
 */
public class InscripcionEquipo {
    public int idCampeonato;
    public int idEquipo;
    public String fechaInscripcion;
    public long registradoPor;

    /** Campos auxiliares para la interfaz */
    public String equipoNombre;
    public String equipoLogotipoUrl;
    public String dniDelegado;
    public String delegadoNombre;
    public EstadoEquipo equipoEstado;
    public String campeonatoDenominacion;
}
