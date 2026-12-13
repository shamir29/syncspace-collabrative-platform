package com.syncspace.security;
import com.syncspace.entity.User;
import com.syncspace.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Cookie;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException; import java.util.List;
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
 private final JwtService jwt; private final UserRepository users;
 public JwtAuthFilter(JwtService jwt,UserRepository users){this.jwt=jwt;this.users=users;}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  String token=null;
  Cookie[] cookies=req.getCookies();
  if(cookies!=null)for(Cookie cookie:cookies)if("SYNCSPACE_TOKEN".equals(cookie.getName())){token=cookie.getValue();break;}
  if(token!=null&&jwt.validate(token)){
   Long id=jwt.getUserId(token);User u=users.findById(id).orElse(null);
   if(u!=null){var auth=new UsernamePasswordAuthenticationToken(u,null,List.of(new SimpleGrantedAuthority("ROLE_USER")));SecurityContextHolder.getContext().setAuthentication(auth);}
  }
  chain.doFilter(req,res);
 }
}
