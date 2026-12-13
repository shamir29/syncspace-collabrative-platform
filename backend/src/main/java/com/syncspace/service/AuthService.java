package com.syncspace.service;
import com.syncspace.dto.auth.AuthDtos.*;
import com.syncspace.entity.User;
import com.syncspace.exception.ApiException;
import com.syncspace.repository.UserRepository;
import com.syncspace.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
 private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthService(UserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
 @Transactional public AuthData register(RegisterRequest r){
  String email=r.email().trim().toLowerCase();
  if(users.existsByEmail(email))throw new ApiException(409,"An account with this email already exists");
  User u=new User();u.setFullName(r.fullName().trim());u.setEmail(email);u.setPasswordHash(encoder.encode(r.password()));users.save(u);
  return auth(u);
 }
 public AuthData login(LoginRequest r){
  User u=users.findByEmail(r.email().trim().toLowerCase()).orElseThrow(()->new ApiException(401,"Invalid email or password"));
  if(!encoder.matches(r.password(),u.getPasswordHash()))throw new ApiException(401,"Invalid email or password");
  return auth(u);
 }
 private AuthData auth(User u){return new AuthData(jwt.generateToken(u.getId(),u.getEmail()),"Bearer",new UserResponse(u.getId(),u.getFullName(),u.getEmail(),u.getAvatarUrl()));}
 public UserResponse me(User u){if(u==null)throw new ApiException(401,"Authentication required");return new UserResponse(u.getId(),u.getFullName(),u.getEmail(),u.getAvatarUrl());}
}
