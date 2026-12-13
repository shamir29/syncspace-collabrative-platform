package com.syncspace.config;
import com.syncspace.security.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.authentication.session.NullAuthenticatedSessionStrategy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;
import java.util.Arrays;
@Configuration
public class SecurityConfig {
 private final JwtAuthFilter jwtFilter; private final String frontendOrigin; private final boolean cookieSecure; private final String cookieSameSite;
 public SecurityConfig(JwtAuthFilter jwtFilter,@Value("${app.frontend-origin}")String frontendOrigin,@Value("${spring.profiles.active:}")String activeProfiles,@Value("${app.auth-cookie-secure:false}")boolean cookieSecure,@Value("${app.auth-cookie-same-site:Lax}")String cookieSameSite){
  this.jwtFilter=jwtFilter;
  boolean production=Arrays.asList(activeProfiles.split(",")).contains("prod");
  if(production&&(frontendOrigin==null||frontendOrigin.isBlank()))throw new IllegalStateException("FRONTEND_ORIGIN is required in the prod profile");
  this.frontendOrigin=frontendOrigin;this.cookieSecure=cookieSecure;this.cookieSameSite=cookieSameSite;
 }
 @Bean SecurityFilterChain filterChain(HttpSecurity http)throws Exception{
  CookieCsrfTokenRepository csrfRepository=CookieCsrfTokenRepository.withHttpOnlyFalse();
  csrfRepository.setCookieCustomizer(cookie->cookie.path("/").secure(cookieSecure).sameSite(cookieSameSite));
  http.csrf(csrf->csrf.csrfTokenRepository(csrfRepository).csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()).sessionAuthenticationStrategy(new NullAuthenticatedSessionStrategy())).cors(Customizer.withDefaults()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.requestMatchers(org.springframework.http.HttpMethod.GET,"/api/v1/auth/csrf").permitAll()
    .requestMatchers(org.springframework.http.HttpMethod.POST,"/api/v1/auth/register","/api/v1/auth/login").permitAll()
    .requestMatchers("/api/v1/health","/actuator/health","/ws","/ws/**","/app/**","/topic/**").permitAll().anyRequest().authenticated())
    .headers(headers->headers
     .frameOptions(frame->frame.deny())
     .contentTypeOptions(Customizer.withDefaults())
     .httpStrictTransportSecurity(hsts->hsts.includeSubDomains(true).preload(true)))
    .addFilterBefore(jwtFilter,UsernamePasswordAuthenticationFilter.class);
  return http.build();
 }
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource(){
  CorsConfiguration c=new CorsConfiguration();
  java.util.ArrayList<String> origins=new java.util.ArrayList<>(Arrays.stream(frontendOrigin.split(",")).map(String::trim).filter(v->!v.isBlank()).toList());
  c.setAllowedOrigins(origins.stream().distinct().toList());
  c.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));c.setAllowedHeaders(List.of("*"));c.setAllowCredentials(true);
  UrlBasedCorsConfigurationSource s=new UrlBasedCorsConfigurationSource();s.registerCorsConfiguration("/**",c);return s;
 }
}
