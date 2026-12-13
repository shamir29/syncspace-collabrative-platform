package com.syncspace.dto.auth;
import jakarta.validation.constraints.*;
public class AuthDtos {
 public record RegisterRequest(@NotBlank String fullName,@Email @NotBlank String email,@NotBlank @Size(min=8) String password){}
 public record LoginRequest(@Email @NotBlank String email,@NotBlank String password){}
 public record UserResponse(Long id,String fullName,String email,String avatarUrl){}
 public record AuthData(String accessToken,String tokenType,UserResponse user){}
}
