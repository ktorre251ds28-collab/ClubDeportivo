package com.club.deportivo.ui.equipos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemEquipoInscritoBinding;
import com.club.deportivo.model.InscripcionEquipo;
import com.club.deportivo.util.FotoUtils;

import java.util.ArrayList;
import java.util.List;

public class EquipoInscritoAdapter extends RecyclerView.Adapter<EquipoInscritoAdapter.VH> {

    private final List<InscripcionEquipo> lista = new ArrayList<>();

    public void setLista(List<InscripcionEquipo> nueva) {
        lista.clear();
        if (nueva != null) {
            lista.addAll(nueva);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEquipoInscritoBinding b = ItemEquipoInscritoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(lista.get(position));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        private final ItemEquipoInscritoBinding b;

        VH(ItemEquipoInscritoBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(InscripcionEquipo item) {
            b.tvNombreEquipo.setText(item.equipoNombre != null ? item.equipoNombre : "");

            String delInfo = "DNI: " + (item.dniDelegado != null ? item.dniDelegado : "") +
                    (item.delegadoNombre != null && !item.delegadoNombre.isEmpty() ? " - " + item.delegadoNombre : "");
            b.tvDelegadoInfo.setText(delInfo);

            String estadoFecha = "Estado: " + (item.equipoEstado != null ? item.equipoEstado.name() : "ACTIVO") +
                    (item.fechaInscripcion != null ? " · Inscrito: " + item.fechaInscripcion : "");
            b.tvEstadoFecha.setText(estadoFecha);

            FotoUtils.cargar(b.ivLogoItem, item.equipoLogotipoUrl, 96);
        }
    }
}
