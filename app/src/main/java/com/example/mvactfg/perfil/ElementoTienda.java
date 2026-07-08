package com.example.mvactfg.perfil;

/**
 * Elemento exclusivo de la tienda, se compra con monedas.
 * drawableRes apunta al vector XML del elemento.
 */
public class ElementoTienda {

    private final int    id;
    private final String tipo;
    private final String nombre;
    private final int    precio;
    private final int    drawableRes;  // R.drawable.XXX

    public ElementoTienda(int id, String tipo, String nombre, int precio, int drawableRes) {
        this.id          = id;
        this.tipo        = tipo;
        this.nombre      = nombre;
        this.precio      = precio;
        this.drawableRes = drawableRes;
    }

    public int    getId()          { return id; }
    public String getTipo()        { return tipo; }
    public String getNombre()      { return nombre; }
    public int    getPrecio()      { return precio; }
    public int    getDrawableRes() { return drawableRes; }
}
