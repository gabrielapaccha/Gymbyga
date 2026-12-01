package com.example.gymbyga;

public class Registro {
    private int idRegistro;
    private String fecha;
    private double pesoKg;
    private int repeticiones;
    private int idEjercicio;
    private int idRutina;
    private String nombreRutina;
//Restrigo de bloques
    public Registro(int idRegistro, String fecha, double pesoKg, int repeticiones, int idEjercicio, int idRutina) {
        this.idRegistro = idRegistro;
        this.fecha = fecha;
        this.pesoKg = pesoKg;
        this.repeticiones = repeticiones;
        this.idEjercicio = idEjercicio;
        this.idRutina = idRutina;
    }

    public int getIdRegistro() {
        return idRegistro;
    }

    public String getFecha() {
        return fecha;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public int getRepeticiones() {
        return repeticiones;
    }

    public int getIdEjercicio() {
        return idEjercicio;
    }

    public int getIdRutina() {
        return idRutina;
    }

    public String getNombreRutina() {
        return nombreRutina;
    }

    public void setNombreRutina(String nombreRutina) {
        this.nombreRutina = nombreRutina;
    }
}