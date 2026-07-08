package com.example.mvactfg.util;

import android.app.Activity;
import android.app.Dialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.mvactfg.R;

import java.util.Locale;

/**
 * Diálogo que muestra el XP ganado al terminar una actividad.
 * Si subió de nivel lo celebra. Al cerrar ejecuta el callback (p.ej. finish()).
 */
public class DialogoXP {

    public interface OnCerrarListener {
        void onCerrar();
    }

    public static void mostrar(Activity activity,
                                NivelCalculator.ResultadoXP resultado,
                                OnCerrarListener onCerrar) {
        if (resultado == null) {
            if (onCerrar != null) onCerrar.onCerrar();
            return;
        }

        Dialog dialog = new Dialog(activity);
        View view = LayoutInflater.from(activity)
                .inflate(R.layout.dialog_subida_nivel, null);
        dialog.setContentView(view);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.setCancelable(false);

        TextView txtTitulo    = view.findViewById(R.id.txtDialogoTitulo);
        TextView txtNivel     = view.findViewById(R.id.txtDialogoNivel);
        TextView txtXP        = view.findViewById(R.id.txtDialogoXP);
        TextView txtXPTotal   = view.findViewById(R.id.txtDialogoXPTotal);
        TextView txtSiguiente = view.findViewById(R.id.txtDialogoSiguiente);
        ProgressBar progress  = view.findViewById(R.id.progressNivel);

        // Título
        if (resultado.subioDeNivel) {
            txtTitulo.setText(resultado.nivelesSubidos == 1
                ? "¡Subiste de nivel!" : "¡+" + resultado.nivelesSubidos + " niveles!");
        } else {
            txtTitulo.setText("¡Actividad completada!");
        }

        txtNivel.setText("Nivel " + resultado.nivelNuevo);
        txtXP.setText("+" + resultado.xpGanado + " XP ganados");
        txtXPTotal.setText("Total: " + resultado.xpTotal + " XP");

        // Progreso
        if (resultado.nivelNuevo >= NivelCalculator.NIVEL_MAX) {
            txtSiguiente.setText("¡Nivel máximo alcanzado!");
            progress.setProgress(100);
        } else {
            int xpSiguiente = NivelCalculator.xpParaAlcanzarNivel(resultado.nivelNuevo);
            int xpRestante  = xpSiguiente - resultado.xpTotal;
            int porcentaje  = NivelCalculator.porcentajeProgreso(
                    resultado.xpTotal, resultado.nivelNuevo);
            txtSiguiente.setText(String.format(Locale.getDefault(),
                    "Siguiente nivel: %d XP restantes", xpRestante));
            progress.setProgress(porcentaje);
        }

        view.findViewById(R.id.btnDialogoCerrar).setOnClickListener(v -> {
            dialog.dismiss();
            if (onCerrar != null) onCerrar.onCerrar();
        });

        dialog.show();
    }
}
