package com.example.mvactfg.model;

public class ResumenDiario {

    private int id;
    private int userId;
    private String fecha;          // formato "YYYY-MM-DD"
    private int pasos;
    private double distanciaKm;
    private double desnivel;       // metros ascendidos
    private double velocidadMedia; // km/h
    private double calorias;
    private int tiempoSegundos;

    // Constructor para insertar nuevo registro
    public ResumenDiario(int userId, String fecha, int pasos, double distanciaKm,
                         double desnivel, double velocidadMedia, double calorias, int tiempoSegundos) {
        this.userId        = userId;
        this.fecha         = fecha;
        this.pasos         = pasos;
        this.distanciaKm   = distanciaKm;
        this.desnivel      = desnivel;
        this.velocidadMedia = velocidadMedia;
        this.calorias      = calorias;
        this.tiempoSegundos = tiempoSegundos;
    }

    // Constructor completo (desde BD)
    public ResumenDiario(int id, int userId, String fecha, int pasos, double distanciaKm,
                         double desnivel, double velocidadMedia, double calorias, int tiempoSegundos) {
        this.id            = id;
        this.userId        = userId;
        this.fecha         = fecha;
        this.pasos         = pasos;
        this.distanciaKm   = distanciaKm;
        this.desnivel      = desnivel;
        this.velocidadMedia = velocidadMedia;
        this.calorias      = calorias;
        this.tiempoSegundos = tiempoSegundos;
    }

    // Getters
    public int getId()               { return id; }
    public int getUserId()           { return userId; }
    public String getFecha()         { return fecha; }
    public int getPasos()            { return pasos; }
    public double getDistanciaKm()   { return distanciaKm; }
    public double getDesnivel()      { return desnivel; }
    public double getVelocidadMedia(){ return velocidadMedia; }
    public double getCalorias()      { return calorias; }
    public int getTiempoSegundos()   { return tiempoSegundos; }

    // Setters
    public void setPasos(int pasos)                    { this.pasos = pasos; }
    public void setDistanciaKm(double d)               { this.distanciaKm = d; }
    public void setDesnivel(double d)                  { this.desnivel = d; }
    public void setVelocidadMedia(double v)            { this.velocidadMedia = v; }
    public void setCalorias(double c)                  { this.calorias = c; }
    public void setTiempoSegundos(int t)               { this.tiempoSegundos = t; }
}
