package com.example.mvactfg.misiones;

import android.location.Location;

import com.example.mvactfg.model.Mision;
import com.example.mvactfg.model.PuntoInteres;
import com.example.mvactfg.model.SesionCaminata;
import com.example.mvactfg.model.ResumenDiario;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Comprueba el progreso y completitud de cada tipo de misión.
 * Se llama desde el TrackingService en tiempo real.
 */
public class ValidadorMisiones {

    /**
     * Resultado de la validación — nuevo progreso y si se completó.
     */
    public static class ResultadoValidacion {
        public final double  nuevoProgreso;
        public final boolean completada;
        public final String  mensajeProgreso; // para mostrar en UI

        public ResultadoValidacion(double nuevoProgreso, boolean completada, String mensaje) {
            this.nuevoProgreso   = nuevoProgreso;
            this.completada      = completada;
            this.mensajeProgreso = mensaje;
        }
    }

    /**
     * Valida el progreso de una misión según los datos de la sesión actual.
     */
    public static ResultadoValidacion validar(Mision mision, SesionCaminata sesion) {
        if (mision.isCompletada()) {
            return new ResultadoValidacion(mision.getObjetivo(), true, "Completada");
        }

        switch (mision.getTipo()) {
            case Mision.TIPO_PASOS:
                return validarPasos(mision, sesion);
            case Mision.TIPO_DESNIVEL:
                return validarDesnivel(mision, sesion);
            case Mision.TIPO_VELOCIDAD:
                return validarVelocidad(mision, sesion);
            case Mision.TIPO_CARDINAL:
                return validarCardinal(mision, sesion);
            default:
                return new ResultadoValidacion(mision.getProgresoActual(), false, "");
        }
    }

    // Pasos
    private static ResultadoValidacion validarPasos(Mision m, SesionCaminata s) {
        double progreso = Math.max(m.getProgresoActual(), s.getPasos());
        boolean ok = progreso >= m.getObjetivo();
        String msg = (int) progreso + " / " + (int) m.getObjetivo() + " pasos";
        return new ResultadoValidacion(progreso, ok, msg);
    }

    // Desnivel
    private static ResultadoValidacion validarDesnivel(Mision m, SesionCaminata s) {
        double progreso = Math.max(m.getProgresoActual(), s.getDesnivel());
        boolean ok = progreso >= m.getObjetivo();
        String msg = String.format(java.util.Locale.getDefault(),
            "%.0f / %.0f m ascendidos", progreso, m.getObjetivo());
        return new ResultadoValidacion(progreso, ok, msg);
    }

    // Velocidad
    private static ResultadoValidacion validarVelocidad(Mision m, SesionCaminata s) {
        try {
            JSONObject extra = new JSONObject(m.getDatosExtra());
            double velObjetivo = extra.getDouble("vel");
            // Progreso = distancia recorrida manteniendo la velocidad objetivo
            // Se cuenta si la velocidad media es >= objetivo
            double distancia = s.getDistanciaKm();
            double velMedia  = s.getVelocidadMedia();
            // >= : mantener O superar la velocidad objetivo cuenta
            double progreso  = velMedia >= velObjetivo ? distancia : m.getProgresoActual();
            progreso = Math.max(m.getProgresoActual(), progreso);
            boolean ok = progreso >= m.getObjetivo();
            String msg = String.format(java.util.Locale.getDefault(),
                "%.2f / %.2f km a ≥%.1f km/h", progreso, m.getObjetivo(), velObjetivo);
            return new ResultadoValidacion(progreso, ok, msg);
        } catch (Exception e) {
            return new ResultadoValidacion(m.getProgresoActual(), false, "");
        }
    }

    // Cardinal
    /**
     * Valida la misión cardinal tramo a tramo.
     * El progreso = número de tramos completados.
     */
    public static ResultadoValidacion validarCardinal(Mision m, SesionCaminata s) {
        // El progreso detallado de la misión cardinal se gestiona en MisionCardinalTracker
        // Aquí solo devolvemos el estado actual
        double progreso = m.getProgresoActual();
        boolean ok = progreso >= m.getObjetivo();
        String msg = (int) progreso + " / " + (int) m.getObjetivo() + " tramos";
        return new ResultadoValidacion(progreso, ok, msg);
    }

    // Validación con resumen diario acumulado

    /**
     * Valida una misión usando el resumen diario acumulado en lugar de solo la sesión actual.
     * Para misiones de velocidad sigue usando la sesión (velocidad no es acumulable).
     */
    public static ResultadoValidacion validarConResumen(Mision mision,
                                                         SesionCaminata sesion,
                                                         com.example.mvactfg.model.ResumenDiario resumen) {
        if (mision.isCompletada()) return new ResultadoValidacion(mision.getObjetivo(), true, "Completada ✓");

        switch (mision.getTipo()) {
            case Mision.TIPO_PASOS:
                // Usar pasos acumulados del día
                double pasosHoy = resumen != null ? resumen.getPasos() : sesion.getPasos();
                pasosHoy = Math.max(pasosHoy, sesion.getPasos()); // tomar el mayor
                boolean okP = pasosHoy >= mision.getObjetivo();
                return new ResultadoValidacion(pasosHoy, okP,
                    (int) pasosHoy + " / " + (int) mision.getObjetivo() + " pasos");

            case Mision.TIPO_DESNIVEL:
                // Usar desnivel acumulado del día
                double desnHoy = resumen != null ? resumen.getDesnivel() : sesion.getDesnivel();
                desnHoy = Math.max(desnHoy, sesion.getDesnivel());
                boolean okD = desnHoy >= mision.getObjetivo();
                return new ResultadoValidacion(desnHoy, okD,
                    String.format(java.util.Locale.getDefault(), "%.0f / %.0f m", desnHoy, mision.getObjetivo()));

            case Mision.TIPO_VELOCIDAD:
                // Velocidad: usar la sesión actual (no acumulable)
                return validarVelocidad(mision, sesion);

            default:
                return validar(mision, sesion);
        }
    }

    // POI
    /**
     * Valida si el usuario está dentro del radio de un POI.
     */
    public static ResultadoValidacion validarPOI(Mision m, double userLat, double userLng,
                                                  PuntoInteres poi) {
        float[] distancia = new float[1];
        Location.distanceBetween(userLat, userLng, poi.getLatitud(), poi.getLongitud(), distancia);

        boolean dentroRadio = distancia[0] <= PuntoInteres.RADIO_METROS;
        double progreso = dentroRadio ? 1 : 0;
        String msg = dentroRadio
            ? "¡Llegaste! " + poi.getNombre()
            : String.format(java.util.Locale.getDefault(), "%.0f m restantes", distancia[0]);
        return new ResultadoValidacion(progreso, dentroRadio, msg);
    }

    /**
     * Calcula la dirección cardinal principal entre dos ubicaciones.
     * Devuelve "N", "S", "E" u "O".
     */
    public static String calcularDireccionCardinal(double lat1, double lng1,
                                                    double lat2, double lng2) {
        double dLat = lat2 - lat1;
        double dLng = lng2 - lng1;

        // Eje dominante
        if (Math.abs(dLat) >= Math.abs(dLng)) {
            return dLat >= 0 ? "N" : "S";
        } else {
            return dLng >= 0 ? "E" : "O";
        }
    }
}
