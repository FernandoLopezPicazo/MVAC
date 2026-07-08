package com.example.mvactfg.util;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.mvactfg.MisionesActivity;
import com.example.mvactfg.PantallaPrincipal;
import com.example.mvactfg.R;
import com.example.mvactfg.TrackingActivity;
import com.example.mvactfg.PerfilActivity;
import com.example.mvactfg.TiendaActivity;

public class NavBarHelper {

    public static final int NAV_INICIO    = 0;
    public static final int NAV_MISIONES  = 1;
    public static final int NAV_RECORRIDO = 2;
    public static final int NAV_TIENDA    = 3;
    public static final int NAV_PERFIL    = 4;

    private static final int COLOR_ACTIVO   = 0xFF1E88E5;
    private static final int COLOR_INACTIVO = 0xFFAAAAAA;

    public static void setup(Activity activity, int tabActiva) {
        LinearLayout navInicio    = activity.findViewById(R.id.navInicio);
        LinearLayout navMisiones  = activity.findViewById(R.id.navMisiones);
        LinearLayout navRecorrido = activity.findViewById(R.id.navRecorrido);
        LinearLayout navTienda    = activity.findViewById(R.id.navTienda);
        LinearLayout navPerfil    = activity.findViewById(R.id.navPerfil);

        if (navInicio == null) return;

        colorearTab(activity, R.id.iconNavInicio,    R.id.txtNavInicio,    tabActiva == NAV_INICIO);
        colorearTab(activity, R.id.iconNavMisiones,  R.id.txtNavMisiones,  tabActiva == NAV_MISIONES);
        colorearTab(activity, R.id.iconNavRecorrido, R.id.txtNavRecorrido, tabActiva == NAV_RECORRIDO);
        colorearTab(activity, R.id.iconNavTienda,    R.id.txtNavTienda,    tabActiva == NAV_TIENDA);
        colorearTab(activity, R.id.iconNavPerfil,    R.id.txtNavPerfil,    tabActiva == NAV_PERFIL);

        navInicio.setOnClickListener(v -> {
            if (tabActiva != NAV_INICIO) {
                Intent i = new Intent(activity, PantallaPrincipal.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(i);
            }
        });

        navMisiones.setOnClickListener(v -> {
            if (tabActiva != NAV_MISIONES) {
                Intent i = new Intent(activity, MisionesActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(i);
            }
        });

        navRecorrido.setOnClickListener(v -> {
            if (tabActiva != NAV_RECORRIDO) {
                Intent i = new Intent(activity, TrackingActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(i);
            }
        });

        navTienda.setOnClickListener(v -> {
            if (tabActiva != NAV_TIENDA) {
                Intent i = new Intent(activity, TiendaActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(i);
            }
        });

        navPerfil.setOnClickListener(v -> {
            if (tabActiva != NAV_PERFIL) {
                Intent i = new Intent(activity, PerfilActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(i);
            }
        });
    }

    private static void colorearTab(Activity activity, int iconId, int textId, boolean activo) {
        ImageView icon = activity.findViewById(iconId);
        TextView  text = activity.findViewById(textId);
        int color = activo ? COLOR_ACTIVO : COLOR_INACTIVO;
        if (icon != null) icon.setImageTintList(ColorStateList.valueOf(color));
        if (text != null) text.setTextColor(color);
    }
}
