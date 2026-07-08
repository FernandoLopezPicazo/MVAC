package com.example.mvactfg;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.util.WrappedCalculator;
import com.example.mvactfg.util.WrappedCalculator.StatsWrapped;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

/**
 * Popup (BottomSheet scrolleable) que muestra el Wrapped mensual o anual.
 */
public class WrappedDialog {

    public static void mostrarMensual(Context ctx, DatabaseHelper db, int userId) {
        StatsWrapped s = WrappedCalculator.getMesAnterior(db, userId);
        mostrar(ctx, s);
    }

    public static void mostrarAnual(Context ctx, DatabaseHelper db, int userId) {
        StatsWrapped s = WrappedCalculator.getAnioAnterior(db, userId);
        mostrar(ctx, s);
    }

    private static void mostrar(Context ctx, StatsWrapped s) {
        // Verificar que la Activity sigue activa antes de mostrar el dialog
        if (ctx instanceof android.app.Activity) {
            android.app.Activity act = (android.app.Activity) ctx;
            if (act.isFinishing() || act.isDestroyed()) return;
        }
        if (s == null) return; // null check por seguridad

        BottomSheetDialog sheet = new BottomSheetDialog(ctx,
            com.google.android.material.R.style.Theme_Material3_Light_BottomSheetDialog);

        View view = LayoutInflater.from(ctx).inflate(R.layout.dialog_wrapped, null);
        sheet.setContentView(view);
        sheet.getBehavior().setPeekHeight(1200);
        sheet.getBehavior().setSkipCollapsed(true);

        // Cabecera
        TextView txtTitulo  = view.findViewById(R.id.txtWrappedTitulo);
        TextView txtPeriodo = view.findViewById(R.id.txtWrappedPeriodo);
        TextView txtFrase   = view.findViewById(R.id.txtWrappedFrase);

        txtTitulo.setText(s.esAnual ? "🎊 Wrapped Anual" : "🎉 Wrapped Mensual");
        txtPeriodo.setText(s.periodo);
        txtFrase.setText(s.esAnual
            ? WrappedCalculator.fraseAnual(s)
            : WrappedCalculator.fraseMensual(s));

        // Pasos
        TextView txtPasos = view.findViewById(R.id.txtWrappedPasos);
        TextView txtPasosComp = view.findViewById(R.id.txtWrappedPasosComp);
        txtPasos.setText(formatNum(s.pasos));
        if (s.pasosAnterior > 0) {
            long diff = s.pasos - s.pasosAnterior;
            txtPasosComp.setText(diff >= 0
                ? String.format(Locale.getDefault(), "▲ +%s vs período anterior", formatNum(diff))
                : String.format(Locale.getDefault(), "▼ %s vs período anterior", formatNum(diff)));
            txtPasosComp.setTextColor(diff >= 0 ? 0xFF43A047 : 0xFFE53935);
        }

        // Distancia
        TextView txtKm = view.findViewById(R.id.txtWrappedKm);
        TextView txtKmComp = view.findViewById(R.id.txtWrappedKmComp);
        txtKm.setText(String.format(Locale.getDefault(), "%.1f km", s.distanciaKm));
        txtKmComp.setText(WrappedCalculator.comparativaKm(s.distanciaKm));

        // Desnivel
        TextView txtDesnivel = view.findViewById(R.id.txtWrappedDesnivel);
        TextView txtDesnivelComp = view.findViewById(R.id.txtWrappedDesnivelComp);
        txtDesnivel.setText(String.format(Locale.getDefault(), "%.0f m", s.desnivelM));
        txtDesnivelComp.setText(WrappedCalculator.comparativaEverest(s.desnivelM));

        // Calorías
        view.<TextView>findViewById(R.id.txtWrappedCalorias)
            .setText(String.format(Locale.getDefault(), "%.0f", s.calorias));

        // Actividades
        view.<TextView>findViewById(R.id.txtWrappedActividades)
            .setText(String.valueOf(s.actividades));

        // Misiones
        view.<TextView>findViewById(R.id.txtWrappedMisiones)
            .setText(String.valueOf(s.misionesCompletadas));

        // Tiempo
        int h = s.tiempoSegundos / 3600;
        int m = (s.tiempoSegundos % 3600) / 60;
        view.<TextView>findViewById(R.id.txtWrappedTiempo)
            .setText(h + "h " + m + "m");

        // Botón cerrar
        view.<MaterialButton>findViewById(R.id.btnCerrarWrapped)
            .setOnClickListener(v -> sheet.dismiss());

        try {
            sheet.show();
        } catch (Exception e) {
            android.util.Log.e("WrappedDialog", "Error mostrando Wrapped: " + e.getMessage());
        }
    }

    private static String formatNum(long n) {
        return String.format(Locale.getDefault(), "%,d", Math.abs(n)).replace(',', '.');
    }
}
