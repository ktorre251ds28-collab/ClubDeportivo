package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.EquipoT;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla equipo.
 */
public class EquipoDao {

    private static final String SELECT_BASE =
            "SELECT e.*, (p.nombre || ' ' || p.apellidos) AS delegado_nombre " +
            "FROM equipo e LEFT JOIN persona p ON p.dni = e.dni_delegado ";

    private final DbHelper helper;

    public EquipoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    @Nullable
    public Equipo obtenerPorDniDelegado(String dniDelegado) {
        String sql = SELECT_BASE + "WHERE e.dni_delegado = ?";
        List<Equipo> lista = leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{dniDelegado}));
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Nullable
    public Equipo obtenerPorId(int idEquipo) {
        String sql = SELECT_BASE + "WHERE e.id_equipo = ?";
        List<Equipo> lista = leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idEquipo)}));
        return lista.isEmpty() ? null : lista.get(0);
    }

    public boolean existeDniDelegado(String dniDelegado, int excluirIdEquipo) {
        String sql = "SELECT 1 FROM " + EquipoT.TABLA + " WHERE " + EquipoT.DNI_DELEGADO + " = ? AND " + EquipoT.ID + " <> ? LIMIT 1";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{dniDelegado, String.valueOf(excluirIdEquipo)})) {
            return c.moveToFirst();
        }
    }

    public long insertar(Equipo eq) {
        ContentValues v = aValores(eq);
        return helper.getWritableDatabase().insertOrThrow(EquipoT.TABLA, null, v);
    }

    public void actualizar(Equipo eq) {
        ContentValues v = aValores(eq);
        helper.getWritableDatabase().update(EquipoT.TABLA, v, EquipoT.ID + " = ?", new String[]{String.valueOf(eq.idEquipo)});
    }

    public List<Equipo> listarTodos() {
        String sql = SELECT_BASE + "ORDER BY e.nombre COLLATE NOCASE";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, null));
    }

    private ContentValues aValores(Equipo e) {
        ContentValues v = new ContentValues();
        v.put(EquipoT.DNI_DELEGADO, e.dniDelegado);
        v.put(EquipoT.NOMBRE, e.nombre);
        v.put(EquipoT.LOGOTIPO_URL, e.logotipoUrl);
        v.put(EquipoT.ESTADO, e.estado != null ? e.estado.name() : EstadoEquipo.ACTIVO.name());
        return v;
    }

    private List<Equipo> leerLista(Cursor c) {
        List<Equipo> lista = new ArrayList<>();
        try {
            int iId = c.getColumnIndexOrThrow(EquipoT.ID);
            int iDni = c.getColumnIndexOrThrow(EquipoT.DNI_DELEGADO);
            int iNombre = c.getColumnIndexOrThrow(EquipoT.NOMBRE);
            int iLogo = c.getColumnIndexOrThrow(EquipoT.LOGOTIPO_URL);
            int iEstado = c.getColumnIndexOrThrow(EquipoT.ESTADO);
            int iDelNombre = c.getColumnIndexOrThrow("delegado_nombre");

            while (c.moveToNext()) {
                Equipo item = new Equipo();
                item.idEquipo = c.getInt(iId);
                item.dniDelegado = c.getString(iDni);
                item.nombre = c.getString(iNombre);
                item.logotipoUrl = c.getString(iLogo);
                item.estado = EstadoEquipo.desdeBd(c.getString(iEstado));
                item.delegadoNombre = c.getString(iDelNombre);
                lista.add(item);
            }
        } finally {
            c.close();
        }
        return lista;
    }
}
