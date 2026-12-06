package com.example.bookit.config;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * How auth works in this app:
 *
 *  1. POST /api/auth/login with email + password  →  we return a signed JWT.
 *  2. The client sends "Authorization: Bearer <token>" on every request.
 *  3. Spring Security's resource-server support verifies the signature and expiry,
 *     and turns the token's "roles" claim into authorities (ROLE_USER / ROLE_ADMIN).
 *
 * No sessions, no cookies: the server is stateless, so it scales horizontally and
 * survives restarts (handy on a free host that sleeps).
 */
@Configuration(proxyBeanMethods = false)
    @EnableMethodSecurity // enables @PreAuthorize("hasRole('ADMIN')") on controller methods
    public class SecurityConfig {

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            http
                // CSRF protects cookie-based sessions; we use bearer tokens, so it's not needed.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                                       // Public: the tiny web UI, docs, health check, login/register
                                       .requestMatchers("/", "/index.html", "/app.js", "/styles.css", "/favicon.ico").permitAll()
                                       .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                                       .requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
                                       .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                                       .requestMatchers("/error").permitAll()
                                       // Everything else needs a valid token
                                       .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                                      .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
            return http.build();
        }

        /** Maps the "roles" claim ["ADMIN"] to the authority "ROLE_ADMIN". */
        private JwtAuthenticationConverter jwtAuthenticationConverter() {
            JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
            authorities.setAuthoritiesClaimName("roles");
            authorities.setAuthorityPrefix("ROLE_");

            JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
            converter.setJwtGrantedAuthoritiesConverter(authorities);
            return converter;
        }

        /** HMAC-SHA256 key built from app.jwt.secret. The same key signs and verifies. */
        @Bean
        SecretKey jwtSigningKey(AppProperties properties) {
            String secret = properties.jwt().secret();
            if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
                throw new IllegalStateException("app.jwt.secret (env JWT_SECRET) must be at least 32 characters");
            }
            return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        }

        @Bean
        JwtEncoder jwtEncoder(SecretKey jwtSigningKey) {
            return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSigningKey));
        }

        @Bean
        JwtDecoder jwtDecoder(SecretKey jwtSigningKey) {
            return NimbusJwtDecoder.withSecretKey(jwtSigningKey).macAlgorithm(MacAlgorithm.HS256).build();
        }

        /** Stores passwords as "{bcrypt}$2a$10$..." — the prefix lets you upgrade algorithms later. */
        @Bean
        PasswordEncoder passwordEncoder() {
            return PasswordEncoderFactories.createDelegatingPasswordEncoder();
        }
    }
