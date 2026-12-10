package com.club.deportivo.model;

/**
 * Fila de la tabla partido (programación y resultado de encuentros).
 */
public class Partido {
    public int idPartido;
    public int idCampeonato;
    public int numeroJornada = 1;
    public int idEquipoLocal;
    public int idEquipoVisitante;
    public String fechaHora;
    public String cancha;
    public Integer golesLocal;
    public Integer golesVisitante;
    public EstadoPartido estado = EstadoPartido.PROGRAMADO;

    /** Campos auxiliares para la interfaz */
    public String equipoLocalNombre;
    public String equipoLocalLogo;
    public String equipoVisitanteNombre;
    public String equipoVisitanteLogo;
    public String campeonatoDenominacion;

    public String marcador() {
        if (estado == EstadoPartido.FINALIZADO && golesLocal != null && golesVisitante != null) {
            return golesLocal + " - " + golesVisitante;
        }
        return "VS";
    }
}
