package com.club.deportivo.ui.fixture;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.club.deportivo.R;
import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.data.PartidoDao;
import com.club.deportivo.databinding.DialogResultadoPartidoBinding;
import com.club.deportivo.databinding.FragmentFixtureBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.EstadoPartido;
import com.club.deportivo.model.Partido;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de Fixture y Resultados de Partidos.
 */
public class FixtureFragment extends Fragment {

    private FragmentFixtureBinding b;
    private CampeonatoDao campeonatoDao;
    private EquipoDao equipoDao;
    private PartidoDao partidoDao;
    private SessionManager sesion;

    private Campeonato campeonatoSeleccionado;
    private Integer jornadaFiltroSeleccionada = null;
    private PartidoAdapter adapter;

    private final List<Campeonato> listaCampeonatos = new ArrayList<>();
    private final List<String> listaOpcionesJornada = new ArrayList<>();
    private final List<Integer> listaNumJornadas = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentFixtureBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        campeonatoDao = new CampeonatoDao(requireContext());
        equipoDao = new EquipoDao(requireContext());
        partidoDao = new PartidoDao(requireContext());
        sesion = new SessionManager(requireContext());

        adapter = new PartidoAdapter(this::abrirDialogoResultado);
        b.rvPartidos.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvPartidos.setAdapter(adapter);

        b.btnGenerarFixture.setOnClickListener(v -> generarFixtureAutomatico());
        b.btnNuevoPartido.setOnClickListener(v -> programarPartidoManual());

        boolean esAdmin = sesion.esAdmin();
        b.btnGenerarFixture.setVisibility(esAdmin ? View.VISIBLE : View.GONE);
        b.btnNuevoPartido.setVisibility(esAdmin ? View.VISIBLE : View.GONE);

        b.spCampeonatosFixture.setOnItemClickListener((parent, v, position, id) -> {
            if (position >= 0 && position < listaCampeonatos.size()) {
                campeonatoSeleccionado = listaCampeonatos.get(position);
                b.tilCampeonatoFixture.setError(null);
                jornadaFiltroSeleccionada = null;
                cargarJornadasYPartidos();
            }
        });

        b.spJornadaFilter.setOnItemClickListener((parent, v, position, id) -> {
            if (position == 0) {
                jornadaFiltroSeleccionada = null;
            } else if (position - 1 < listaNumJornadas.size()) {
                jornadaFiltroSeleccionada = listaNumJornadas.get(position - 1);
            }
            cargarPartidos();
        });

        cargarCampeonatos();
    }

    private void cargarCampeonatos() {
        AppExecutors.ejecutar(this,
                () -> campeonatoDao.listarActivos(),
                lista -> {
                    listaCampeonatos.clear();
                    if (lista != null) {
                        listaCampeonatos.addAll(lista);
                    }
                    ArrayAdapter<Campeonato> adapterSp = new ArrayAdapter<>(
                            requireContext(),
                            android.R.layout.simple_dropdown_item_1line,
                            listaCampeonatos);
                    b.spCampeonatosFixture.setAdapter(adapterSp);

                    if (!listaCampeonatos.isEmpty()) {
                        campeonatoSeleccionado = listaCampeonatos.get(0);
                        b.spCampeonatosFixture.setText(campeonatoSeleccionado.denominacion, false);
                        cargarJornadasYPartidos();
                    } else {
                        b.tilCampeonatoFixture.setError(getString(R.string.error_campeonato_requerido));
                    }
                },
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show()
        );
    }

    private void cargarJornadasYPartidos() {
        if (campeonatoSeleccionado == null) return;
        int idCamp = campeonatoSeleccionado.idCampeonato;

        AppExecutors.ejecutar(this,
                () -> partidoDao.obtenerJornadasDisponibles(idCamp),
                jornadas -> {
                    listaNumJornadas.clear();
                    listaOpcionesJornada.clear();
                    listaOpcionesJornada.add(getString(R.string.lbl_todas_jornadas));

                    if (jornadas != null && !jornadas.isEmpty()) {
                        listaNumJornadas.addAll(jornadas);
                        for (Integer j : jornadas) {
                            listaOpcionesJornada.add(getString(R.string.lbl_jornada, j));
                        }
                    }

                    ArrayAdapter<String> adapterJornada = new ArrayAdapter<>(
                            requireContext(),
                            android.R.layout.simple_dropdown_item_1line,
                            listaOpcionesJornada);
                    b.spJornadaFilter.setAdapter(adapterJornada);
                    b.spJornadaFilter.setText(getString(R.string.lbl_todas_jornadas), false);

                    cargarPartidos();
                },
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show()
        );
    }

    private void cargarPartidos() {
        if (campeonatoSeleccionado == null) return;
        int idCamp = campeonatoSeleccionado.idCampeonato;

        AppExecutors.ejecutar(this,
                () -> {
                    if (jornadaFiltroSeleccionada == null) {
                        return partidoDao.listarPorCampeonato(idCamp);
                    } else {
                        return partidoDao.listarPorJornada(idCamp, jornadaFiltroSeleccionada);
                    }
                },
                lista -> adapter.setLista(lista),
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show()
        );
    }

    private void generarFixtureAutomatico() {
        if (campeonatoSeleccionado == null) {
            Toast.makeText(requireContext(), R.string.error_campeonato_requerido, Toast.LENGTH_SHORT).show();
            return;
        }

        int idCamp = campeonatoSeleccionado.idCampeonato;
        AppExecutors.ejecutar(this,
                () -> partidoDao.generarFixtureTodosContraTodos(idCamp, "Cancha Principal"),
                exito -> {
                    if (exito) {
                        Toast.makeText(requireContext(), R.string.fixture_generado_ok, Toast.LENGTH_SHORT).show();
                        cargarJornadasYPartidos();
                    } else {
                        Toast.makeText(requireContext(), R.string.fixture_generado_error, Toast.LENGTH_LONG).show();
                    }
                },
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show()
        );
    }

    private void programarPartidoManual() {
        if (campeonatoSeleccionado == null) return;

        AppExecutors.ejecutar(this,
                () -> equipoDao.listarTodos(),
                equipos -> {
                    if (equipos == null || equipos.size() < 2) {
                        Toast.makeText(requireContext(), R.string.fixture_generado_error, Toast.LENGTH_LONG).show();
                        return;
                    }

                    Partido p = new Partido();
                    p.idCampeonato = campeonatoSeleccionado.idCampeonato;
                    p.numeroJornada = 1;
                    p.idEquipoLocal = equipos.get(0).idEquipo;
                    p.idEquipoVisitante = equipos.get(1).idEquipo;
                    p.fechaHora = LocalDate.now().toString();
                    p.cancha = "Cancha Principal";
                    p.estado = EstadoPartido.PROGRAMADO;

                    AppExecutors.ejecutar(this,
                            () -> partidoDao.insertar(p),
                            id -> {
                                Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
                                cargarJornadasYPartidos();
                            },
                            e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show()
                    );
                },
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show()
        );
    }

    private void abrirDialogoResultado(Partido partido) {
        if (!sesion.esAdmin() && !sesion.esDelegado()) return;

        DialogResultadoPartidoBinding db = DialogResultadoPartidoBinding.inflate(getLayoutInflater());
        String vsTitle = (partido.equipoLocalNombre != null ? partido.equipoLocalNombre : "Local") + " vs " +
                (partido.equipoVisitanteNombre != null ? partido.equipoVisitanteNombre : "Visitante");
        db.tvTituloDialogPart.setText(vsTitle);

        if (partido.golesLocal != null) db.etGolesLocal.setText(String.valueOf(partido.golesLocal));
        if (partido.golesVisitante != null) db.etGolesVisitante.setText(String.valueOf(partido.golesVisitante));

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.titulo_resultado_partido)
                .setView(db.getRoot())
                .setPositiveButton(R.string.btn_guardar, (dialog, which) -> {
                    String gLStr = db.etGolesLocal.getText() == null ? "" : db.etGolesLocal.getText().toString().trim();
                    String gVStr = db.etGolesVisitante.getText() == null ? "" : db.etGolesVisitante.getText().toString().trim();

                    if (gLStr.isEmpty() || gVStr.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.error_requerido, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int gL = Integer.parseInt(gLStr);
                    int gV = Integer.parseInt(gVStr);

                    AppExecutors.ejecutar(this,
                            () -> {
                                partidoDao.actualizarResultado(partido.idPartido, gL, gV, EstadoPartido.FINALIZADO);
                                return true;
                            },
                            ok -> {
                                Toast.makeText(requireContext(), R.string.resultado_guardado_ok, Toast.LENGTH_SHORT).show();
                                cargarPartidos();
                            },
                            e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show()
                    );
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
