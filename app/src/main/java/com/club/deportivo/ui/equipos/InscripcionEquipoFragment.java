package com.club.deportivo.ui.equipos;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.club.deportivo.data.InscripcionEquipoDao;
import com.club.deportivo.databinding.DialogNuevoCampeonatoBinding;
import com.club.deportivo.databinding.FragmentInscripcionEquipoBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoCampeonato;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.model.InscripcionEquipo;
import com.club.deportivo.model.Persona;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.FechaUtils;
import com.club.deportivo.util.FotoUtils;
import com.club.deportivo.util.SelectorFoto;
import com.club.deportivo.util.SessionManager;
import com.club.deportivo.util.Validaciones;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de registro de equipos e inscripción en campeonatos.
 */
public class InscripcionEquipoFragment extends Fragment {

    private FragmentInscripcionEquipoBinding b;
    private CampeonatoDao campeonatoDao;
    private EquipoDao equipoDao;
    private InscripcionEquipoDao inscripcionDao;
    private SessionManager sesion;

    private Campeonato campeonatoSeleccionado;
    private String logoRuta;
    private EquipoInscritoAdapter adapter;

    private final List<Campeonato> listaCampeonatos = new ArrayList<>();

    private final SelectorFoto selectorFoto = new SelectorFoto(this, ruta -> {
        logoRuta = ruta;
        if (b != null) FotoUtils.cargar(b.ivLogotipo, logoRuta, 192);
    });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentInscripcionEquipoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        requireActivity();
        campeonatoDao = new CampeonatoDao(requireContext());
        equipoDao = new EquipoDao(requireContext());
        inscripcionDao = new InscripcionEquipoDao(requireContext());
        sesion = new SessionManager(requireContext());

        adapter = new EquipoInscritoAdapter();
        b.rvEquiposInscritos.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvEquiposInscritos.setAdapter(adapter);

        b.btnBuscarDelegado.setOnClickListener(v -> buscarDelegado());
        b.btnCargarLogo.setOnClickListener(v -> selectorFoto.mostrar());
        b.btnInscribir.setOnClickListener(v -> registrarEInscribir());
        b.btnNuevoCampeonato.setOnClickListener(v -> mostrarDialogoNuevoCampeonato());

        b.etDniDelegado.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                b.tvDelegadoInfo.setVisibility(View.GONE);
                b.tilDniDelegado.setError(null);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        b.spCampeonatos.setOnItemClickListener((parent, v, position, id) -> {
            if (position >= 0 && position < listaCampeonatos.size()) {
                campeonatoSeleccionado = listaCampeonatos.get(position);
                b.tilCampeonato.setError(null);
                mostrarDetallesCampeonato();
                cargarEquiposInscritos();
            }
        });

        cargarCampeonatos();
        FotoUtils.cargar(b.ivLogotipo, logoRuta, 192);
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
                    b.spCampeonatos.setAdapter(adapterSp);

                    if (!listaCampeonatos.isEmpty()) {
                        campeonatoSeleccionado = listaCampeonatos.get(0);
                        b.spCampeonatos.setText(campeonatoSeleccionado.denominacion, false);
                        mostrarDetallesCampeonato();
                        cargarEquiposInscritos();
                    } else {
                        if (b != null) {
                            b.tilCampeonato.setError(getString(R.string.error_campeonato_requerido));
                            b.cardInfoCampeonato.setVisibility(View.GONE);
                        }
                    }
                },
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show()
        );
    }

    private void mostrarDetallesCampeonato() {
        if (campeonatoSeleccionado == null || b == null) {
            b.cardInfoCampeonato.setVisibility(View.GONE);
            return;
        }
        b.tvCampDenominacion.setText(campeonatoSeleccionado.denominacion);

        String inicioVista = FechaUtils.aVista(campeonatoSeleccionado.fechaInicio);
        String finVista = FechaUtils.aVista(campeonatoSeleccionado.fechaFin);
        String detalles = "Temporada: " + campeonatoSeleccionado.temporada + " (" + campeonatoSeleccionado.anio + ")" +
                "\nInicio: " + (inicioVista.isEmpty() ? campeonatoSeleccionado.fechaInicio : inicioVista) +
                "  |  Fin: " + (finVista.isEmpty() ? campeonatoSeleccionado.fechaFin : finVista) +
                "\nPuntos: Victoria (" + campeonatoSeleccionado.puntosVictoria + " pts), Empate (" + campeonatoSeleccionado.puntosEmpate + " pts) · Estado: " + campeonatoSeleccionado.estado.name();

        b.tvCampDetalles.setText(detalles);
        b.cardInfoCampeonato.setVisibility(View.VISIBLE);
    }

    private void cargarEquiposInscritos() {
        if (campeonatoSeleccionado == null) return;
        int idCamp = campeonatoSeleccionado.idCampeonato;
        AppExecutors.ejecutar(this,
                () -> inscripcionDao.listarPorCampeonato(idCamp),
                lista -> adapter.setLista(lista),
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show()
        );
    }

    private void buscarDelegado() {
        String dni = texto(b.etDniDelegado.getText());
        b.tilDniDelegado.setError(null);
        b.tvDelegadoInfo.setVisibility(View.GONE);

        if (!Validaciones.dniValido(dni)) {
            b.tilDniDelegado.setError(getString(R.string.error_dni));
            return;
        }

        AppExecutors.ejecutar(this,
                () -> {
                    Persona p = inscripcionDao.obtenerPersonaPorDni(dni);
                    Equipo eqExistente = equipoDao.obtenerPorDniDelegado(dni);
                    return new Object[]{p, eqExistente};
                },
                res -> {
                    Persona p = (Persona) res[0];
                    Equipo eqExistente = (Equipo) res[1];

                    if (p == null) {
                        b.tilDniDelegado.setError(getString(R.string.delegado_no_encontrado));
                        return;
                    }

                    if (!p.esDelegado) {
                        b.tilDniDelegado.setError(getString(R.string.error_delegado_no_existe));
                        return;
                    }

                    String infoStr = getString(R.string.delegado_encontrado, p.nombre + " " + p.apellidos);
                    if (eqExistente != null) {
                        infoStr += " (" + getString(R.string.error_delegado_ya_tiene_equipo, eqExistente.nombre) + ")";
                        b.tilDniDelegado.setError(getString(R.string.error_delegado_ya_tiene_equipo, eqExistente.nombre));
                    }
                    b.tvDelegadoInfo.setText(infoStr);
                    b.tvDelegadoInfo.setVisibility(View.VISIBLE);
                },
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show()
        );
    }

    private void registrarEInscribir() {
        b.tilCampeonato.setError(null);
        b.tilDniDelegado.setError(null);
        b.tilNombreEquipo.setError(null);

        if (campeonatoSeleccionado == null) {
            b.tilCampeonato.setError(getString(R.string.error_campeonato_requerido));
            return;
        }

        String dni = texto(b.etDniDelegado.getText());
        if (!Validaciones.dniValido(dni)) {
            b.tilDniDelegado.setError(getString(R.string.error_dni));
            return;
        }

        String nombreEquipo = texto(b.etNombreEquipo.getText());
        if (nombreEquipo.isEmpty()) {
            b.tilNombreEquipo.setError(getString(R.string.error_nombre_equipo_requerido));
            return;
        }

        b.btnInscribir.setEnabled(false);

        AppExecutors.ejecutar(this,
                () -> {
                    Persona del = inscripcionDao.obtenerPersonaPorDni(dni);
                    if (del == null || !del.esDelegado) {
                        return "ERROR_DELEGADO_INVALIDO";
                    }

                    Equipo equipoActual = equipoDao.obtenerPorDniDelegado(dni);
                    int idEquipo;
                    if (equipoActual != null) {
                        idEquipo = equipoActual.idEquipo;
                    } else {
                        Equipo nuevoEquipo = new Equipo();
                        nuevoEquipo.dniDelegado = dni;
                        nuevoEquipo.nombre = nombreEquipo;
                        nuevoEquipo.logotipoUrl = logoRuta;
                        nuevoEquipo.estado = EstadoEquipo.ACTIVO;
                        idEquipo = (int) equipoDao.insertar(nuevoEquipo);
                    }

                    if (inscripcionDao.estaInscrito(campeonatoSeleccionado.idCampeonato, idEquipo)) {
                        return "ERROR_YA_INSCRITO";
                    }

                    InscripcionEquipo ins = new InscripcionEquipo();
                    ins.idCampeonato = campeonatoSeleccionado.idCampeonato;
                    ins.idEquipo = idEquipo;
                    ins.fechaInscripcion = LocalDate.now().toString();
                    ins.registradoPor = sesion.getUsuarioId();
                    inscripcionDao.inscribir(ins);

                    return "OK";
                },
                resultado -> {
                    b.btnInscribir.setEnabled(true);
                    if ("ERROR_DELEGADO_INVALIDO".equals(resultado)) {
                        b.tilDniDelegado.setError(getString(R.string.error_delegado_no_existe));
                    } else if ("ERROR_YA_INSCRITO".equals(resultado)) {
                        Toast.makeText(requireContext(), R.string.error_equipo_ya_inscrito, Toast.LENGTH_LONG).show();
                    } else if ("OK".equals(resultado)) {
                        Toast.makeText(requireContext(), R.string.equipo_inscrito_ok, Toast.LENGTH_SHORT).show();
                        b.etDniDelegado.setText("");
                        b.etNombreEquipo.setText("");
                        b.tvDelegadoInfo.setVisibility(View.GONE);
                        logoRuta = null;
                        FotoUtils.cargar(b.ivLogotipo, null, 192);
                        cargarEquiposInscritos();
                    }
                },
                e -> {
                    b.btnInscribir.setEnabled(true);
                    Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void mostrarDialogoNuevoCampeonato() {
        DialogNuevoCampeonatoBinding db = DialogNuevoCampeonatoBinding.inflate(getLayoutInflater());
        db.etAnio.setText(String.valueOf(LocalDate.now().getYear()));
        db.etFechaInicio.setText(LocalDate.now().toString());
        db.etFechaFin.setText(LocalDate.now().plusMonths(4).toString());

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.titulo_nuevo_campeonato)
                .setView(db.getRoot())
                .setPositiveButton(R.string.btn_guardar, (dialog, which) -> {
                    String denom = texto(db.etDenominacion.getText());
                    String temp = texto(db.etTemporada.getText());
                    String anioStr = texto(db.etAnio.getText());
                    String inicio = texto(db.etFechaInicio.getText());
                    String fin = texto(db.etFechaFin.getText());

                    if (denom.isEmpty() || temp.isEmpty() || anioStr.isEmpty() || inicio.isEmpty() || fin.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.error_requerido, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int anioVal;
                    try {
                        anioVal = Integer.parseInt(anioStr);
                    } catch (NumberFormatException e) {
                        anioVal = LocalDate.now().getYear();
                    }

                    Campeonato nuevoC = new Campeonato();
                    nuevoC.denominacion = denom;
                    nuevoC.temporada = temp;
                    nuevoC.anio = anioVal;
                    nuevoC.fechaInicio = inicio;
                    nuevoC.fechaFin = fin;
                    nuevoC.puntosVictoria = 3;
                    nuevoC.puntosEmpate = 1;
                    nuevoC.estado = EstadoCampeonato.EN_CURSO;

                    AppExecutors.ejecutar(this,
                            () -> campeonatoDao.insertar(nuevoC),
                            id -> {
                                Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
                                cargarCampeonatos();
                            },
                            e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show()
                    );
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static String texto(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
