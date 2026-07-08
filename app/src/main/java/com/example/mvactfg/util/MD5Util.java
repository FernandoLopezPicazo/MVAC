package com.example.mvactfg.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Mayor seguridad de contraseñas con MD5.
 */
public class MD5Util {

    /**
     * Devuelve el hash MD5 de un texto en hexadecimal minúscula.
     */
    public static String md5(String texto) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] bytes = digest.digest(texto.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return texto;
        }
    }

    /**
     * Comprueba si un texto coincide con un hash MD5.
     */
    public static boolean verificar(String texto, String hashGuardado) {
        if (hashGuardado == null) return false;
        if (!hashGuardado.matches("[a-f0-9]{32}")) {
            return texto.equals(hashGuardado);
        }
        return md5(texto).equals(hashGuardado);
    }
}
