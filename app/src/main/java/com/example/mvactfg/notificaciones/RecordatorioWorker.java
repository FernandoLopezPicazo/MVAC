package com.example.mvactfg.notificaciones;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.mvactfg.PantallaPrincipal;
import com.example.mvactfg.database.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

/**
 * Comprueba si el usuario ya caminó hoy y,
 * si no lo hizo, envía una notificación recordatorio.
 */
public class RecordatorioWorker extends Worker {

    private static final String CANAL_ID  = "mvac_recordatorios_channel";
    private static final int    NOTIF_ID  = 5001;

    //Lista de mensajes
    private static final String[] MENSAJES = {
        "🏃 ¡Es hora de salir a caminar! Tus misiones te esperan.",
        "👟 Un pequeño paseo puede marcar una gran diferencia. ¡Vamos!",
        "🌿 El aire fresco te llama. ¡Sal a sumar pasos hoy!",
        "⭐ Completa tus misiones diarias y sigue subiendo de nivel.",
        "💪 ¡No dejes que tus misiones caduquen! Sal a caminar.",
        "🗺️ Nuevas rutas te esperan. ¡Abre MVAC y empieza tu aventura!",
        "🌟 Cada paso cuenta. ¡Hoy es un buen día para caminar!",
        "🎯 Tienes misiones pendientes. ¡Completa tu reto de hoy!",
    };

    public RecordatorioWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context ctx = getApplicationContext();

        // Comprobar si el usuario ya caminó hoy
        int userId = ctx.getSharedPreferences("mvac_session", Context.MODE_PRIVATE)
            .getInt("user_id", -1);

        if (userId == -1) return Result.success(); // no hay sesión, no notificar

        String hoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        int actividadesHoy = DatabaseHelper.getInstance(ctx).contarActividadesFecha(userId, hoy);

        if (actividadesHoy > 0) return Result.success(); // ya caminó hoy, no molestar

        // Enviar notificación
        crearCanal(ctx);

        String mensaje = MENSAJES[new Random().nextInt(MENSAJES.length)];

        Intent intent = new Intent(ctx, PantallaPrincipal.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_directions)
            .setContentTitle("⏰ Recordatorio MVAC")
            .setContentText(mensaje)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(mensaje))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        ((NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE))
            .notify(NOTIF_ID, builder.build());

        return Result.success();
    }

    private void crearCanal(Context ctx) {
        NotificationManager nm =
            (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm.getNotificationChannel(CANAL_ID) == null) {
            NotificationChannel ch = new NotificationChannel(
                CANAL_ID, "Recordatorios MVAC", NotificationManager.IMPORTANCE_DEFAULT);
            ch.setDescription("Recordatorios diarios para salir a caminar");
            nm.createNotificationChannel(ch);
        }
    }
}
