package com.tecnm.merida.restaurant_backend.domain.dto;

public class AuthResponse {
    private String jwt;
    private String id;
    private String rol;
    private String nombre;

    public AuthResponse(String jwt) {
        this.jwt = jwt;
    }

    public AuthResponse(String jwt, String id, String rol, String nombre) {
        this.jwt = jwt;
        this.id = id;
        this.rol = rol;
        this.nombre = nombre;
    }

    public String getJwt() { return jwt; }
    public void setJwt(String jwt) { this.jwt = jwt; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}