package com.example.mvactfg.historial;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mvactfg.R;
import com.example.mvactfg.model.Actividad;

import java.util.List;
import java.util.Locale;

public class ActividadAdapter extends RecyclerView.Adapter<ActividadAdapter.ViewHolder> {

    public interface OnActividadClick { void onClick(Actividad a); }

    private final List<Actividad> lista;
    private final OnActividadClick listener;

    public ActividadAdapter(List<Actividad> lista, OnActividadClick listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_actividad, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Actividad a = lista.get(position);
        h.nombre.setText(a.getNombre());
        h.fecha.setText(a.getFecha());
        h.pasos.setText(String.valueOf(a.getPasos()));
        h.distancia.setText(String.format(Locale.getDefault(), "%.2f", a.getDistanciaKm()));
        h.calorias.setText(String.format(Locale.getDefault(), "%.0f", a.getCalorias()));

        int t = a.getTiempoSegundos();
        int m = t / 60, s = t % 60;
        h.tiempo.setText(String.format(Locale.getDefault(), "%02d:%02d", m, s));

        h.itemView.setOnClickListener(v -> listener.onClick(a));
    }

    @Override public int getItemCount() { return lista.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nombre, fecha, pasos, distancia, calorias, tiempo;
        ViewHolder(View v) {
            super(v);
            nombre    = v.findViewById(R.id.txtNombreActividad);
            fecha     = v.findViewById(R.id.txtFechaActividad);
            pasos     = v.findViewById(R.id.txtItemPasos);
            distancia = v.findViewById(R.id.txtItemDistancia);
            calorias  = v.findViewById(R.id.txtItemCalorias);
            tiempo    = v.findViewById(R.id.txtItemTiempo);
        }
    }
}
