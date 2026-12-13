package com.syncspace.config;
import com.syncspace.entity.User;
import com.syncspace.repository.UserRepository;
import com.syncspace.repository.WorkspaceMemberRepository;
import com.syncspace.security.JwtService;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.socket.config.annotation.*;
import java.security.Principal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
@Configuration @EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
 private final JwtService jwt; private final UserRepository users; private final WorkspaceMemberRepository members;
 private final String[] allowedOrigins;
 public WebSocketConfig(JwtService jwt,UserRepository users,WorkspaceMemberRepository members,@Value("${app.frontend-origin}")String frontendOrigin){
  this.jwt=jwt;this.users=users;this.members=members;
  this.allowedOrigins=java.util.Arrays.stream(frontendOrigin.split(",")).map(String::trim).filter(v->!v.isBlank()).toArray(String[]::new);
 }
 @Override public void registerStompEndpoints(StompEndpointRegistry r){r.addEndpoint("/ws").setAllowedOriginPatterns(allowedOrigins);}
 @Override public void configureMessageBroker(MessageBrokerRegistry r){r.enableSimpleBroker("/topic","/queue");r.setApplicationDestinationPrefixes("/app");r.setUserDestinationPrefix("/user");}
 @Override public void configureClientInboundChannel(ChannelRegistration registration){
  registration.interceptors(new WebSocketJwtInterceptor(jwt,users,members));
 }

 class WebSocketJwtInterceptor implements ChannelInterceptor {
  private final JwtService jwt; private final UserRepository users; private final WorkspaceMemberRepository members;
  WebSocketJwtInterceptor(JwtService jwt,UserRepository users,WorkspaceMemberRepository members){this.jwt=jwt;this.users=users;this.members=members;}
  @Override public Message<?> preSend(Message<?> message,MessageChannel channel){
   StompHeaderAccessor accessor=MessageHeaderAccessor.getAccessor(message,StompHeaderAccessor.class);
   if(accessor==null||accessor.getCommand()==null)return message;
   if(accessor.getCommand()==StompCommand.CONNECT){
    String auth=accessor.getFirstNativeHeader("Authorization");
    if(auth==null||!auth.startsWith("Bearer "))throw new IllegalArgumentException("Missing bearer token");
    String token=auth.substring(7);
    if(!jwt.validate(token))throw new IllegalArgumentException("Invalid token");
    User user=users.findById(jwt.getUserId(token)).orElseThrow(()->new IllegalArgumentException("Unknown user"));
    Principal principal=new UsernamePasswordAuthenticationToken(user.getEmail(),null,List.of(new SimpleGrantedAuthority("ROLE_USER")));
    accessor.setUser(principal);
   }else if(accessor.getCommand()==StompCommand.SUBSCRIBE){
    Principal principal=accessor.getUser();
    if(principal instanceof UsernamePasswordAuthenticationToken auth){
     User user=users.findByEmail(auth.getName()).orElseThrow(()->new IllegalArgumentException("Unknown user"));
     String destination=accessor.getDestination();
     if(destination!=null&&destination.contains("/topic/workspaces/")){
      try{
       String segment=destination.substring(destination.indexOf("/topic/workspaces/")+18).split("/")[0];
       Long workspaceId=Long.valueOf(segment);
       if(members.findByWorkspaceIdAndUserId(workspaceId,user.getId()).isEmpty())throw new IllegalArgumentException("Workspace access denied");
      }catch(NumberFormatException e){throw new IllegalArgumentException("Invalid workspace topic");}
     }
    }else throw new IllegalArgumentException("Authentication required");
   }
   return message;
  }
 }
}
