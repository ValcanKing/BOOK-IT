package com.example.bookit.user;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.example.bookit.config.AppProperties;



public class TokenService {
    private final JwtEncoder jwtEncoder;
    private final AppProperties properties;
    private final Clock clock;

    public TokenService(JwtEncoder jwtEncoder, AppProperties properties, Clock clock) {
        this.jwtEncoder = jwtEncoder;
        this.properties = properties;
        this.clock = clock;
    }

    public String issueToken(AppUser user){
        Instant now =clock.instant();
        JwtClaimsSet claims =JwtClaimsSet.builder()
            .issuer("bookit")
            .issuedAt(now)
            .expiresAt(now.plus(properties.jwt().ttl()))
            .subject(String.valueOf(user.getId()))
            .claim("email",user.getEmail())
            .claim("name",user.getFullName())
            .claim("roles",List.of(user.getRole().name()))
            .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue();

    }
    public long ttlSeconds(){
        return properties.jwt().ttl().toSeconds();
    }
}
