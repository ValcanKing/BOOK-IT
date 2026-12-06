package com.example.bookit.user;

import com.example.bookit.common.ConflictException;
import com.example.bookit.user.AuthDTOs.LoginRequest;
import com.example.bookit.user.AuthDTOs.RegisterRequest;
import com.example.bookit.user.AuthDTOs.TokenResponse;
import com.example.bookit.user.AuthDTOs.UserResponse;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
    @RequestMapping("/api/v1/auth")
    public class AuthController {

        private final AuthService authService;

        public AuthController(AuthService authService) {
            this.authService = authService;
        }

        @PostMapping("/register")
        public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterRequest request) throws ConflictException {
            TokenResponse tokenResponse = authService.register(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(tokenResponse);
        }

        @PostMapping("/login")
        public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
            TokenResponse tokenResponse = authService.login(request);
            return ResponseEntity.ok(tokenResponse);
        }
        @GetMapping("/me")
        public UserResponse me(@AuthenticationPrincipal Jwt jwt){
            return authService.me(Long.valueOf(jwt.getSubject()));
        }
    }
