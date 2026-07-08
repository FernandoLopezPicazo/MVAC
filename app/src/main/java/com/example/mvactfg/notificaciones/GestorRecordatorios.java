package com.example.mvactfg.notificaciones;

import android.content.Context;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

/**
 * Gestiona la programación del recordatorio diario de caminar.
 *
 * El recordatorio se programa con WorkManager como tarea periódica
 * de 24 horas, con un delay inicial para que se dispare a la hora
 * elegida por el usuario.
 *
 * Si el usuario no ha caminado ese día, el Worker envía la notificación.
 * Si ya caminó, no hace nada.
 */
public class GestorRecordatorios {

    private static final String TRABAJO_ID = "mvac_recordatorio_diario";

    /**
     * Programa el recordatorio para que se dispare cada día a la hora indicada.
     */
    public static void programar(Context ctx, int horaH, int minutos) {
        long delayMs = calcularDelayMs(horaH, minutos);

        PeriodicWorkRequest trabajo = new PeriodicWorkRequest.Builder(
                RecordatorioWorker.class, 24, TimeUnit.HOURS)
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .build();

        // REPLACE: si ya había uno programado, lo cancela y programa el nuevo
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
                TRABAJO_ID,
                ExistingPeriodicWorkPolicy.REPLACE,
                trabajo);
    }

    /**
     * Cancela el recordatorio diario.
     */
    public static void cancelar(Context ctx) {
        WorkManager.getInstance(ctx).cancelUniqueWork(TRABAJO_ID);
    }

    /**
     * Calcula los milisegundos hasta la próxima ocurrencia de la hora indicada.
     * Si la hora ya pasó hoy, devuelve el delay para mañana.
     */
    private static long calcularDelayMs(int hora, int minutos) {
        Calendar ahora   = Calendar.getInstance();
        Calendar objetivo = Calendar.getInstance();
        objetivo.set(Calendar.HOUR_OF_DAY, hora);
        objetivo.set(Calendar.MINUTE, minutos);
        objetivo.set(Calendar.SECOND, 0);
        objetivo.set(Calendar.MILLISECOND, 0);

        // Si la hora ya pasó hoy, programar para mañana
        if (objetivo.before(ahora)) {
            objetivo.add(Calendar.DAY_OF_YEAR, 1);
        }

        return objetivo.getTimeInMillis() - ahora.getTimeInMillis();
    }
}
