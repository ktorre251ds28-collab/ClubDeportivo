package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.club.deportivo.data.DbContract.PartidoT;
import com.club.deportivo.model.EstadoPartido;
import com.club.deportivo.model.InscripcionEquipo;
import com.club.deportivo.model.Partido;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla partido (Fixture).
 */
public class PartidoDao {

    private static final String SELECT_BASE =
            "SELECT p.*, el.nombre AS local_nombre, el.logotipo_url AS local_logo, " +
            "ev.nombre AS visitante_nombre, ev.logotipo_url AS visitante_logo, " +
            "c.denominacion AS campeonato_denominacion " +
            "FROM partido p " +
            "JOIN equipo el ON el.id_equipo = p.id_equipo_local " +
            "JOIN equipo ev ON ev.id_equipo = p.id_equipo_visitante " +
            "JOIN campeonato c ON c.id_campeonato = p.id_campeonato ";

    private final DbHelper helper;
    private final InscripcionEquipoDao inscripcionDao;

    public PartidoDao(Context context) {
        this.helper = DbHelper.get(context);
        this.inscripcionDao = new InscripcionEquipoDao(context);
    }

    public long insertar(Partido p) {
        ContentValues v = aValores(p);
        return helper.getWritableDatabase().insertOrThrow(PartidoT.TABLA, null, v);
    }

    public void actualizarResultado(int idPartido, int golesLocal, int golesVisitante, EstadoPartido estado) {
        ContentValues v = new ContentValues();
        v.put(PartidoT.GOLES_LOCAL, golesLocal);
        v.put(PartidoT.GOLES_VISITANTE, golesVisitante);
        v.put(PartidoT.ESTADO, estado != null ? estado.name() : EstadoPartido.FINALIZADO.name());
        helper.getWritableDatabase().update(PartidoT.TABLA, v, PartidoT.ID + " = ?", new String[]{String.valueOf(idPartido)});
    }

    public List<Partido> listarPorCampeonato(int idCampeonato) {
        String sql = SELECT_BASE + "WHERE p.id_campeonato = ? ORDER BY p.numero_jornada ASC, p.id_partido ASC";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)}));
    }

    public List<Partido> listarPorJornada(int idCampeonato, int numeroJornada) {
        String sql = SELECT_BASE + "WHERE p.id_campeonato = ? AND p.numero_jornada = ? ORDER BY p.id_partido ASC";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato), String.valueOf(numeroJornada)}));
    }

    public List<Integer> obtenerJornadasDisponibles(int idCampeonato) {
        String sql = "SELECT DISTINCT " + PartidoT.NUMERO_JORNADA + " FROM " + PartidoT.TABLA +
                " WHERE " + PartidoT.ID_CAMPEONATO + " = ? ORDER BY " + PartidoT.NUMERO_JORNADA + " ASC";
        List<Integer> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)})) {
            while (c.moveToNext()) {
                lista.add(c.getInt(0));
            }
        }
        return lista;
    }

    /**
     * Genera automáticamente el fixture todos contra todos para un campeonato.
     */
    public boolean generarFixtureTodosContraTodos(int idCampeonato, String canchaDefecto) {
        List<InscripcionEquipo> equiposInscritos = inscripcionDao.listarPorCampeonato(idCampeonato);
        if (equiposInscritos.size() < 2) {
            return false;
        }

        List<Integer> idsEquipos = new ArrayList<>();
        for (InscripcionEquipo ie : equiposInscritos) {
            idsEquipos.add(ie.idEquipo);
        }

        // Algoritmo de Round-Robin (Todos contra todos)
        int n = idsEquipos.size();
        boolean esImpar = (n % 2 != 0);
        if (esImpar) {
            idsEquipos.add(-1); // Comodín descanso
            n++;
        }

        int totalJornadas = n - 1;
        int partidosPorJornada = n / 2;

        helper.getWritableDatabase().beginTransaction();
        try {
            // Limpiar partidos existentes para este campeonato
            helper.getWritableDatabase().delete(PartidoT.TABLA, PartidoT.ID_CAMPEONATO + " = ?", new String[]{String.valueOf(idCampeonato)});

            for (int jornada = 0; jornada < totalJornadas; jornada++) {
                for (int match = 0; match < partidosPorJornada; match++) {
                    int localIdx = (jornada + match) % (n - 1);
                    int visitanteIdx = (n - 1 - match + jornada) % (n - 1);

                    if (match == 0) {
                        visitanteIdx = n - 1;
                    }

                    int localId = idsEquipos.get(localIdx);
                    int visitanteId = idsEquipos.get(visitanteIdx);

                    if (localId != -1 && visitanteId != -1) {
                        Partido p = new Partido();
                        p.idCampeonato = idCampeonato;
                        p.numeroJornada = jornada + 1;
                        p.idEquipoLocal = localId;
                        p.idEquipoVisitante = visitanteId;
                        p.fechaHora = "Jornada " + (jornada + 1);
                        p.cancha = canchaDefecto != null && !canchaDefecto.isEmpty() ? canchaDefecto : "Cancha Principal";
                        p.estado = EstadoPartido.PROGRAMADO;
                        insertar(p);
                    }
                }
            }
            helper.getWritableDatabase().setTransactionSuccessful();
            return true;
        } finally {
            helper.getWritableDatabase().endTransaction();
        }
    }

    private ContentValues aValores(Partido p) {
        ContentValues v = new ContentValues();
        v.put(PartidoT.ID_CAMPEONATO, p.idCampeonato);
        v.put(PartidoT.NUMERO_JORNADA, p.numeroJornada);
        v.put(PartidoT.ID_EQUIPO_LOCAL, p.idEquipoLocal);
        v.put(PartidoT.ID_EQUIPO_VISITANTE, p.idEquipoVisitante);
        v.put(PartidoT.FECHA_HORA, p.fechaHora);
        v.put(PartidoT.CANCHA, p.cancha);
        if (p.golesLocal != null) v.put(PartidoT.GOLES_LOCAL, p.golesLocal);
        else v.putNull(PartidoT.GOLES_LOCAL);
        if (p.golesVisitante != null) v.put(PartidoT.GOLES_VISITANTE, p.golesVisitante);
        else v.putNull(PartidoT.GOLES_VISITANTE);
        v.put(PartidoT.ESTADO, p.estado != null ? p.estado.name() : EstadoPartido.PROGRAMADO.name());
        return v;
    }

    private List<Partido> leerLista(Cursor c) {
        List<Partido> lista = new ArrayList<>();
        try {
            int iId = c.getColumnIndexOrThrow(PartidoT.ID);
            int iCamp = c.getColumnIndexOrThrow(PartidoT.ID_CAMPEONATO);
            int iJornada = c.getColumnIndexOrThrow(PartidoT.NUMERO_JORNADA);
            int iEqLocal = c.getColumnIndexOrThrow(PartidoT.ID_EQUIPO_LOCAL);
            int iEqVisit = c.getColumnIndexOrThrow(PartidoT.ID_EQUIPO_VISITANTE);
            int iFechaHora = c.getColumnIndexOrThrow(PartidoT.FECHA_HORA);
            int iCancha = c.getColumnIndexOrThrow(PartidoT.CANCHA);
            int iGolesL = c.getColumnIndexOrThrow(PartidoT.GOLES_LOCAL);
            int iGolesV = c.getColumnIndexOrThrow(PartidoT.GOLES_VISITANTE);
            int iEstado = c.getColumnIndexOrThrow(PartidoT.ESTADO);
            int iLocNombre = c.getColumnIndexOrThrow("local_nombre");
            int iLocLogo = c.getColumnIndexOrThrow("local_logo");
            int iVisNombre = c.getColumnIndexOrThrow("visitante_nombre");
            int iVisLogo = c.getColumnIndexOrThrow("visitante_logo");
            int iCampDenom = c.getColumnIndexOrThrow("campeonato_denominacion");

            while (c.moveToNext()) {
                Partido p = new Partido();
                p.idPartido = c.getInt(iId);
                p.idCampeonato = c.getInt(iCamp);
                p.numeroJornada = c.getInt(iJornada);
                p.idEquipoLocal = c.getInt(iEqLocal);
                p.idEquipoVisitante = c.getInt(iEqVisit);
                p.fechaHora = c.getString(iFechaHora);
                p.cancha = c.getString(iCancha);
                p.golesLocal = c.isNull(iGolesL) ? null : c.getInt(iGolesL);
                p.golesVisitante = c.isNull(iGolesV) ? null : c.getInt(iGolesV);
                p.estado = EstadoPartido.desdeBd(c.getString(iEstado));
                p.equipoLocalNombre = c.getString(iLocNombre);
                p.equipoLocalLogo = c.getString(iLocLogo);
                p.equipoVisitanteNombre = c.getString(iVisNombre);
                p.equipoVisitanteLogo = c.getString(iVisLogo);
                p.campeonatoDenominacion = c.getString(iCampDenom);
                lista.add(p);
            }
        } finally {
            c.close();
        }
        return lista;
    }
}
