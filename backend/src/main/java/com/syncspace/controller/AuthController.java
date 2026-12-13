package com.syncspace.controller;
import com.syncspace.dto.ApiResponse;
import com.syncspace.dto.auth.AuthDtos.*;
import com.syncspace.entity.User;
import com.syncspace.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;
@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
 private static final String AUTH_COOKIE="SYNCSPACE_TOKEN";
 private final AuthService auth;
 private final boolean cookieSecure;
 private final String cookieSameSite;
 public AuthController(AuthService auth,@Value("${app.auth-cookie-secure:false}")boolean cookieSecure,@Value("${app.auth-cookie-same-site:Lax}")String cookieSameSite){this.auth=auth;this.cookieSecure=cookieSecure;this.cookieSameSite=cookieSameSite;}
 @GetMapping("/csrf") public ApiResponse<String> csrf(CsrfToken token){return ApiResponse.ok(token.getToken());}
 @PostMapping("/register") public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest r){return authenticated(auth.register(r));}
 @PostMapping("/login") public ResponseEntity<ApiResponse<UserResponse>> login(@Valid @RequestBody LoginRequest r){return authenticated(auth.login(r));}
 @PostMapping("/logout") public ResponseEntity<ApiResponse<Void>> logout(){return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,authCookie("",Duration.ZERO).toString()).body(ApiResponse.ok("Logged out",null));}
 @GetMapping("/me") public ApiResponse<UserResponse> me(@AuthenticationPrincipal User u){return ApiResponse.ok(auth.me(u));}
 private ResponseEntity<ApiResponse<UserResponse>> authenticated(AuthResult result){return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,authCookie(result.accessToken(),Duration.ofDays(1)).toString()).body(ApiResponse.ok("Authentication successful",result.user()));}
 private ResponseCookie authCookie(String token,Duration maxAge){return ResponseCookie.from(AUTH_COOKIE,token).httpOnly(true).secure(cookieSecure).sameSite(cookieSameSite).path("/").maxAge(maxAge).build();}
}
