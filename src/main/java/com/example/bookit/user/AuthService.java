package com.example.bookit.user;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.bookit.common.ConflictException;
import com.example.bookit.user.AuthDTOs.*;

import org.springframework.transaction.annotation.Transactional;

public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public TokenResponse register(RegisterRequest request) throws ConflictException {
        if (users.existsByEmailIgnoreCase(request.email().trim().toLowerCase())) {
            throw new ConflictException("Email address is already in use");
        }

        String encodedPassword = passwordEncoder.encode(request.password());

        AppUser user = new AppUser(
            null,
            request.email().toLowerCase(),
            encodedPassword,
            request.fullName(),
            Role.USER,
            null
        );

        AppUser savedUser = users.save(user);
        return new TokenResponse(tokenService.issueToken(savedUser),tokenService.ttlSeconds(),UserResponse.from(user));
    }

    @Transactional(readOnly=true)
    public TokenResponse login(LoginRequest request) {
        AppUser user = users.findByEmailIgnoreCase(request.email())
            .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        return new TokenResponse(tokenService.issueToken(user),tokenService.ttlSeconds(),UserResponse.from(user));
    }
    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        return users.findById(userId)
            .map(UserResponse::from)
            .orElseThrow(() -> new BadCredentialsException("User not found"));
    }
    
}
