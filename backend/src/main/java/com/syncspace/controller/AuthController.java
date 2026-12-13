package com.syncspace.controller;
import com.syncspace.dto.ApiResponse;
import com.syncspace.dto.auth.AuthDtos.*;
import com.syncspace.entity.User;
import com.syncspace.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
 private final AuthService auth;
 public AuthController(AuthService auth){this.auth=auth;}
 @PostMapping("/register") public ApiResponse<AuthData> register(@Valid @RequestBody RegisterRequest r){return ApiResponse.ok("Authentication successful",auth.register(r));}
 @PostMapping("/login") public ApiResponse<AuthData> login(@Valid @RequestBody LoginRequest r){return ApiResponse.ok("Authentication successful",auth.login(r));}
 @GetMapping("/me") public ApiResponse<UserResponse> me(@AuthenticationPrincipal User u){return ApiResponse.ok(auth.me(u));}
}
