package com.example.mvactfg.util;

import android.content.Context;

import com.example.mvactfg.database.DatabaseHelper;
import com.example.mvactfg.model.User;

/**
 * Punto central de la lógica de negocio de MVAC.
 * Coordina el cálculo de XP, la subida de nivel y la actualización en BD.
 */
public class LogicaNegocio {

    /**
     * Procesa el XP ganado al finalizar una actividad.
     * Calcula XP = calorías × 10, actualiza nivel si procede y guarda en BD.
     *
     * context   contexto Android
     * userId    ID del usuario
     * calorias  calorías quemadas en la actividad
     * devuelve el ResultadoXP con el nuevo estado (para mostrar en UI)
     */
    public static NivelCalculator.ResultadoXP procesarFinActividad(
            Context context, int userId, double calorias) {

        DatabaseHelper db = DatabaseHelper.getInstance(context);
        User user = db.getUserById(userId);
        if (user == null) return null;

        int xpGanado = NivelCalculator.caloriasAXp(calorias);
        NivelCalculator.ResultadoXP resultado = NivelCalculator.procesarXP(
                user.getExperiencePoints(), user.getLevel(), xpGanado);

        // Guardar en BD
        db.updateUserProgress(userId, resultado.nivelNuevo, resultado.xpTotal);

        return resultado;
    }

    /**
     * Procesa el XP ganado al completar una misión.
     *
     * context   contexto Android
     * userId    ID del usuario
     * xpMision  XP de la misión (usar NivelCalculator.XP_MISION_*)
     * devuelve el ResultadoXP con el nuevo estado
     */
    public static NivelCalculator.ResultadoXP procesarMisionCompletada(
            Context context, int userId, int xpMision) {

        DatabaseHelper db = DatabaseHelper.getInstance(context);
        User user = db.getUserById(userId);
        if (user == null) return null;

        NivelCalculator.ResultadoXP resultado = NivelCalculator.procesarXP(
                user.getExperiencePoints(), user.getLevel(), xpMision);

        db.updateUserProgress(userId, resultado.nivelNuevo, resultado.xpTotal);

        return resultado;
    }
}
