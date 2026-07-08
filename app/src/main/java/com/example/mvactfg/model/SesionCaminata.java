package com.example.mvactfg.model;

import com.example.mvactfg.util.CaloriasCalculator;
import java.util.ArrayList;
import java.util.List;

/**
 * Datos en tiempo real de una sesión de caminata.
 *
 * Métricas por sensores:
 *  - Pasos         → TYPE_STEP_COUNTER
 *  - Distancia     → pasos × zancada
 *  - Velocidad     → pasos nuevos/segundo × zancada
 *  - Velocidad media → ventana 20s
 *  - Desnivel      → altitud GPS acumulada (más fiable que barómetro)
 *  - Calorías      → MET × peso × tiempo
 *
 * GPS: puntos del recorrido + altitud para desnivel.
 */
public class SesionCaminata {

    // Métricas
    private int    pasos;
    private int    pasosAnteriores;
    private double distanciaKm;
    private double desnivel;              // metros ascendidos acumulados (por GPS)
    private double velocidadActual;       // km/h instantánea
    private double velocidadMedia;        // km/h ventana 20s
    private int    tiempoSegundos;
    private double calorias;
    private double longitudZancadaM;

    // Desnivel por GPS
    private double  altitudGpsAnterior;
    private boolean altitudGpsInicializada;
    private double  acumuladorDesnivel;   // acumula pequeños ascensos antes de contarlos

    //Velocidad media calculada cada 20s
    private double distanciaVentanaKm;
    private int    tiempoVentana;

    // Recorrido GPS
    private final List<PuntoGPS> recorrido = new ArrayList<>();

    public SesionCaminata() { reset(); }

    public void reset() {
        pasos = 0;           pasosAnteriores = 0;
        distanciaKm = 0;     desnivel = 0;
        velocidadActual = 0; velocidadMedia = 0;
        tiempoSegundos = 0;  calorias = 0;
        longitudZancadaM = 0.75;
        altitudGpsAnterior = 0; altitudGpsInicializada = false;
        acumuladorDesnivel = 0;
        distanciaVentanaKm = 0; tiempoVentana = 0;
        recorrido.clear();
    }

    public void configurarZancada(int alturaCm) {
        longitudZancadaM = alturaCm > 0
            ? Math.max(0.55, Math.min(0.90, alturaCm * 0.00413))
            : 0.75;
    }

    //Getters
    public int    getPasos()             { return pasos; }
    public double getDistanciaKm()       { return distanciaKm; }
    public double getDesnivel()          { return desnivel; }
    public double getVelocidadActual()   { return velocidadActual; }
    public double getVelocidadMedia()    { return velocidadMedia; }
    public int    getTiempoSegundos()    { return tiempoSegundos; }
    public double getCalorias()          { return calorias; }
    public double getLongitudZancadaM()  { return longitudZancadaM; }
    public List<PuntoGPS> getRecorrido() { return recorrido; }

    //Pasos y distancia (sensor TYPE_STEP_COUNTER)
    public void actualizarPasos(int pasosSesion) {
        this.pasos       = pasosSesion;
        this.distanciaKm = pasosSesion * longitudZancadaM / 1000.0;
    }

    //Desnivel por altitud GPS
    /**
     * Actualiza el desnivel usando la altitud GPS.
     * Más fiable que el barómetro en la mayoría de móviles.
     *
     * Lógica:
     * - Solo cuenta ascensos (delta positivo)
     * - Acumula pequeños ascensos hasta superar 1.5m antes de sumarlos
     *   (filtra los pequeños ascensos verticales del GPS, que es ±3-8m)
     * - En descensos significativos (> 5m) resetea el acumulador
     *
     */
    /**
     * Actualiza el desnivel acumulado con la altitud recibida.
     *
     * Si precisionVerticalM == 1f → datos de la Elevation API de Google (precisión real ~1-2m).
     *   Umbral de ascenso mínimo: 0.5m | Umbral de acumulación: 1.0m
     *
     * Si precisionVerticalM > 1f o == 0f → GPS del dispositivo (ruido ±3-8m).
     *   Umbral de ascenso mínimo: 1.0m | Umbral de acumulación: 2.0m
     *
     * Solo se cuentan ascensos. Los descensos solo se usan para actualizar la referencia.
     */
    public void actualizarAltitudGPS(double altitudM, float precisionVerticalM) {
        // Ignorar puntos con precisión muy mala (> 20m) — solo aplica a GPS del dispositivo
        if (precisionVerticalM > 1f && precisionVerticalM > 20f) return;

        // Umbrales según la fuente de datos
        boolean esElevationApi = (precisionVerticalM == 1f);
        double umbralAscenso    = esElevationApi ? 0.5 : 1.0;
        double umbralAcumulacion = esElevationApi ? 1.0 : 2.0;
        double umbralDescenso   = esElevationApi ? -2.0 : -5.0;

        if (!altitudGpsInicializada) {
            altitudGpsAnterior    = altitudM;
            altitudGpsInicializada = true;
            return;
        }

        double delta = altitudM - altitudGpsAnterior;

        if (delta > umbralAscenso) {
            acumuladorDesnivel += delta;
            altitudGpsAnterior  = altitudM;
            if (acumuladorDesnivel >= umbralAcumulacion) {
                desnivel           += acumuladorDesnivel;
                acumuladorDesnivel  = 0;
            }
        } else if (delta < umbralDescenso) {
            // Descenso real — actualizar referencia y resetear acumulador
            altitudGpsAnterior = altitudM;
            acumuladorDesnivel = 0;
        }
        // Ruido dentro del rango → ignorar
    }

    //Tick cronómetro (cada segundo)
    public void tickSegundo(int pasosActuales, double pesoKg) {
        tiempoSegundos++;
        tiempoVentana++;

        int    deltaP            = pasosActuales - pasosAnteriores;
        pasosAnteriores          = pasosActuales;
        double metrosEsteSegundo = deltaP * longitudZancadaM;
        velocidadActual          = metrosEsteSegundo * 3.6;

        distanciaVentanaKm += metrosEsteSegundo / 1000.0;

        if (velocidadActual > 0.3) {
            double met = CaloriasCalculator.getMET(velocidadActual);
            calorias += met * pesoKg * (1.0 / 3600.0);
        }

        if (tiempoVentana >= 20) {
            velocidadMedia     = distanciaVentanaKm > 0
                ? distanciaVentanaKm / (20.0 / 3600.0) : 0;
            distanciaVentanaKm = 0;
            tiempoVentana      = 0;
        }
    }

    public void addPuntoGPS(PuntoGPS p) { recorrido.add(p); }

    public static class PuntoGPS {
        public final double lat, lng, alt;
        public final long   timestamp;
        public PuntoGPS(double lat, double lng, double alt, long ts) {
            this.lat = lat; this.lng = lng; this.alt = alt; this.timestamp = ts;
        }
    }
}
