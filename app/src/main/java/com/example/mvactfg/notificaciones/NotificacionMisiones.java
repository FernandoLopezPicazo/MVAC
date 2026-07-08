package com.example.mvactfg.notificaciones;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

import com.example.mvactfg.MisionesActivity;
import com.example.mvactfg.model.Mision;

import java.util.List;

/**
 * Gestiona las notificaciones de misiones completadas.
 * Agrupa todas las misiones completadas en una sola notificación.
 */
public class NotificacionMisiones {

    private static final String CANAL_ID   = "mvac_misiones_channel";
    private static final int    NOTIF_ID   = 4001;

    /**
     * Muestra una notificación con las misiones completadas en la sesión.
     * Si solo hay una, muestra su nombre y XP.
     * Si hay varias, agrupa todas en BigTextStyle.
     */
    public static void mostrarMisionesCompletadas(Context ctx, List<Mision> misiones) {
        if (misiones == null || misiones.isEmpty()) return;

        crearCanal(ctx);

        Intent intent = new Intent(ctx, MisionesActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String titulo, textoCorto, textoLargo;
        int xpTotal = 0;
        for (Mision m : misiones) xpTotal += m.getXpRecompensa();

        if (misiones.size() == 1) {
            Mision m   = misiones.get(0);
            titulo     = "✅ ¡Misión completada!";
            textoCorto = m.getTitulo() + " · +" + m.getXpRecompensa() + " XP";
            textoLargo = textoCorto;
        } else {
            titulo     = "✅ " + misiones.size() + " misiones completadas";
            textoCorto = "Has ganado +" + xpTotal + " XP en total";
            StringBuilder sb = new StringBuilder();
            for (Mision m : misiones) {
                sb.append("• ").append(m.getTitulo())
                  .append(" · +").append(m.getXpRecompensa()).append(" XP\n");
            }
            textoLargo = sb.toString().trim();
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setContentTitle(titulo)
            .setContentText(textoCorto)
            .setStyle(new NotificationCompat.BigTextStyle()
                .bigText(textoLargo)
                .setBigContentTitle(titulo))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        ((NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE))
            .notify(NOTIF_ID, builder.build());
    }

    /**
     * Notificación de progreso en misión cardinal (tramo completado).
     */
    public static void mostrarTramoCardinalCompletado(Context ctx,
                                                       int tramoActual, int totalTramos,
                                                       String siguienteDireccion) {
        crearCanal(ctx);

        String titulo = "🧭 Tramo " + tramoActual + "/" + totalTramos + " completado";
        String texto  = totalTramos - tramoActual > 0
            ? "Siguiente: camina hacia el " + siguienteDireccion
            : "¡Ruta completada! Vuelve a Misiones para ver tu recompensa";

        Intent intent = new Intent(ctx, MisionesActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        ((NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE))
            .notify(NOTIF_ID + 1, builder.build());
    }

    private static void crearCanal(Context ctx) {
        NotificationManager nm =
            (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm.getNotificationChannel(CANAL_ID) == null) {
            NotificationChannel ch = new NotificationChannel(
                CANAL_ID, "Misiones MVAC", NotificationManager.IMPORTANCE_DEFAULT);
            ch.setDescription("Notificaciones de misiones completadas");
            nm.createNotificationChannel(ch);
        }
    }
}
