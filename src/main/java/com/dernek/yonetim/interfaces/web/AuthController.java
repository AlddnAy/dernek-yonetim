package com.dernek.yonetim.interfaces.web;

import com.dernek.yonetim.domain.entity.AppUser;
import com.dernek.yonetim.infrastructure.persistence.AppUserRepository;
import com.dernek.yonetim.infrastructure.security.JwtService;
import com.dernek.yonetim.interfaces.web.dto.LoginRequest;
import com.dernek.yonetim.interfaces.web.dto.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "Auth", description = "Giriş ve oturum bilgisi")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final long jwtExpirationMs;
    private final AppUserRepository appUserRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          AppUserRepository appUserRepository,
                          @Value("${dernek.jwt.expiration-ms:86400000}") long jwtExpirationMs) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.appUserRepository = appUserRepository;
        this.jwtExpirationMs = jwtExpirationMs;
    }

    @Operation(summary = "Giriş", description = "Kullanıcı adı ve şifre ile giriş. Başarılı cevaptaki token'ı kopyalayıp sağ üstten Authorize ile yapıştırın.")
    @ApiResponse(responseCode = "200", description = "Başarılı; response'ta token ve expiresAtMs döner")
    @ApiResponse(responseCode = "400", description = "Geçersiz istek (eksik/hatalı alan)")
    @ApiResponse(responseCode = "401", description = "Geçersiz kullanıcı adı veya şifre")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
            List<String> roles = authentication.getAuthorities().stream()
                    .map(Object::toString)
                    .collect(Collectors.toList());
            String username = authentication.getName();

            // Kullanıcının token versiyonunu artır (her başarılı girişte +1)
            AppUser user = appUserRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalStateException("Kullanıcı bulundu ama AppUser kaydı yok: " + username));
            int currentVersion = user.getTokenVersion() == null ? 0 : user.getTokenVersion();
            int newVersion = currentVersion + 1;
            user.setTokenVersion(newVersion);
            appUserRepository.save(user);

            long expiresAtMs = System.currentTimeMillis() + jwtExpirationMs;
            String token = jwtService.generateToken(username, roles, newVersion);
            return ResponseEntity.ok(LoginResponse.success(username, roles, token, expiresAtMs));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @Operation(summary = "Oturum bilgisi", description = "Geçerli JWT ile çağrılırsa kullanıcı adı ve roller döner; token yoksa 401.")
    @GetMapping("/whoami")
    public ResponseEntity<?> whoami() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        List<String> roles = auth.getAuthorities().stream().map(Object::toString).collect(Collectors.toList());
        return ResponseEntity.ok(new WhoamiResponse(true, auth.getName(), roles));
    }

    /** whoami için basit response (LoginResponse'tan ayrı, sadece okuma) */
    public record WhoamiResponse(boolean authenticated, String username, List<String> roles) {}
}
