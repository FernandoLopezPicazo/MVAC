package com.example.mvactfg.util;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/**
 * Gestiona el sensor TYPE_ROTATION_VECTOR para obtener el azimuth (orientación)
 * del dispositivo respecto al norte magnético.
 *
 * Uso:
 *   OrientacionSensor sensor = new OrientacionSensor(context, azimuth -> { ... });
 *   sensor.iniciar();
 *   sensor.parar();
 *
 * El azimuth va de 0° (Norte) a 360° en sentido horario:
 *   0°   = Norte
 *   90°  = Este
 *   180° = Sur
 *   270° = Oeste
 */
public class OrientacionSensor implements SensorEventListener {

    public interface OnAzimuthListener {
        void onAzimuth(float azimuthGrados);
    }

    private final SensorManager sensorManager;
    private final Sensor        rotationSensor;
    private final OnAzimuthListener listener;

    // Filtro de media móvil para suavizar la aguja
    private static final int   FILTRO_MUESTRAS = 5;
    private final float[]      bufferAzimuth   = new float[FILTRO_MUESTRAS];
    private int                idxBuffer       = 0;
    private int                muestras        = 0;

    private final float[] rotationMatrix = new float[9];
    private final float[] orientacion    = new float[3];

    public OrientacionSensor(Context context, OnAzimuthListener listener) {
        this.listener      = listener;
        this.sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        this.rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
    }

    public boolean disponible() { return rotationSensor != null; }

    public void iniciar() {
        if (rotationSensor != null) {
            sensorManager.registerListener(this, rotationSensor,
                    SensorManager.SENSOR_DELAY_UI); // ~60ms, suficiente para UI
        }
    }

    public void parar() {
        sensorManager.unregisterListener(this);
        idxBuffer = 0;
        muestras  = 0;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ROTATION_VECTOR) return;

        // Convertir rotation vector → matriz de rotación → orientación
        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values);
        SensorManager.getOrientation(rotationMatrix, orientacion);

        // Azimuth en radianes → grados, rango 0-360
        float azimuthRad   = orientacion[0];
        float azimuthGrados = (float) Math.toDegrees(azimuthRad);
        if (azimuthGrados < 0) azimuthGrados += 360f;

        // Filtro media móvil
        bufferAzimuth[idxBuffer % FILTRO_MUESTRAS] = azimuthGrados;
        idxBuffer++;
        if (muestras < FILTRO_MUESTRAS) muestras++;

        float suma = 0;
        // Media circular para evitar el salto 359°→0°
        float sinSum = 0, cosSum = 0;
        for (int i = 0; i < muestras; i++) {
            double rad = Math.toRadians(bufferAzimuth[i]);
            sinSum += (float) Math.sin(rad);
            cosSum += (float) Math.cos(rad);
        }
        float azimuthFiltrado = (float) Math.toDegrees(Math.atan2(sinSum / muestras,
                                                                    cosSum / muestras));
        if (azimuthFiltrado < 0) azimuthFiltrado += 360f;

        if (listener != null) listener.onAzimuth(azimuthFiltrado);
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    // Utilidades estáticas

    /**
     * Devuelve la dirección cardinal (N/S/E/O) para un azimuth dado.
     * Sectores de 90° centrados en cada punto cardinal.
     *   Norte:  315°–360° y 0°–45°
     *   Este:   45°–135°
     *   Sur:    135°–225°
     *   Oeste:  225°–315°
     */
    public static String azimuthADireccion(float azimuth) {
        if (azimuth >= 315f || azimuth < 45f)  return "N";
        if (azimuth >= 45f  && azimuth < 135f) return "E";
        if (azimuth >= 135f && azimuth < 225f) return "S";
        return "O";
    }

    /** Nombre completo de la dirección cardinal */
    public static String nombreDireccion(String dir) {
        switch (dir) {
            case "N": return "Norte";
            case "S": return "Sur";
            case "E": return "Este";
            case "O": return "Oeste";
            default:  return dir;
        }
    }
}
