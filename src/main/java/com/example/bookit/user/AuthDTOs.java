package com.example.bookit.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDTOs {
    private AuthDTOs(){}

    public record RegisterRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min=8,max=72, message="Size must be at least 8 characters long and less than 72 characters")
        String password,
        @NotBlank @Size(max=120)
        String fullName){}
    public record LoginRequest(@NotBlank @Email String email,@NotBlank String password){
        
    }
    public record TokenResponse(String token, Long expiresInSeconds, UserResponse user) {}

    public record UserResponse(Long id, String email, String fullName, Role role) {
        public static UserResponse from(AppUser user) {
            return new UserResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole());
        }
    }
}
