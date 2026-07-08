package com.example.mvactfg.util;

/**
 * Sistema de niveles y XP de MVAC.
 *
 * Fórmula:
 *   XP necesario para el nivel N = N × 2000
 *   XP acumulado para alcanzar nivel N = N × (N+1) / 2 × 2000
 *
 * Ejemplos:
 *   Nivel 1 → necesitas 2000 XP totales
 *   Nivel 2 → necesitas 4000 XP totales (2000 + 4000 acum.)  -> corr: 2000+4000=6000
 *   Nivel N → necesitas N×2000 XP para subir desde N-1 a N
 *   XP acumulado en nivel N = (1+2+...+N) × 2000 = N*(N+1)/2 * 2000
 *
 * Fuente de XP:
 *   - Actividad física: 10 XP por caloría quemada
 *   - Misiones: 500–2000 XP según dificultad
 *
 * Nivel máximo: 100
 */
public class NivelCalculator {

    public static final int NIVEL_MAX        = 100;
    public static final int XP_BASE          = 2000;   // XP para subir el primer nivel
    public static final int XP_POR_CALORIA   = 10;

    // XP de misiones por dificultad
    public static final int XP_MISION_FACIL   =  500;
    public static final int XP_MISION_NORMAL  = 1000;
    public static final int XP_MISION_DIFICIL = 2000;

    /**
     * XP total acumulado necesario para ESTAR en el nivel N.
     * Nivel 1 → 2000, Nivel 2 → 6000, Nivel 3 → 12000...
     * Fórmula: N*(N+1)/2 * 2000
     */
    public static int xpParaAlcanzarNivel(int nivel) {
        if (nivel <= 0) return 0;
        if (nivel > NIVEL_MAX) nivel = NIVEL_MAX;
        return nivel * (nivel + 1) / 2 * XP_BASE;
    }

    /**
     * XP necesario para subir DEL nivel N AL nivel N+1.
     * Nivel 1→2: 4000, Nivel 2→3: 6000, Nivel N→N+1: (N+1)*2000
     */
    public static int xpParaSiguienteNivel(int nivelActual) {
        if (nivelActual >= NIVEL_MAX) return Integer.MAX_VALUE;
        return (nivelActual + 1) * XP_BASE;
    }

    /**
     * XP acumulado desde el inicio del nivel actual hasta el siguiente.
     * Es decir, XP que el usuario ya tiene "dentro" del nivel actual.
     */
    public static int xpDentroDelNivelActual(int xpTotal, int nivelActual) {
        int xpAlInicioDelNivel = xpParaAlcanzarNivel(nivelActual - 1);
        return xpTotal - xpAlInicioDelNivel;
    }

    /**
     * Calcula el nivel correspondiente a un total de XP acumulado.
     */
    /**
     * Calcula el nivel correspondiente a un total de XP acumulado.
     * Con 0 XP → nivel 1 (mínimo)
     * Con 2000 XP → nivel 2 (completó nivel 1)
     * Con 6000 XP → nivel 3 (completó nivel 2)
     */
    public static int nivelParaXp(int xpTotal) {
        if (xpTotal <= 0) return 1;
        int nivel = 1;
        for (int n = 1; n <= NIVEL_MAX; n++) {
            if (xpTotal >= xpParaAlcanzarNivel(n)) {
                nivel = n + 1;
            } else {
                break;
            }
        }
        return Math.min(nivel, NIVEL_MAX);
    }

    /**
     * Convierte calorías quemadas en una actividad a XP.
     */
    public static int caloriasAXp(double calorias) {
        return (int) (calorias * XP_POR_CALORIA);
    }

    /**
     * Progreso en porcentaje dentro del nivel actual (0–100).
     */
    public static int porcentajeProgreso(int xpTotal, int nivelActual) {
        if (nivelActual >= NIVEL_MAX) return 100;
        int xpInicioNivel    = xpParaAlcanzarNivel(nivelActual - 1);
        int xpSiguienteNivel = xpParaAlcanzarNivel(nivelActual);
        int xpEnNivel        = xpTotal - xpInicioNivel;
        int xpNecesario      = xpSiguienteNivel - xpInicioNivel;
        if (xpNecesario <= 0) return 100;
        return Math.min(100, (int) ((xpEnNivel * 100.0) / xpNecesario));
    }

    /**
     * Resultado de procesar XP — contiene nivel nuevo, si subió y cuántos niveles.
     */
    public static class ResultadoXP {
        public final int  nivelAnterior;
        public final int  nivelNuevo;
        public final int  xpTotal;
        public final int  xpGanado;
        public final boolean subioDeNivel;
        public final int  nivelesSubidos;

        public ResultadoXP(int nivelAnterior, int nivelNuevo, int xpTotal, int xpGanado) {
            this.nivelAnterior  = nivelAnterior;
            this.nivelNuevo     = nivelNuevo;
            this.xpTotal        = xpTotal;
            this.xpGanado       = xpGanado;
            this.subioDeNivel   = nivelNuevo > nivelAnterior;
            this.nivelesSubidos = nivelNuevo - nivelAnterior;
        }
    }

    /**
     * Procesa XP ganado y devuelve el resultado con el nuevo nivel.
     * xpActual    XP total actual del usuario
     * nivelActual Nivel actual del usuario
     * xpGanado    XP a añadir
     * ResultadoXP con el nuevo estado
     */
    public static ResultadoXP procesarXP(int xpActual, int nivelActual, int xpGanado) {
        int xpNuevo    = Math.min(xpActual + xpGanado, xpParaAlcanzarNivel(NIVEL_MAX));
        int nivelNuevo = nivelParaXp(xpNuevo);
        nivelNuevo     = Math.max(nivelNuevo, nivelActual); // nunca bajar de nivel
        nivelNuevo     = Math.min(nivelNuevo, NIVEL_MAX);
        return new ResultadoXP(nivelActual, nivelNuevo, xpNuevo, xpGanado);
    }
}
