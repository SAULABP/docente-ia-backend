package com.docenteia.backend.dto;

public class AuthDTOs {

    // Datos que llegan al registrarse
    public record RegistroRequest(String nombre, String email, String password) {}

    // Datos que llegan al iniciar sesión
    public record LoginRequest(String email, String password) {}

    // Respuesta con el token tras login/registro exitoso
    public record AuthResponse(String token, String nombre, String email) {}
}