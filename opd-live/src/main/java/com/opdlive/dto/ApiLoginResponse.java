package com.opdlive.dto;

// JSON response of POST /api/auth/login (no password is ever returned)
public class ApiLoginResponse {

    private String token;
    private String email;
    private String role;

    public ApiLoginResponse(String token, String email, String role) {
        this.token = token;
        this.email = email;
        this.role = role;
    }

    public String getToken() { return token; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
}
