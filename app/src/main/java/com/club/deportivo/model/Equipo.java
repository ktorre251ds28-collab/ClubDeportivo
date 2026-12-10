package com.club.deportivo.model;

/**
 * Fila de la tabla equipo.
 */
public class Equipo {
    public int idEquipo;
    public String dniDelegado;
    public String nombre;
    public String logotipoUrl;
    public EstadoEquipo estado = EstadoEquipo.ACTIVO;

    /** Datos auxiliares para la interfaz */
    public String delegadoNombre;
}
