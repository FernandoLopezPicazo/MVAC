package com.example.mvactfg.notificaciones;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.core.app.NotificationCompat;

import com.example.mvactfg.EditarPerfilActivity;
import com.example.mvactfg.MainActivity;
import com.example.mvactfg.R;
import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.model.User;

public class NotificacionPerfilReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID   = "mvac_perfil_channel";
    public static final int    NOTIF_ID     = 1001;
    public static final String PREFS_NAME   = "mvac_session";
    public static final String PREF_USER_ID = "user_id";

    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int userId = prefs.getInt(PREF_USER_ID, -1);
        if (userId == -1) return;

        User user = DatabaseHelper.getInstance(context).getUserById(userId);
        if (user == null || !user.perfilIncompleto()) return;

        // Construir el intent que abre EditarPerfilActivity al pulsar la notificación
        Intent abrirEditar = new Intent(context, EditarPerfilActivity.class);
        abrirEditar.putExtra("user_id", userId);
        abrirEditar.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pi = PendingIntent.getActivity(context, 0, abrirEditar,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Crear canal para la notificacion
        NotificationManager nm = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            NotificationChannel canal = new NotificationChannel(
                    CHANNEL_ID, "Perfil MVAC", NotificationManager.IMPORTANCE_DEFAULT);
            canal.setDescription("Recordatorio para completar el perfil");
            nm.createNotificationChannel(canal);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_edit)
                .setContentTitle("Completa tu perfil en MVAC")
                .setContentText("Añade tu peso y edad para calcular mejor tus calorías.")
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("Añade tu peso y edad para que MVAC calcule tus calorías con precisión. ¡Solo te llevará un momento!"))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pi)
                .setAutoCancel(true);

        nm.notify(NOTIF_ID, builder.build());
    }
}
