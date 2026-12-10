package com.club.deportivo.ui.fixture;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemPartidoBinding;
import com.club.deportivo.model.EstadoPartido;
import com.club.deportivo.model.Partido;
import com.club.deportivo.util.FotoUtils;

import java.util.ArrayList;
import java.util.List;

public class PartidoAdapter extends RecyclerView.Adapter<PartidoAdapter.VH> {

    public interface OnPartidoClickListener {
        void alTocarPartido(Partido partido);
    }

    private final List<Partido> lista = new ArrayList<>();
    private final OnPartidoClickListener listener;

    public PartidoAdapter(OnPartidoClickListener listener) {
        this.listener = listener;
    }

    public void setLista(List<Partido> nueva) {
        lista.clear();
        if (nueva != null) {
            lista.addAll(nueva);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPartidoBinding b = ItemPartidoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(lista.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        private final ItemPartidoBinding b;

        VH(ItemPartidoBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(Partido item, OnPartidoClickListener listener) {
            String infoHeader = "Jornada " + item.numeroJornada + " · " +
                    (item.cancha != null ? item.cancha : "Cancha") + " · " +
                    (item.fechaHora != null ? item.fechaHora : "");
            b.tvJornadaCancha.setText(infoHeader);

            b.tvLocalNombre.setText(item.equipoLocalNombre != null ? item.equipoLocalNombre : "");
            b.tvVisitanteNombre.setText(item.equipoVisitanteNombre != null ? item.equipoVisitanteNombre : "");

            b.tvMarcador.setText(item.marcador());
            b.tvEstadoPartido.setText(item.estado != null ? item.estado.name() : EstadoPartido.PROGRAMADO.name());

            FotoUtils.cargar(b.ivLogoLocal, item.equipoLocalLogo, 96);
            FotoUtils.cargar(b.ivLogoVisitante, item.equipoVisitanteLogo, 96);

            b.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.alTocarPartido(item);
                }
            });
        }
    }
}
