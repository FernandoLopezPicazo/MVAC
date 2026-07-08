package com.example.mvactfg.perfil;

import java.util.ArrayList;
import java.util.List;

/**
 * Catálogo de elementos del perfil de MVAC.
 *
 * AVATARES DE TIENDA:                     ids 101-110  (101 = gratis)
 * MARCOS DE TIENDA:                       ids 201-218  (201 = gratis)
 */
public class CatalogoDesbloqueable {

    // ── Avatares de tienda ────────────────────────────────────────────────────

    public static List<ElementoTienda> getAvataresTienda() {
        List<ElementoTienda> lista = new ArrayList<>();
        // 101 = GRATIS (precio 0)
        lista.add(new ElementoTienda(101, ElementoDesbloqueable.TIPO_AVATAR, "Chica Rubia",   0,   com.example.mvactfg.R.drawable.avatar_01));
        lista.add(new ElementoTienda(102, ElementoDesbloqueable.TIPO_AVATAR, "Chico Moreno",  500, com.example.mvactfg.R.drawable.avatar_02));
        lista.add(new ElementoTienda(103, ElementoDesbloqueable.TIPO_AVATAR, "Chico Curly",   500, com.example.mvactfg.R.drawable.avatar_03));
        lista.add(new ElementoTienda(104, ElementoDesbloqueable.TIPO_AVATAR, "Chico Casual",  600, com.example.mvactfg.R.drawable.avatar_04));
        lista.add(new ElementoTienda(105, ElementoDesbloqueable.TIPO_AVATAR, "Chica Mechas",  600, com.example.mvactfg.R.drawable.avatar_05));
        lista.add(new ElementoTienda(106, ElementoDesbloqueable.TIPO_AVATAR, "Chica Morena",  700, com.example.mvactfg.R.drawable.avatar_06));
        return lista;
    }

    // ── Marcos de tienda ──────────────────────────────────────────────────────

    public static List<ElementoTienda> getMarcosTienda() {
        List<ElementoTienda> lista = new ArrayList<>();
        lista.add(new ElementoTienda(201, ElementoDesbloqueable.TIPO_MARCO, "Marco Gatita",    500,  com.example.mvactfg.R.drawable.marco_01));
        lista.add(new ElementoTienda(202, ElementoDesbloqueable.TIPO_MARCO, "Marco Rana",      500,  com.example.mvactfg.R.drawable.marco_rana));
        lista.add(new ElementoTienda(203, ElementoDesbloqueable.TIPO_MARCO, "Marco Ángel",     600,  com.example.mvactfg.R.drawable.marco_angel));
        lista.add(new ElementoTienda(204, ElementoDesbloqueable.TIPO_MARCO, "Marco Zorro",     600,  com.example.mvactfg.R.drawable.marco_zorro));
        lista.add(new ElementoTienda(205, ElementoDesbloqueable.TIPO_MARCO, "Marco Azul",      700,  com.example.mvactfg.R.drawable.marco_azul));
        lista.add(new ElementoTienda(206, ElementoDesbloqueable.TIPO_MARCO, "Marco Bruja",     700,  com.example.mvactfg.R.drawable.marco_bruja));
        lista.add(new ElementoTienda(207, ElementoDesbloqueable.TIPO_MARCO, "Marco Estrella",  -1,   com.example.mvactfg.R.drawable.marco_estrella)); // desbloqueado por defecto
        lista.add(new ElementoTienda(209, ElementoDesbloqueable.TIPO_MARCO, "Marco Unicornio", 800,  com.example.mvactfg.R.drawable.marco_unicornio));
        lista.add(new ElementoTienda(212, ElementoDesbloqueable.TIPO_MARCO, "Marco Mago",      900,  com.example.mvactfg.R.drawable.marco_05));
        lista.add(new ElementoTienda(213, ElementoDesbloqueable.TIPO_MARCO, "Marco Mariposa",  0,  com.example.mvactfg.R.drawable.marco_06));
        lista.add(new ElementoTienda(214, ElementoDesbloqueable.TIPO_MARCO, "Marco Misterio",  1000, com.example.mvactfg.R.drawable.marco_07));
        lista.add(new ElementoTienda(215, ElementoDesbloqueable.TIPO_MARCO, "Marco Arcoíris",  1000, com.example.mvactfg.R.drawable.marco_04));
        return lista;
    }
    //Avatares
    public static List<ElementoDesbloqueable> getAvatares() {
        List<ElementoDesbloqueable> lista = new ArrayList<>();
        lista.add(new ElementoDesbloqueable(1,  ElementoDesbloqueable.TIPO_AVATAR, "Caminante",    1,  0xFF1E88E5, 0xFF1565C0));
        lista.add(new ElementoDesbloqueable(2,  ElementoDesbloqueable.TIPO_AVATAR, "Explorador",   5,  0xFF43A047, 0xFF2E7D32));
        lista.add(new ElementoDesbloqueable(3,  ElementoDesbloqueable.TIPO_AVATAR, "Viajero",      15, 0xFFE53935, 0xFFB71C1C));
        lista.add(new ElementoDesbloqueable(4,  ElementoDesbloqueable.TIPO_AVATAR, "Aventurero",   25, 0xFFFB8C00, 0xFFE65100));
        lista.add(new ElementoDesbloqueable(5,  ElementoDesbloqueable.TIPO_AVATAR, "Montañero",    35, 0xFF8E24AA, 0xFF6A1B9A));
        lista.add(new ElementoDesbloqueable(6,  ElementoDesbloqueable.TIPO_AVATAR, "Marchador",    45, 0xFF00ACC1, 0xFF006064));
        lista.add(new ElementoDesbloqueable(7,  ElementoDesbloqueable.TIPO_AVATAR, "Conquistador", 55, 0xFFD81B60, 0xFF880E4F));
        lista.add(new ElementoDesbloqueable(8,  ElementoDesbloqueable.TIPO_AVATAR, "Maestro",      65, 0xFF3949AB, 0xFF1A237E));
        lista.add(new ElementoDesbloqueable(9,  ElementoDesbloqueable.TIPO_AVATAR, "Leyenda",      75, 0xFF00897B, 0xFF004D40));
        lista.add(new ElementoDesbloqueable(10, ElementoDesbloqueable.TIPO_AVATAR, "Inmortal",     85, 0xFFC62828, 0xFFFFD600));
        lista.add(new ElementoDesbloqueable(11, ElementoDesbloqueable.TIPO_AVATAR, "Ascendido",    95, 0xFF4527A0, 0xFFE040FB));
        return lista;
    }

    // Marcos

    public static List<ElementoDesbloqueable> getMarcos() {
        List<ElementoDesbloqueable> lista = new ArrayList<>();
        lista.add(new ElementoDesbloqueable(21, ElementoDesbloqueable.TIPO_MARCO, "Marco Básico",     1,   0xFF424242, 0xFF9E9E9E));
        lista.add(new ElementoDesbloqueable(22, ElementoDesbloqueable.TIPO_MARCO, "Marco Bronce",     10,  0xFF4E342E, 0xFFCD7F32));
        lista.add(new ElementoDesbloqueable(23, ElementoDesbloqueable.TIPO_MARCO, "Marco Plata",      20,  0xFF37474F, 0xFFC0C0C0));
        lista.add(new ElementoDesbloqueable(24, ElementoDesbloqueable.TIPO_MARCO, "Marco Esmeralda",  30,  0xFF1B5E20, 0xFF4CAF50));
        lista.add(new ElementoDesbloqueable(25, ElementoDesbloqueable.TIPO_MARCO, "Marco Zafiro",     40,  0xFF0D47A1, 0xFF2196F3));
        lista.add(new ElementoDesbloqueable(26, ElementoDesbloqueable.TIPO_MARCO, "Marco Oro",        50,  0xFF4A148C, 0xFFFFD700));
        lista.add(new ElementoDesbloqueable(27, ElementoDesbloqueable.TIPO_MARCO, "Marco Rubí",       60,  0xFFB71C1C, 0xFFF44336));
        lista.add(new ElementoDesbloqueable(28, ElementoDesbloqueable.TIPO_MARCO, "Marco Amatista",   70,  0xFF4A148C, 0xFFCE93D8));
        lista.add(new ElementoDesbloqueable(29, ElementoDesbloqueable.TIPO_MARCO, "Marco Diamante",   80,  0xFF006064, 0xFF80DEEA));
        lista.add(new ElementoDesbloqueable(30, ElementoDesbloqueable.TIPO_MARCO, "Marco Obsidiana",  90,  0xFF212121, 0xFF616161));
        lista.add(new ElementoDesbloqueable(31, ElementoDesbloqueable.TIPO_MARCO, "Marco Legendario", 100, 0xFF3E2723, 0xFFFFAB00));
        return lista;
    }

}
