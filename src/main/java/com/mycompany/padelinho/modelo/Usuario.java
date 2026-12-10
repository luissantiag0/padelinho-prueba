package com.mycompany.padelinho.modelo;

public class Usuario {

    private String dni;
    private String nombre;
    private String apellido;
    private String telefono;
    private String email;
    private String contrasena;
    private String rol;
    private String estadoUsu;

    public Usuario(String dni, String nombre, String apellido, String telefono, String email, String contrasena, String rol, String estadoUsu) {
        this.dni = dni;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.email = email;
        this.contrasena = contrasena;
        this.rol = rol;
        this.estadoUsu = estadoUsu;
    }

    public String getDni() {
        return dni;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getEmail() {
        return email;
    }

    public String getContrasena() {
        return contrasena;
    }

    public String getRol() {
        return rol;
    }

    public String getEstadoUsu() {
        return estadoUsu;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public void setEstadoUsu(String estadoUsu) {
        this.estadoUsu = estadoUsu;
    }
}
