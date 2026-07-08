package com.example.mvactfg.util;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mvactfg.database.DatabaseHelper;

import java.util.Calendar;
import java.util.Locale;

/**
 * Calcula estadísticas del mes o año anterior para el Wrapped.
 */
public class WrappedCalculator {

    public static class StatsWrapped {
        public long   pasos;
        public double distanciaKm;
        public double desnivelM;
        public double calorias;
        public int    actividades;
        public int    misionesCompletadas;
        public int    tiempoSegundos;
        public long   pasosAnterior;      // para comparativa
        public double kmAnterior;
        public String periodo;            // "Enero 2025" o "2024"
        public boolean esAnual;
    }

    // Mes anterior

    public static StatsWrapped getMesAnterior(DatabaseHelper db, int userId) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        int anio = cal.get(Calendar.YEAR);
        int mes  = cal.get(Calendar.MONTH) + 1;

        String desde = String.format(Locale.getDefault(), "%04d-%02d-01", anio, mes);
        String hasta = String.format(Locale.getDefault(), "%04d-%02d-31", anio, mes);

        // Mes anterior al anterior (para comparativa)
        cal.add(Calendar.MONTH, -1);
        int anioAnt = cal.get(Calendar.YEAR);
        int mesAnt  = cal.get(Calendar.MONTH) + 1;
        String desdeAnt = String.format(Locale.getDefault(), "%04d-%02d-01", anioAnt, mesAnt);
        String hastaAnt = String.format(Locale.getDefault(), "%04d-%02d-31", anioAnt, mesAnt);

        StatsWrapped s   = calcular(db, userId, desde, hasta);
        StatsWrapped ant = calcular(db, userId, desdeAnt, hastaAnt);
        s.pasosAnterior = ant.pasos;
        s.kmAnterior    = ant.distanciaKm;

        String[] meses = {"Enero","Febrero","Marzo","Abril","Mayo","Junio",
                          "Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre"};
        cal.add(Calendar.MONTH, 1); // volver al mes anterior
        s.periodo = meses[cal.get(Calendar.MONTH)] + " " + cal.get(Calendar.YEAR);
        s.esAnual = false;
        return s;
    }

    // Año anterior

    public static StatsWrapped getAnioAnterior(DatabaseHelper db, int userId) {
        int anio = Calendar.getInstance().get(Calendar.YEAR) - 1;
        String desde = anio + "-01-01";
        String hasta = anio + "-12-31";

        int anioAnt = anio - 1;
        String desdeAnt = anioAnt + "-01-01";
        String hastaAnt = anioAnt + "-12-31";

        StatsWrapped s   = calcular(db, userId, desde, hasta);
        StatsWrapped ant = calcular(db, userId, desdeAnt, hastaAnt);
        s.pasosAnterior = ant.pasos;
        s.kmAnterior    = ant.distanciaKm;
        s.periodo       = String.valueOf(anio);
        s.esAnual       = true;
        return s;
    }

    //  Cálculo genérico por período

    private static StatsWrapped calcular(DatabaseHelper db, int userId,
                                          String desde, String hasta) {
        StatsWrapped s = new StatsWrapped();
        SQLiteDatabase sdb = db.getReadableDatabase();

        // COALESCE evita NULL cuando no hay actividades en el período
        Cursor c = sdb.rawQuery(
            "SELECT COALESCE(SUM(pasos),0), COALESCE(SUM(distancia_km),0), " +
            "COALESCE(SUM(desnivel_m),0), COALESCE(SUM(calorias),0), " +
            "COALESCE(SUM(tiempo_segundos),0), COUNT(*) " +
            "FROM actividades_bcnf WHERE user_id=? AND fecha>=? AND fecha<=?",
            new String[]{String.valueOf(userId), desde, hasta});

        if (c != null) {
            if (c.moveToFirst()) {
                s.pasos          = c.isNull(0) ? 0 : c.getLong(0);
                s.distanciaKm    = c.isNull(1) ? 0 : c.getDouble(1);
                s.desnivelM      = c.isNull(2) ? 0 : c.getDouble(2);
                s.calorias       = c.isNull(3) ? 0 : c.getDouble(3);
                s.tiempoSegundos = c.isNull(4) ? 0 : c.getInt(4);
                s.actividades    = c.isNull(5) ? 0 : c.getInt(5);
            }
            c.close();
        }

        // Misiones completadas del período
        try {
            Cursor cm = sdb.rawQuery(
                "SELECT COUNT(*) FROM misiones WHERE user_id=? AND estado='COMPLETADA' " +
                "AND fecha>=? AND fecha<=?",
                new String[]{String.valueOf(userId), desde, hasta});
            if (cm != null) {
                if (cm.moveToFirst()) s.misionesCompletadas = cm.getInt(0);
                cm.close();
            }
        } catch (Exception e) {
            android.util.Log.w("WrappedCalculator", "Error contando misiones: " + e.getMessage());
        }

        try { sdb.close(); } catch (Exception ignored) {}
        return s;
    }

    // Comparativas motivacionales

    public static String comparativaEverest(double desnivelM) {
        double everest = 8849.0;
        double veces   = desnivelM / everest;
        if (veces >= 1)
            return String.format(Locale.getDefault(), "⛰️ Has escalado %.1f veces el Everest", veces);
        else
            return String.format(Locale.getDefault(),
                "⛰️ Has subido el %.0f%% del Everest", veces * 100);
    }

    public static String comparativaKm(double km) {
        if (km >= 3978)
            return String.format(Locale.getDefault(),
                "🌍 Has dado %.1f vueltas a la Tierra", km / 40075.0);
        else if (km >= 1200)
            return String.format(Locale.getDefault(),
                "🇪🇸 Has recorrido España de punta a punta %.1f veces", km / 1200.0);
        else if (km >= 628)
            return String.format(Locale.getDefault(),
                "🏙️ Has cruzado Madrid %.0f veces", km / 628.0 * 100);
        else
            return String.format(Locale.getDefault(),
                "📍 ¡%.1f km recorridos — sigue así!", km);
    }

    public static String fraseMensual(StatsWrapped s) {
        if (s.actividades == 0)
            return "😴 Este mes no saliste a caminar. ¡El próximo mes lo petarás!";
        if (s.pasos > 300000)
            return "🔥 ¡Mes espectacular! Eres una máquina de caminar.";
        if (s.pasos > 150000)
            return "💪 ¡Muy buen mes! Tu constancia está dando frutos.";
        if (s.pasos > s.pasosAnterior)
            return "📈 ¡Has mejorado respecto al mes anterior! Sigue así.";
        if (s.misionesCompletadas > 10)
            return "🎯 ¡Gran mes de misiones! Eres un auténtico aventurero.";
        return "👟 Cada paso cuenta. ¡El próximo mes ve a por más!";
    }

    public static String fraseAnual(StatsWrapped s) {
        if (s.actividades == 0)
            return "😴 Este año no registraste actividad. ¡El próximo año empieza fuerte!";
        if (s.pasos > 3000000)
            return "🏆 ¡Año legendario! Eres un referente del caminar.";
        if (s.pasos > 1500000)
            return "⭐ ¡Año increíble! Tu dedicación es admirable.";
        if (s.distanciaKm > 500)
            return "🌟 ¡Has recorrido más de 500 km este año! Impresionante.";
        if (s.misionesCompletadas > 50)
            return "🎯 ¡Más de 50 misiones completadas! Eres imparable.";
        return "💚 Un año más activo es un año más saludable. ¡Gracias por caminar!";
    }
}
