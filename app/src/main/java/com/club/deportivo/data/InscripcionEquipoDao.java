package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.InscripcionEquipoT;
import com.club.deportivo.data.DbContract.PersonaT;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.model.InscripcionEquipo;
import com.club.deportivo.model.Persona;
import com.club.deportivo.model.Posicion;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla inscripcion_equipo.
 */
public class InscripcionEquipoDao {

    private final DbHelper helper;

    public InscripcionEquipoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public boolean estaInscrito(int idCampeonato, int idEquipo) {
        String sql = "SELECT 1 FROM " + InscripcionEquipoT.TABLA + " WHERE " +
                InscripcionEquipoT.ID_CAMPEONATO + " = ? AND " + InscripcionEquipoT.ID_EQUIPO + " = ? LIMIT 1";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato), String.valueOf(idEquipo)})) {
            return c.moveToFirst();
        }
    }

    public long inscribir(InscripcionEquipo i) {
        ContentValues v = new ContentValues();
        v.put(InscripcionEquipoT.ID_CAMPEONATO, i.idCampeonato);
        v.put(InscripcionEquipoT.ID_EQUIPO, i.idEquipo);
        if (i.fechaInscripcion != null) {
            v.put(InscripcionEquipoT.FECHA_INSCRIPCION, i.fechaInscripcion);
        }
        v.put(InscripcionEquipoT.REGISTRADO_POR, i.registradoPor);
        return helper.getWritableDatabase().insertOrThrow(InscripcionEquipoT.TABLA, null, v);
    }

    public List<InscripcionEquipo> listarPorCampeonato(int idCampeonato) {
        String sql = "SELECT ie.*, e.nombre AS equipo_nombre, e.logotipo_url AS equipo_logotipo_url, " +
                "e.dni_delegado AS dni_delegado, e.estado AS equipo_estado, " +
                "(p.nombre || ' ' || p.apellidos) AS delegado_nombre, c.denominacion AS campeonato_denominacion " +
                "FROM " + InscripcionEquipoT.TABLA + " ie " +
                "JOIN equipo e ON e.id_equipo = ie.id_equipo " +
                "JOIN campeonato c ON c.id_campeonato = ie.id_campeonato " +
                "LEFT JOIN persona p ON p.dni = e.dni_delegado " +
                "WHERE ie.id_campeonato = ? " +
                "ORDER BY ie.fecha_inscripcion DESC, e.nombre ASC";

        List<InscripcionEquipo> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)})) {
            int iCamp = c.getColumnIndexOrThrow(InscripcionEquipoT.ID_CAMPEONATO);
            int iEq = c.getColumnIndexOrThrow(InscripcionEquipoT.ID_EQUIPO);
            int iFecha = c.getColumnIndexOrThrow(InscripcionEquipoT.FECHA_INSCRIPCION);
            int iReg = c.getColumnIndexOrThrow(InscripcionEquipoT.REGISTRADO_POR);
            int iEqNombre = c.getColumnIndexOrThrow("equipo_nombre");
            int iEqLogo = c.getColumnIndexOrThrow("equipo_logotipo_url");
            int iDniDel = c.getColumnIndexOrThrow("dni_delegado");
            int iEqEstado = c.getColumnIndexOrThrow("equipo_estado");
            int iDelNombre = c.getColumnIndexOrThrow("delegado_nombre");
            int iCampDenom = c.getColumnIndexOrThrow("campeonato_denominacion");

            while (c.moveToNext()) {
                InscripcionEquipo item = new InscripcionEquipo();
                item.idCampeonato = c.getInt(iCamp);
                item.idEquipo = c.getInt(iEq);
                item.fechaInscripcion = c.getString(iFecha);
                item.registradoPor = c.getLong(iReg);
                item.equipoNombre = c.getString(iEqNombre);
                item.equipoLogotipoUrl = c.getString(iEqLogo);
                item.dniDelegado = c.getString(iDniDel);
                item.equipoEstado = EstadoEquipo.desdeBd(c.getString(iEqEstado));
                item.delegadoNombre = c.getString(iDelNombre);
                item.campeonatoDenominacion = c.getString(iCampDenom);
                lista.add(item);
            }
        }
        return lista;
    }

    @Nullable
    public Persona obtenerPersonaPorDni(String dni) {
        String sql = "SELECT p.*, (u.id IS NOT NULL) AS tiene_acceso FROM persona p " +
                "LEFT JOIN usuario u ON u.persona_id = p.id WHERE p.dni = ?";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{dni})) {
            if (c.moveToFirst()) {
                Persona p = new Persona();
                p.id = c.getLong(c.getColumnIndexOrThrow(PersonaT.ID));
                p.dni = c.getString(c.getColumnIndexOrThrow(PersonaT.DNI));
                p.nombre = c.getString(c.getColumnIndexOrThrow(PersonaT.NOMBRE));
                p.apellidos = c.getString(c.getColumnIndexOrThrow(PersonaT.APELLIDOS));
                p.fechaNacimiento = c.getString(c.getColumnIndexOrThrow(PersonaT.FECHA_NACIMIENTO));
                p.activo = c.getInt(c.getColumnIndexOrThrow(PersonaT.ACTIVO)) == 1;
                p.esJugador = c.getInt(c.getColumnIndexOrThrow(PersonaT.ES_JUGADOR)) == 1;
                p.esDelegado = c.getInt(c.getColumnIndexOrThrow(PersonaT.ES_DELEGADO)) == 1;
                p.posicion = Posicion.desdeBd(c.getString(c.getColumnIndexOrThrow(PersonaT.POSICION)));
                p.foto = c.getString(c.getColumnIndexOrThrow(PersonaT.FOTO));
                p.telefono = c.getString(c.getColumnIndexOrThrow(PersonaT.TELEFONO));
                p.correo = c.getString(c.getColumnIndexOrThrow(PersonaT.CORREO));
                p.consentimientoAdulto = c.getInt(c.getColumnIndexOrThrow(PersonaT.CONSENTIMIENTO)) == 1;
                p.fechaRegistro = c.getString(c.getColumnIndexOrThrow(PersonaT.FECHA_REGISTRO));
                p.tieneAcceso = c.getInt(c.getColumnIndexOrThrow("tiene_acceso")) == 1;
                return p;
            }
        }
        return null;
    }
}
