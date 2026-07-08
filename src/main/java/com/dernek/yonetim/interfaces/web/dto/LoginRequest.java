package com.dernek.yonetim.interfaces.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Giriş isteği – kullanıcı adı ve şifre.
 */
public class LoginRequest {

    @NotBlank(message = "Kullanıcı adı zorunludur")
    private String username;

    @NotBlank(message = "Şifre zorunludur")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
