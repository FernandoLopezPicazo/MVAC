package com.example.mvactfg.notificaciones;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

/**
 * ACTUALIZA TU PERFIL
 * Programa o cancela la alarma de recordatorio de perfil incompleto.
 * Se dispara cada 2 días (48 horas).
 */
public class NotificacionPerfilScheduler {

    private static final long INTERVALO_2_DIAS = 2 * 24 * 60 * 60 * 1000L; // 48h en ms
    private static final int  REQUEST_CODE     = 2001;

    public static void programar(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = getPendingIntent(context);

        // Primera alarma: en 48 horas, luego se repite cada 48 horas
        long inicio = System.currentTimeMillis() + INTERVALO_2_DIAS;
        am.setRepeating(AlarmManager.RTC_WAKEUP, inicio, INTERVALO_2_DIAS, pi);
    }

    public static void cancelar(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        am.cancel(getPendingIntent(context));
    }

    private static PendingIntent getPendingIntent(Context context) {
        Intent intent = new Intent(context, NotificacionPerfilReceiver.class);
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
