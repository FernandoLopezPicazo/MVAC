package com.example.mvactfg.model;

public class Actividad {
    private int    id;
    private int    userId;
    private String nombre;       // "Actividad1_2025-06-10"
    private String fecha;        // "2025-06-10"
    private int    pasos;
    private double distanciaKm;
    private double desnivel;
    private double velocidadMedia;
    private double calorias;
    private int    tiempoSegundos;
    private String puntosGps;    // JSON compacto de la ruta

    public Actividad(int userId, String nombre, String fecha,
                     int pasos, double distanciaKm, double desnivel,
                     double velocidadMedia, double calorias,
                     int tiempoSegundos, String puntosGps) {
        this.userId        = userId;
        this.nombre        = nombre;
        this.fecha         = fecha;
        this.pasos         = pasos;
        this.distanciaKm   = distanciaKm;
        this.desnivel      = desnivel;
        this.velocidadMedia = velocidadMedia;
        this.calorias      = calorias;
        this.tiempoSegundos = tiempoSegundos;
        this.puntosGps     = puntosGps;
    }

    // Constructor desde BD (con id)
    public Actividad(int id, int userId, String nombre, String fecha,
                     int pasos, double distanciaKm, double desnivel,
                     double velocidadMedia, double calorias,
                     int tiempoSegundos, String puntosGps) {
        this(userId, nombre, fecha, pasos, distanciaKm, desnivel,
             velocidadMedia, calorias, tiempoSegundos, puntosGps);
        this.id = id;
    }

    public int    getId()               { return id; }
    public int    getUserId()           { return userId; }
    public String getNombre()           { return nombre; }
    public String getFecha()            { return fecha; }
    public int    getPasos()            { return pasos; }
    public double getDistanciaKm()      { return distanciaKm; }
    public double getDesnivel()         { return desnivel; }
    public double getVelocidadMedia()   { return velocidadMedia; }
    public double getCalorias()         { return calorias; }
    public int    getTiempoSegundos()   { return tiempoSegundos; }
    public String getPuntosGps()        { return puntosGps; }
}
