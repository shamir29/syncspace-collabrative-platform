package com.syncspace.security;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Arrays;

@Service
public class JwtService {
 private final SecretKey key;
 public JwtService(@Value("${app.jwt-secret}") String secret,@Value("${spring.profiles.active:}") String activeProfiles){
  boolean production=Arrays.asList(activeProfiles.split(",")).contains("prod");
  if(secret==null||secret.isBlank()||secret.contains("change-this-development-secret"))throw new IllegalStateException("app.jwt-secret must be configured");
  if(secret.getBytes(StandardCharsets.UTF_8).length<32)throw new IllegalStateException("app.jwt-secret must contain at least 32 bytes");
  if(production&&secret.length()<64)throw new IllegalStateException("Production app.jwt-secret must contain at least 64 characters");
  this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
 }
 public String generateToken(Long userId,String email){
  return Jwts.builder().subject(String.valueOf(userId)).claim("email",email).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+86400000)).signWith(key).compact();
 }
 public Long getUserId(String token){
  return Long.valueOf(parse(token).getPayload().getSubject());
 }
 public boolean validate(String token){try{parse(token);return true;}catch(JwtException|IllegalArgumentException e){return false;}}
 private Jws<Claims> parse(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token);}
}
