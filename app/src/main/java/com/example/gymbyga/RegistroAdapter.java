package com.example.gymbyga;

import android.graphics.Color;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class RegistroAdapter extends RecyclerView.Adapter<RegistroAdapter.VH> {

    public interface OnRegistroLongClick {
        void alMantenerPulsado(Registro reg);
    }

    private ArrayList<Registro> listaRegistros;
    private OnRegistroLongClick listener;

    public RegistroAdapter(ArrayList<Registro> listaRegistros, OnRegistroLongClick listener) {
        this.listaRegistros = listaRegistros;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Uso el diseño estándar de 2 líneas de Android para cada fila
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new VH(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        final Registro reg = listaRegistros.get(position);

        holder.tvLinea1.setText(reg.getPesoKg() + " kg x " + reg.getRepeticiones() + " reps");
        holder.tvLinea2.setText(reg.getFecha() + " - Rutina: " + reg.getNombreRutina());

        // Abro la edición tanto con un toque como con pulsación larga
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.alMantenerPulsado(reg);
            }
        });
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                listener.alMantenerPulsado(reg);
                return true;
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaRegistros.size();
    }

    public static class VH extends RecyclerView.ViewHolder {
        TextView tvLinea1, tvLinea2;

        public VH(@NonNull View itemView) {
            super(itemView);
            tvLinea1 = itemView.findViewById(android.R.id.text1);
            tvLinea2 = itemView.findViewById(android.R.id.text2);

            // Ajusto los colores para que peguen con el fondo oscuro de la app
            tvLinea1.setTextColor(Color.WHITE);
            tvLinea2.setTextColor(Color.parseColor("#B0B0B0"));

            // Efecto visual al tocar la fila para que se note que se puede editar
            TypedValue efecto = new TypedValue();
            itemView.getContext().getTheme().resolveAttribute(android.R.attr.selectableItemBackground, efecto, true);
            itemView.setBackgroundResource(efecto.resourceId);
        }
    }
}