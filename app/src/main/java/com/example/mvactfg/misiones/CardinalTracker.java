package com.example.mvactfg.misiones;

import com.example.mvactfg.util.OrientacionSensor;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Gestiona el progreso en tiempo real de la misión cardinal.
 *
 * Sistema de 90° por sector:
 *   Norte:  315°–45°
 *   Este:   45°–135°
 *   Sur:    135°–225°
 *   Oeste:  225°–315°
 *
 *
 * Los tramos se completan en orden secuencial.
 * Al completar todos los tramos, la misión está completada.
 */
public class CardinalTracker {

    private JSONArray tramos;
    private int       tramoActual;   // índice del tramo en curso
    private int       pasosEnTramo;  // pasos acumulados en el tramo actual

    // Info del tramo actual para mostrar en UI
    private String  dirTramoActual;
    private int     objetivoTramoActual;

    public CardinalTracker(String datosExtraJson) {
        try {
            tramos = new JSONArray(datosExtraJson);
            tramoActual  = recuperarTramoActual();
            pasosEnTramo = recuperarPasosEnTramo();
            cargarTramoActual();
        } catch (Exception e) {
            tramos       = new JSONArray();
            tramoActual  = 0;
            pasosEnTramo = 0;
        }
    }

    /**
     * Procesa un tick de 1 segundo.
     * pasosNuevos pasos dados en este segundo
     * azimuth orientación actual del móvil (0–360°)
     * true si se completó un tramo nuevo en este tick
     */
    public boolean tick(int pasosNuevos, float azimuth) {
        if (tramoActual >= tramos.length() || pasosNuevos <= 0) return false;

        String dirActual = OrientacionSensor.azimuthADireccion(azimuth);

        // Solo sumar si la dirección coincide con el tramo activo
        if (dirActual.equals(dirTramoActual)) {
            pasosEnTramo += pasosNuevos;

            // Guardar progreso en el JSON
            try {
                JSONObject tramo = tramos.getJSONObject(tramoActual);
                tramo.put("progreso", pasosEnTramo);
            } catch (Exception ignored) {}

            // Comprobar si el tramo está completado
            if (pasosEnTramo >= objetivoTramoActual) {
                tramoActual++;
                pasosEnTramo = 0;
                cargarTramoActual();
                return true; // tramo completado
            }
        }
        return false;
    }

    /** Número de tramos completados (= progreso de la misión) */
    public int tramosCompletados() { return tramoActual; }

    /** Total de tramos de la misión */
    public int totalTramos() { return tramos.length(); }

    /** true si todos los tramos están completados */
    public boolean misionCompletada() { return tramoActual >= tramos.length(); }

    /** Dirección del tramo actual ("N","S","E","O") */
    public String getDirTramoActual() { return dirTramoActual != null ? dirTramoActual : ""; }

    /** Pasos acumulados en el tramo actual */
    public int getPasosEnTramo() { return pasosEnTramo; }

    /** Objetivo de pasos del tramo actual */
    public int getObjetivoTramoActual() { return objetivoTramoActual; }

    /** JSON actualizado con el progreso — para guardar en BD */
    public String getDatosExtraActualizados() { return tramos.toString(); }

    /** Texto descriptivo del tramo actual para mostrar en UI */
    public String getDescripcionTramoActual() {
        if (misionCompletada()) return "¡Ruta completada!";
        return pasosEnTramo + " / " + objetivoTramoActual + " pasos al "
            + OrientacionSensor.nombreDireccion(dirTramoActual)
            + " (tramo " + (tramoActual + 1) + "/" + tramos.length() + ")";
    }



    private void cargarTramoActual() {
        if (tramoActual >= tramos.length()) {
            dirTramoActual       = "";
            objetivoTramoActual  = 0;
            return;
        }
        try {
            JSONObject tramo     = tramos.getJSONObject(tramoActual);
            dirTramoActual       = tramo.getString("direccion");
            objetivoTramoActual  = tramo.getInt("pasos");
        } catch (Exception e) {
            dirTramoActual      = "";
            objetivoTramoActual = 0;
        }
    }

    private int recuperarTramoActual() {
        // Buscar el primer tramo no completado
        try {
            for (int i = 0; i < tramos.length(); i++) {
                JSONObject t = tramos.getJSONObject(i);
                int progreso  = t.optInt("progreso", 0);
                int objetivo  = t.getInt("pasos");
                if (progreso < objetivo) return i;
            }
        } catch (Exception ignored) {}
        return tramos.length(); // todos completados
    }

    private int recuperarPasosEnTramo() {
        try {
            if (tramoActual < tramos.length()) {
                return tramos.getJSONObject(tramoActual).optInt("progreso", 0);
            }
        } catch (Exception ignored) {}
        return 0;
    }
}
