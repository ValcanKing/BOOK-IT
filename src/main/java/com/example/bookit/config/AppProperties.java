package com.example.bookit.config;

import java.time.Duration;

public record AppProperties (Jwt jwt,Admin admin){
    public record Jwt(String secret,Duration ttl){

    }

    public record Admin(String email,String password){}

}
