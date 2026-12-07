package com.example.bookit.config;

import java.time.Duration;
import java.time.ZoneId;

public record AppProperties (Jwt jwt,Admin admin){
    public record Jwt(String secret,Duration ttl){

    }

    public record Admin(String email,String password){}

    public record Booking(String timezone, int openHour, int closeHour, int slotMinutes, Duration maxDuration) {
        public ZoneId zone() {
            return ZoneId.of(timezone);
        }
    }
}
