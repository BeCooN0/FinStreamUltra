package org.example.finstreamultra.jwtUtil;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtService {

    @Value("${jwt.key}")
    private String secretKeyString;

    private SecretKey key;
    @PostConstruct
    public void init(){
        key = Keys.hmacShaKeyFor(secretKeyString.getBytes());
    }

    public String generateToken(UserDetails userDetails, String tenant){
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claims(Map.of("tenant", tenant))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(key)
                .compact();
    }

    public String getUsernameFromToken(String token){
        return getClaim(token, Claims::getSubject);
    }

    public Claims getAllJwt(String token){
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public <T> T getClaim(String token, Function<Claims, T> claimResolver){
        Claims allJwt = getAllJwt(token);
        return claimResolver.apply(allJwt);
    }

    public String getTenant(String token){
        return getClaim(token, claims -> claims.get("tenant")).toString();
    }
}