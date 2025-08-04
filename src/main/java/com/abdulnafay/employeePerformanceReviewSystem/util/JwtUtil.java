package com.abdulnafay.employeePerformanceReviewSystem.util;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.abdulnafay.employeePerformanceReviewSystem.models.AuthenticationResponse;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;


@Component
public class JwtUtil {
    @Value("${application.security.jwt.secret-key}")
    private String secretKey;

    @Value("${application.security.jwt.access-token-expiration}")
    private long accessTokenExpiry;

    @Value("${application.security.jwt.refresh-token-expiration}")
    private long refreshTokenExpiry;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public Date extractExpiration(String token) {
        return extractAllClaims(token).getExpiration();
    }

    public String extractClaim(String token, String claim) {
        return extractAllClaims(token).get(claim, String.class);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public AuthenticationResponse generateToken(String userName) {
        Map<String, Object> claims = new HashMap<>();
        return new AuthenticationResponse(createAccessToken(claims, userName, accessTokenExpiry), createAccessToken(claims, userName, refreshTokenExpiry));
    }

    public String generateAccessToken(String userName) {
        Map<String, Object> claims = new HashMap<>();
        return createAccessToken(claims, userName, accessTokenExpiry);
    }

    public String generateRefreshToken(String userName) {
        Map<String, Object> claims = new HashMap<>();
        return createAccessToken(claims, userName, refreshTokenExpiry);
    }

    private String createAccessToken(Map<String, Object> claims, String subject, long expiry) {
        return Jwts.builder().claims(claims).subject(subject).header().empty().add("typ", "JWT").and()
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiry)).signWith(getSigningKey()).compact();
    }

    public boolean validateToken(String token) {
        return !isTokenExpired(token);
    }
}
