package com.example.mvactfg.misiones;

import android.content.Context;

import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.util.LogicaNegocio;
import com.example.mvactfg.model.Mision;
import com.example.mvactfg.model.PuntoInteres;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class GestorMisiones {

    public static String getFechaHoy() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    public static String getSemanaActual() {
        Calendar cal = Calendar.getInstance();
        return String.format(Locale.getDefault(), "%d-%02d",
            cal.get(Calendar.YEAR), cal.get(Calendar.WEEK_OF_YEAR));
    }

    /**
     * Asegura que el usuario tiene sus 6 misiones (3 diarias + 3 semanales).
     */
    public static void asegurarMisionesHoy(Context context, int userId) {
        DatabaseHelper db = DatabaseHelper.getInstance(context);
        String fecha  = getFechaHoy();
        String semana = getSemanaActual();

        // Caducar misiones diarias de días anteriores que quedaron ACTIVAS sin completar
        db.caducarMisionesDiariasAnteriores(userId, fecha);

        // Generar 3 diarias si no existen para hoy
        if (db.contarMisionesDiariasHoy(userId, fecha) == 0) {
            for (Mision m : GeneradorMisiones.generarMisionesDiarias(userId, fecha, semana)) {
                db.insertarMision(m);
            }
        }

        // Generar 3 semanales si no existen esta semana
        if (db.contarMisionesSemanalesHoy(userId, semana) == 0) {
            // Elegir POI para esta semana (seed por semana+userId → siempre el mismo)
            List<PuntoInteres> pois = db.getTodosPOI();
            int poiId = -1;
            String poiNombre = "";
            if (!pois.isEmpty()) {
                int seed = Integer.parseInt(semana.replace("-", "")) + userId;
                PuntoInteres poi = pois.get(Math.abs(seed) % pois.size());
                poiId = poi.getId();
                poiNombre = poi.getNombre();
            }
            for (Mision m : GeneradorMisiones.generarMisionesSemanales(
                    userId, fecha, semana, poiId, poiNombre)) {
                db.insertarMision(m);
            }
        }
    }

    /**
     * Actualiza el progreso de todas las misiones activas con los datos de la sesión.
     * Devuelve la lista de misiones recién completadas en esta sesión.
     */
    /**
     * Actualiza el progreso de las misiones usando el resumen diario ACUMULADO.
     * Así si el usuario hizo 3000 pasos en una sesión y 4000 en otra,
     * la misión de 5000 pasos se completa correctamente.
     */
    public static List<Mision> actualizarProgreso(Context context, int userId,
                                                   com.example.mvactfg.model.SesionCaminata sesionActual) {
        DatabaseHelper db = DatabaseHelper.getInstance(context);
        String fecha  = getFechaHoy();
        String semana = getSemanaActual();

        // Usar resumen diario acumulado en lugar de solo la sesión actual
        com.example.mvactfg.model.ResumenDiario resumen = db.getResumenHoy(userId, fecha);

        List<Mision> activas    = db.getMisionesHoy(userId, fecha, semana);
        List<Mision> completadas = new ArrayList<>();

        for (Mision m : activas) {
            if (m.isCompletada()) continue;
            if (Mision.TIPO_POI.equals(m.getTipo())) continue;
            if (Mision.TIPO_CARDINAL.equals(m.getTipo())) continue;

            ValidadorMisiones.ResultadoValidacion res =
                ValidadorMisiones.validarConResumen(m, sesionActual, resumen);
            String nuevoEstado = res.completada ? Mision.ESTADO_COMPLETADA : Mision.ESTADO_ACTIVA;
            db.actualizarProgresoMision(m.getId(), res.nuevoProgreso, nuevoEstado);

            if (res.completada) {
                completadas.add(m);
                int monedas = Mision.FRECUENCIA_DIARIA.equals(m.getFrecuencia()) ? 10 : 30;
                db.sumarMonedas(userId, monedas);
                LogicaNegocio.procesarMisionCompletada(context, userId, m.getXpRecompensa());
            }
        }
        return completadas;
    }
}
