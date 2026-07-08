package com.example.mvactfg.util;

/**
 * Utilidad para calcular calorías quemadas usando la fórmula MET.
 *
 * Fórmula: Calorías = MET × peso(kg) × tiempo(horas)
 *
 * Tabla MET según velocidad:
 * Caminar:
 *   3.0 km/h → MET 2.0
 *   4.0 km/h → MET 2.8
 *   5.0 km/h → MET 3.5
 *   5.5 km/h → MET 4.3
 *   6.5 km/h → MET 5.0
 *   7.0 km/h → MET 6.3
 * Correr:
 *   8.0 km/h → MET 8.3
 *   9.0 km/h → MET 9.0
 *  10.0 km/h → MET 10.0
 *  11.0 km/h → MET 11.0
 *  12.0 km/h → MET 12.5
 *  13.0 km/h → MET 13.5
 *  14.5 km/h → MET 15.0
 *  16.0 km/h → MET 16.0
 *  18.0 km/h → MET 18.0
 */
public class CaloriasCalculator {

    // Tabla MET: [velocidad km/h, MET]
    private static final double[][] TABLA_MET = {
        {3.0,  2.0},
        {4.0,  2.8},
        {5.0,  3.5},
        {5.5,  4.3},
        {6.5,  5.0},
        {7.0,  6.3},
        {8.0,  8.3},
        {9.0,  9.0},
        {10.0, 10.0},
        {11.0, 11.0},
        {12.0, 12.5},
        {13.0, 13.5},
        {14.5, 15.0},
        {16.0, 16.0},
        {18.0, 18.0}
    };

    public static double getMET(double velocidadKmh) {
        // Por debajo del mínimo
        if (velocidadKmh <= TABLA_MET[0][0]) return TABLA_MET[0][1];
        // Por encima del máximo
        if (velocidadKmh >= TABLA_MET[TABLA_MET.length - 1][0])
            return TABLA_MET[TABLA_MET.length - 1][1];

        // Interpolación lineal entre los dos valores más cercanos
        for (int i = 0; i < TABLA_MET.length - 1; i++) {
            double v1 = TABLA_MET[i][0];
            double v2 = TABLA_MET[i + 1][0];
            if (velocidadKmh >= v1 && velocidadKmh <= v2) {
                double met1 = TABLA_MET[i][1];
                double met2 = TABLA_MET[i + 1][1];
                // Interpolación lineal
                return met1 + (met2 - met1) * ((velocidadKmh - v1) / (v2 - v1));
            }
        }
        return 3.5; // valor por defecto (caminar moderado)
    }

    /**
     * Calcula las calorías quemadas.
     * velocidadKmh  velocidad media en km/h
     * pesoKg        peso del usuario en kg
     * tiempoSegundos tiempo de actividad en segundos
     * calorías quemadas (kcal)
     */
    public static double calcularCalorias(double velocidadKmh, double pesoKg, int tiempoSegundos) {
        if (velocidadKmh <= 0 || pesoKg <= 0 || tiempoSegundos <= 0) return 0;
        double met         = getMET(velocidadKmh);
        double tiempoHoras = tiempoSegundos / 3600.0;
        return met * pesoKg * tiempoHoras;
    }

    /**
     * Calcula calorías con peso por defecto (70 kg) si el usuario no lo tiene configurado.
     */
    public static double calcularCalorias(double velocidadKmh, int tiempoSegundos) {
        return calcularCalorias(velocidadKmh, 70.0, tiempoSegundos);
    }
}
