package com.dernek.yonetim.infrastructure.security;

import com.dernek.yonetim.domain.entity.AppUser;
import com.dernek.yonetim.infrastructure.persistence.AppUserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Her istekte Authorization: Bearer &lt;token&gt; header'ından JWT alır, doğrular ve
 * SecurityContext'e authentication yazar.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final AppUserRepository appUserRepository;

    public JwtAuthFilter(JwtService jwtService, AppUserRepository appUserRepository) {
        this.jwtService = jwtService;
        this.appUserRepository = appUserRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(AUTHORIZATION_HEADER);
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            String token = header.substring(BEARER_PREFIX.length()).trim();
            if (!token.isEmpty() && jwtService.isValid(token)) {
                try {
                    Claims claims = jwtService.parseAndValidate(token);
                    String username = claims.getSubject();
                    Integer tokenVersion = claims.get("ver", Integer.class);

                    if (username != null && tokenVersion != null) {
                        AppUser user = appUserRepository.findByUsername(username).orElse(null);
                        Integer currentVersion = user == null ? null : user.getTokenVersion();

                        // Kullanıcı yoksa veya ver claim'i, veritabanındaki tokenVersion ile eşleşmiyorsa token geçersiz
                        if (user != null && currentVersion != null && currentVersion.equals(tokenVersion)) {
                            List<?> rawRoles = claims.get("roles", List.class);
                            List<String> roles = rawRoles == null ? List.of() : rawRoles.stream()
                                    .map(Object::toString)
                                    .collect(Collectors.toList());
                            var authorities = roles.stream()
                                    .map(SimpleGrantedAuthority::new)
                                    .collect(Collectors.toList());
                            var auth = new UsernamePasswordAuthenticationToken(username, null, authorities);
                            SecurityContextHolder.getContext().setAuthentication(auth);
                        }
                    }
                } catch (Exception ignored) {
                    // Geçersiz token – authentication set edilmez
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}
