package com.example.gymbyga;

public class Rutina {
    private int idRutina;
    private String nombreRutina;
    private String descripcion;

    public Rutina(int idRutina, String nombreRutina, String descripcion) {
        this.idRutina = idRutina;
        this.nombreRutina = nombreRutina;
        this.descripcion = descripcion;
    }

    public int getIdRutina() {
        return idRutina;
    }

    public void setIdRutina(int idRutina) {
        this.idRutina = idRutina;
    }

    public String getNombreRutina() {
        return nombreRutina;
    }

    public void setNombreRutina(String nombreRutina) {
        this.nombreRutina = nombreRutina;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    //Sobrescribo toString() para mostrar el nombre en el desplegable

    @Override
    public String toString() {
        return nombreRutina;
    }
}