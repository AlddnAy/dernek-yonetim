package com.dernek.yonetim.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Sistem kullanıcısı – giriş için.
 * Şifre veritabanında sadece hash (BCrypt) olarak tutulur.
 */
@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @NotBlank(message = "Kullanıcı adı zorunludur")
    @Size(min = 2, max = 50)
    @Column(name = "username", unique = true, nullable = false, length = 50)
    private String username;

    /**
     * BCrypt ile hashlenmiş şifre. Ham şifre asla saklanmaz.
     */
    @NotBlank(message = "Şifre hash zorunludur")
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    /**
     * Oturum versiyonu: Her başarılı girişte bir arttırılır.
     * JWT içindeki "ver" claim'i ile karşılaştırılarak eski token'lar geçersiz kılınır.
     */
    @Column(name = "token_version")
    private Integer tokenVersion = 0;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private UserRole role = UserRole.USER;

    public AppUser() {
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public Integer getTokenVersion() {
        return tokenVersion;
    }

    public void setTokenVersion(Integer tokenVersion) {
        this.tokenVersion = tokenVersion;
    }
}
