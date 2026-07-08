package com.example.mvactfg.model;

public class User {

    private int id;
    private String username, password, nombre, apellido, email, ciudad;
    private double peso;
    private int    edad, altura, level, experiencePoints, monedas;

    // Constructor registro nuevo
    public User(String username, String password, String nombre, String apellido,
                String email, String ciudad) {
        this.username = username; this.password = password;
        this.nombre   = nombre;   this.apellido  = apellido;
        this.email    = email;    this.ciudad    = ciudad;
        this.peso = 0; this.edad = 0; this.altura = 0;
        this.level = 1; this.experiencePoints = 0; this.monedas = 0;
    }

    // Constructor completo desde BD
    public User(int id, String username, String password, String nombre, String apellido,
                String email, String ciudad, double peso, int edad, int altura,
                int level, int xp, int monedas) {
        this.id = id; this.username = username; this.password = password;
        this.nombre = nombre; this.apellido = apellido;
        this.email  = email;  this.ciudad   = ciudad;
        this.peso   = peso;   this.edad     = edad;   this.altura = altura;
        this.level  = level;  this.experiencePoints = xp; this.monedas = monedas;
    }

    public int    getId()               { return id; }
    public String getUsername()         { return username; }
    public String getPassword()         { return password; }
    public String getNombre()           { return nombre; }
    public String getApellido()         { return apellido; }
    public String getEmail()            { return email; }
    public String getCiudad()           { return ciudad; }
    public double getPeso()             { return peso; }
    public int    getEdad()             { return edad; }
    public int    getAltura()           { return altura; }
    public int    getLevel()            { return level; }
    public int    getExperiencePoints() { return experiencePoints; }
    public int    getMonedas()          { return monedas; }

    public double getPesoEfectivo()     { return peso > 0 ? peso : 70.0; }
    public boolean perfilIncompleto()   { return peso <= 0 || edad <= 0 || altura <= 0; }

    public void setId(int id)               { this.id = id; }
    public void setLevel(int l)             { this.level = l; }
    public void setExperiencePoints(int xp) { this.experiencePoints = xp; }
    public void setMonedas(int m)           { this.monedas = m; }
}
