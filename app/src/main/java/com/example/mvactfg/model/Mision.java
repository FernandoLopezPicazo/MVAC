package com.example.mvactfg.model;

/**
 * Representa una misión asignada al usuario.
 */
public class Mision {

    // Tipos de misión
    public static final String TIPO_PASOS      = "PASOS";
    public static final String TIPO_DESNIVEL   = "DESNIVEL";
    public static final String TIPO_VELOCIDAD  = "VELOCIDAD";
    public static final String TIPO_CARDINAL   = "CARDINAL";
    public static final String TIPO_POI        = "POI";

    // Frecuencia
    public static final String FRECUENCIA_DIARIA  = "DIARIA";
    public static final String FRECUENCIA_SEMANAL = "SEMANAL";

    // Estado
    public static final String ESTADO_ACTIVA     = "ACTIVA";
    public static final String ESTADO_COMPLETADA = "COMPLETADA";
    public static final String ESTADO_CADUCADA   = "CADUCADA";

    private int    id;
    private int    userId;
    private String tipo;
    private String titulo;
    private String descripcion;
    private String frecuencia;
    private String estado;
    private String fecha;          // "YYYY-MM-DD" — día de asignación
    private String semana;         // "YYYY-WW" — semana de asignación
    private int    xpRecompensa;

    // Progreso genérico (pasos, metros, km...)
    private double objetivo;
    private double progresoActual;

    // Para misión cardinal: JSON con los tramos de la ruta
    private String datosExtra;     // JSON con tramos o ID del POI

    // Constructor para insertar
    public Mision(int userId, String tipo, String titulo, String descripcion,
                  String frecuencia, String fecha, String semana,
                  int xpRecompensa, double objetivo, String datosExtra) {
        this.userId      = userId;
        this.tipo        = tipo;
        this.titulo      = titulo;
        this.descripcion = descripcion;
        this.frecuencia  = frecuencia;
        this.estado      = ESTADO_ACTIVA;
        this.fecha       = fecha;
        this.semana      = semana;
        this.xpRecompensa = xpRecompensa;
        this.objetivo    = objetivo;
        this.progresoActual = 0;
        this.datosExtra  = datosExtra;
    }

    // Constructor completo desde BD
    public Mision(int id, int userId, String tipo, String titulo, String descripcion,
                  String frecuencia, String estado, String fecha, String semana,
                  int xpRecompensa, double objetivo, double progresoActual, String datosExtra) {
        this.id           = id;
        this.userId       = userId;
        this.tipo         = tipo;
        this.titulo       = titulo;
        this.descripcion  = descripcion;
        this.frecuencia   = frecuencia;
        this.estado       = estado;
        this.fecha        = fecha;
        this.semana       = semana;
        this.xpRecompensa = xpRecompensa;
        this.objetivo     = objetivo;
        this.progresoActual = progresoActual;
        this.datosExtra   = datosExtra;
    }

    // Getters
    public int    getId()             { return id; }
    public int    getUserId()         { return userId; }
    public String getTipo()           { return tipo; }
    public String getTitulo()         { return titulo; }
    public String getDescripcion()    { return descripcion; }
    public String getFrecuencia()     { return frecuencia; }
    public String getEstado()         { return estado; }
    public String getFecha()          { return fecha; }
    public String getSemana()         { return semana; }
    public int    getXpRecompensa()   { return xpRecompensa; }
    public double getObjetivo()       { return objetivo; }
    public double getProgresoActual() { return progresoActual; }
    public String getDatosExtra()     { return datosExtra; }

    // Setters
    public void setId(int id)                       { this.id = id; }
    public void setEstado(String e)                 { this.estado = e; }
    public void setProgresoActual(double p)         { this.progresoActual = p; }

    public boolean isCompletada() { return ESTADO_COMPLETADA.equals(estado); }

    public int getPorcentaje() {
        if (objetivo <= 0) return 0;
        return (int) Math.min(100, (progresoActual / objetivo) * 100);
    }
}
