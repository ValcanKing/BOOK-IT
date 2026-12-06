package com.example.bookit.common;

import java.util.List;

import org.springframework.security.oauth2.jwt.Jwt;

import com.example.bookit.user.Role;

public class CurrentUser {
    private CurrentUser(){}

    public static Long id(Jwt jwt){
        return Long.valueOf(jwt.getSubject());
    }
    public static boolean isAdmin(Jwt jwt){
        List<String> roles = jwt.getClaimAsStringList("roles");
        return roles !=null && roles.contains("admin");
    }
}
