package com.railmadad.security;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.stream.Collectors;
@Component
public class JwtUtil {
 private final SecretKey key; private final long expirationMs;
 public JwtUtil(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-ms}") long exp){
   if(secret.length()<32) throw new IllegalArgumentException("JWT secret must be at least 32 characters");
   key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); expirationMs=exp;
 }
 public String generate(String email, java.util.Set<com.railmadad.entity.Enums.Role> roles){
   return Jwts.builder().subject(email).claim("roles",roles.stream().map(Enum::name).collect(Collectors.toSet()))
     .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+expirationMs)).signWith(key).compact();
 }
 public String extractUsername(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();}
 public boolean valid(String token){try{Jwts.parser().verifyWith(key).build().parseSignedClaims(token);return true;}catch(JwtException|IllegalArgumentException e){return false;}}
}
