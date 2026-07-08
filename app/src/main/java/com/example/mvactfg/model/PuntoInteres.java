package com.example.mvactfg.model;

/**
 * Ejemplo
 * Punto de interés geográfico de Las Ventas de Retamosa (Toledo).
 * Tipos: ESTATUA, PLAZA, PARQUE
 */
public class PuntoInteres {

    public static final String TIPO_ESTATUA = "ESTATUA";
    public static final String TIPO_PLAZA   = "PLAZA";
    public static final String TIPO_PARQUE  = "PARQUE";

    public static final float RADIO_METROS = 50f; // radio de detección en metros

    private int    id;
    private String nombre;
    private String tipo;
    private String descripcion;
    private double latitud;
    private double longitud;

    public PuntoInteres(int id, String nombre, String tipo,
                        String descripcion, double latitud, double longitud) {
        this.id          = id;
        this.nombre      = nombre;
        this.tipo        = tipo;
        this.descripcion = descripcion;
        this.latitud     = latitud;
        this.longitud    = longitud;
    }

    public int    getId()          { return id; }
    public String getNombre()      { return nombre; }
    public String getTipo()        { return tipo; }
    public String getDescripcion() { return descripcion; }
    public double getLatitud()     { return latitud; }
    public double getLongitud()    { return longitud; }

    /** Icono emoji según el tipo */
    public String getEmoji() {
        switch (tipo) {
            case TIPO_ESTATUA: return "🗿";
            case TIPO_PLAZA:   return "🏛️";
            case TIPO_PARQUE:  return "🌳";
            default:           return "📍";
        }
    }
}
