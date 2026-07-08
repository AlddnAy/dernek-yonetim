package com.dernek.yonetim.interfaces.web.dto;

import java.util.List;

/**
 * Giriş sonucu – başarılıysa JWT token + kullanıcı bilgileri.
 */
public class LoginResponse {

    private final boolean success;
    private final String message;
    private final String username;
    private final List<String> roles;
    private final String token;
    private final Long expiresAtMs;

    private LoginResponse(boolean success, String message, String username, List<String> roles,
                          String token, Long expiresAtMs) {
        this.success = success;
        this.message = message;
        this.username = username;
        this.roles = roles;
        this.token = token;
        this.expiresAtMs = expiresAtMs;
    }

    /** JWT ile başarılı giriş. Frontend token'ı saklayıp isteklerde Authorization: Bearer &lt;token&gt; gönderir. */
    public static LoginResponse success(String username, List<String> roles, String token, long expiresAtMs) {
        return new LoginResponse(true, null, username, roles, token, expiresAtMs);
    }

    public static LoginResponse failure(String message) {
        return new LoginResponse(false, message, null, null, null, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getUsername() {
        return username;
    }

    public List<String> getRoles() {
        return roles;
    }

    public String getToken() {
        return token;
    }

    /** Token'ın geçerlilik bitiş zamanı (epoch ms). */
    public Long getExpiresAtMs() {
        return expiresAtMs;
    }
}
