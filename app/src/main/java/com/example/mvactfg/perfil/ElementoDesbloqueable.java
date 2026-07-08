package com.example.mvactfg.perfil;

/**
 * Representa un marco o avatar desbloqueable
 */
public class ElementoDesbloqueable {

    public static final String TIPO_MARCO  = "MARCO";
    public static final String TIPO_AVATAR = "AVATAR";

    private final int    id;
    private final String tipo;
    private final String nombre;
    private final int    nivelRequerido;
    private final int    colorFondo;    // color del marco/avatar en formato ARGB
    private final int    colorBorde;

    public ElementoDesbloqueable(int id, String tipo, String nombre,
                                  int nivelRequerido, int colorFondo, int colorBorde) {
        this.id             = id;
        this.tipo           = tipo;
        this.nombre         = nombre;
        this.nivelRequerido = nivelRequerido;
        this.colorFondo     = colorFondo;
        this.colorBorde     = colorBorde;
    }

    public int    getId()             { return id; }
    public String getTipo()           { return tipo; }
    public String getNombre()         { return nombre; }
    public int    getNivelRequerido() { return nivelRequerido; }
    public int    getColorFondo()     { return colorFondo; }
    public int    getColorBorde()     { return colorBorde; }

    public boolean estaDesbloqueado(int nivelUsuario) {
        return nivelUsuario >= nivelRequerido;
    }
}
