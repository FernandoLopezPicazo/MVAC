package com.example.mvactfg.misiones;

import com.example.mvactfg.model.Mision;
import com.example.mvactfg.util.NivelCalculator;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Genera 6 misiones: 3 diarias + 3 semanales.
 *
 * DIARIAS (se reinician cada día):
 *   1. Pasos       — 3.000–10.000 pasos
 *   2. Desnivel    — 20–100 metros ascendidos
 *   3. Velocidad   — mantener X km/h durante Y km
 *
 * SEMANALES (se mantienen toda la semana):
 *   1. Cardinal    — ruta por etapas N/S/E/O sin direcciones opuestas consecutivas
 *   2. POI         — visitar un punto de interés de Las Ventas de Retamosa
 *   3. Distancia   — recorrer 50.000–100.000 pasos acumulados en la semana
 */
public class GeneradorMisiones {

    private static final Random rng = new Random();

    // Misiones diarias

    public static List<Mision> generarMisionesDiarias(int userId, String fecha, String semana) {
        List<Mision> lista = new ArrayList<>();
        lista.add(crearMisionPasos(userId, fecha, semana));
        lista.add(crearMisionDesnivel(userId, fecha, semana));
        lista.add(crearMisionVelocidad(userId, fecha, semana));
        return lista;
    }

    //  Misiones semanales

    public static List<Mision> generarMisionesSemanales(int userId, String fecha,
                                                          String semana, int poiId,
                                                          String poiNombre) {
        List<Mision> lista = new ArrayList<>();
        lista.add(crearMisionCardinal(userId, fecha, semana));
        lista.add(poiId > 0
            ? crearMisionPOI(userId, fecha, semana, poiId, poiNombre)
            : crearMisionCardinal(userId, fecha, semana)); // fallback sin POIs
        lista.add(crearMisionDistanciaLarga(userId, fecha, semana));
        return lista;
    }

    // PASOS
    private static Mision crearMisionPasos(int userId, String fecha, String semana) {
        int objetivo = (3000 + rng.nextInt(15) * 500); // 3000–10000
        int xp = objetivo <= 5000
            ? NivelCalculator.XP_MISION_FACIL
            : objetivo <= 7500
                ? NivelCalculator.XP_MISION_NORMAL
                : NivelCalculator.XP_MISION_DIFICIL;

        return new Mision(userId,
            Mision.TIPO_PASOS,
            "Camina " + formatNum(objetivo) + " pasos",
            "Completa " + formatNum(objetivo) + " pasos en una o varias caminatas hoy.",
            Mision.FRECUENCIA_DIARIA, fecha, semana, xp, objetivo, "{}");
    }

    //  DESNIVEL
    private static Mision crearMisionDesnivel(int userId, String fecha, String semana) {
        int objetivo = 20 + rng.nextInt(9) * 10; // 20–100m
        int xp = objetivo <= 40
            ? NivelCalculator.XP_MISION_FACIL
            : objetivo <= 70
                ? NivelCalculator.XP_MISION_NORMAL
                : NivelCalculator.XP_MISION_DIFICIL;

        return new Mision(userId,
            Mision.TIPO_DESNIVEL,
            "Sube " + objetivo + " metros",
            "Acumula " + objetivo + " metros de desnivel positivo caminando hoy.",
            Mision.FRECUENCIA_DIARIA, fecha, semana, xp, objetivo, "{}");
    }

    //  VELOCIDAD
    private static Mision crearMisionVelocidad(int userId, String fecha, String semana) {
        double[] velocidades = {3.5, 4.0, 4.5, 5.0, 5.5, 6.0, 6.5};
        double[] distancias  = {0.5, 0.75, 1.0, 1.5, 2.0};
        double vel  = velocidades[rng.nextInt(velocidades.length)];
        double dist = distancias[rng.nextInt(distancias.length)];

        int xp = vel <= 4.5
            ? NivelCalculator.XP_MISION_FACIL
            : vel <= 5.5
                ? NivelCalculator.XP_MISION_NORMAL
                : NivelCalculator.XP_MISION_DIFICIL;

        String extra = String.format(Locale.US, "{\"vel\":%.1f,\"dist\":%.2f}", vel, dist);

        return new Mision(userId,
            Mision.TIPO_VELOCIDAD,
            String.format(Locale.getDefault(), "Mantén %.1f km/h durante %.1f km", vel, dist),
            String.format(Locale.getDefault(),
                "Camina %.1f km manteniendo una velocidad media de %.1f km/h.", dist, vel),
            Mision.FRECUENCIA_DIARIA, fecha, semana, xp, dist, extra);
    }

    // CARDINAL
    public static Mision crearMisionCardinal(int userId, String fecha, String semana) {
        String[][] secuencias = {
            {"N", "E", "S"},    {"N", "O", "S"},
            {"S", "E", "N"},    {"S", "O", "N"},
            {"E", "N", "O"},    {"E", "S", "O"},
            {"O", "N", "E"},    {"O", "S", "E"},
            {"N", "E", "S", "O"}, {"N", "O", "S", "E"},
            {"S", "E", "N", "O"}, {"E", "N", "O", "S"}
        };
        String[] seq = secuencias[rng.nextInt(secuencias.length)];

        JSONArray tramos = new JSONArray();
        try {
            for (String dir : seq) {
                int pasos = (3 + rng.nextInt(10)) * 100; // 300–1200
                JSONObject t = new JSONObject();
                t.put("direccion", dir); t.put("pasos", pasos);
                tramos.put(t);
            }
        } catch (Exception ignored) {}

        return new Mision(userId,
            Mision.TIPO_CARDINAL,
            "Ruta de " + seq.length + " etapas",
            construirDescripcionCardinal(tramos),
            Mision.FRECUENCIA_SEMANAL, fecha, semana,
            NivelCalculator.XP_MISION_DIFICIL,
            seq.length, tramos.toString());
    }

    private static String construirDescripcionCardinal(JSONArray tramos) {
        StringBuilder sb = new StringBuilder("Sigue la ruta: ");
        try {
            for (int i = 0; i < tramos.length(); i++) {
                JSONObject t = tramos.getJSONObject(i);
                sb.append(t.getInt("pasos")).append(" pasos al ")
                  .append(nombreDireccion(t.getString("direccion")));
                if (i < tramos.length() - 1) sb.append(" → ");
            }
        } catch (Exception ignored) {}
        return sb.toString();
    }

    public static String nombreDireccion(String dir) {
        switch (dir) {
            case "N": return "Norte";
            case "S": return "Sur";
            case "E": return "Este";
            case "O": return "Oeste";
            default:  return dir;
        }
    }

    // POI
    private static Mision crearMisionPOI(int userId, String fecha, String semana,
                                          int poiId, String poiNombre) {
        return new Mision(userId,
            Mision.TIPO_POI,
            "Visita: " + poiNombre,
            "Acércate a " + poiNombre + " en Las Ventas de Retamosa. " +
            "Debes estar a menos de 50 metros del lugar.",
            Mision.FRECUENCIA_SEMANAL, fecha, semana,
            NivelCalculator.XP_MISION_DIFICIL,
            1, "{\"poiId\":" + poiId + "}");
    }

    // DISTANCIA LARGA (semanal)
    private static Mision crearMisionDistanciaLarga(int userId, String fecha, String semana) {
        // 50.000–100.000 pasos en múltiplos de 5.000
        int objetivo = (50000 + rng.nextInt(11) * 5000); // 50k–100k
        int xp = objetivo <= 60000
            ? NivelCalculator.XP_MISION_NORMAL
            : NivelCalculator.XP_MISION_DIFICIL;

        return new Mision(userId,
            Mision.TIPO_PASOS,
            "Gran caminata: " + formatNum(objetivo) + " pasos",
            "Acumula " + formatNum(objetivo) + " pasos a lo largo de esta semana. " +
            "Cada caminata cuenta.",
            Mision.FRECUENCIA_SEMANAL, fecha, semana, xp, objetivo, "{\"semanal\":true}");
    }

    private static String formatNum(int n) {
        return String.format(Locale.getDefault(), "%,d", n).replace(',', '.');
    }
}
