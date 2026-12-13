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
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import jakarta.servlet.http.Cookie;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.beans.factory.annotation.Value;
@Configuration @EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
 private final JwtService jwt; private final UserRepository users; private final WorkspaceMemberRepository members;
 private final String[] allowedOrigins;
 private final ConcurrentMap<String,Long> sessionUserIds=new ConcurrentHashMap<>();
 public WebSocketConfig(JwtService jwt,UserRepository users,WorkspaceMemberRepository members,@Value("${app.frontend-origin}")String frontendOrigin){
  this.jwt=jwt;this.users=users;this.members=members;
  this.allowedOrigins=java.util.Arrays.stream(frontendOrigin.split(",")).map(String::trim).filter(v->!v.isBlank()).toArray(String[]::new);
 }
 @Override public void registerStompEndpoints(StompEndpointRegistry r){r.addEndpoint("/ws").addInterceptors(new HandshakeInterceptor(){
  @Override public boolean beforeHandshake(ServerHttpRequest request,ServerHttpResponse response,WebSocketHandler handler,Map<String,Object> attributes){
   if(request instanceof ServletServerHttpRequest servletRequest){
    Cookie[] cookies=servletRequest.getServletRequest().getCookies();
    if(cookies!=null)for(Cookie cookie:cookies)if("SYNCSPACE_TOKEN".equals(cookie.getName())&&jwt.validate(cookie.getValue())){attributes.put("syncspaceUserId",jwt.getUserId(cookie.getValue()));break;}
   }
   return true;
  }
  @Override public void afterHandshake(ServerHttpRequest request,ServerHttpResponse response,WebSocketHandler handler,Exception exception){}
 }).setAllowedOriginPatterns(allowedOrigins);}
 @Override public void configureMessageBroker(MessageBrokerRegistry r){r.enableSimpleBroker("/topic","/queue");r.setApplicationDestinationPrefixes("/app");r.setUserDestinationPrefix("/user");}
 @Override public void configureClientInboundChannel(ChannelRegistration registration){
  registration.interceptors(new WebSocketJwtInterceptor(jwt,users,members));
 }
 @Override public void configureClientOutboundChannel(ChannelRegistration registration){
  registration.interceptors(new WorkspaceOutboundInterceptor());
 }

 private boolean hasWorkspaceMembership(String destination,Principal principal){
  String prefix="/topic/workspaces/";
  if(destination==null||!destination.startsWith(prefix)||!(principal instanceof UsernamePasswordAuthenticationToken auth))return false;
  String segment=destination.substring(prefix.length()).split("/")[0];
  try{
   Long workspaceId=Long.valueOf(segment);
   User user=users.findByEmail(auth.getName()).orElse(null);
   return user!=null&&members.findByWorkspaceIdAndUserId(workspaceId,user.getId()).isPresent();
  }catch(NumberFormatException e){return false;}
 }

 class WebSocketJwtInterceptor implements ChannelInterceptor {
  private final JwtService jwt; private final UserRepository users; private final WorkspaceMemberRepository members;
  WebSocketJwtInterceptor(JwtService jwt,UserRepository users,WorkspaceMemberRepository members){this.jwt=jwt;this.users=users;this.members=members;}
  @Override public Message<?> preSend(Message<?> message,MessageChannel channel){
   StompHeaderAccessor accessor=MessageHeaderAccessor.getAccessor(message,StompHeaderAccessor.class);
   if(accessor==null||accessor.getCommand()==null)return message;
   if(accessor.getCommand()==StompCommand.CONNECT){
    Map<String,Object> attributes=accessor.getSessionAttributes();
    Object userId=attributes==null?null:attributes.get("syncspaceUserId");
    if(!(userId instanceof Number id))throw new IllegalArgumentException("Authentication required");
    User user=users.findById(id.longValue()).orElseThrow(()->new IllegalArgumentException("Unknown user"));
    String sessionId=accessor.getSessionId();
    if(sessionId==null)throw new IllegalArgumentException("WebSocket session is required");
    sessionUserIds.put(sessionId,user.getId());
    Principal principal=new UsernamePasswordAuthenticationToken(user.getEmail(),null,List.of(new SimpleGrantedAuthority("ROLE_USER")));
    accessor.setUser(principal);
   }else if(accessor.getCommand()==StompCommand.SEND){
    String destination=accessor.getDestination();
    if(accessor.getUser()==null||destination==null||!destination.startsWith("/app/"))throw new IllegalArgumentException("Client sends must target an authenticated application destination");
   }else if(accessor.getCommand()==StompCommand.SUBSCRIBE){
    Principal principal=accessor.getUser();
    String destination=accessor.getDestination();
    if(!(principal instanceof UsernamePasswordAuthenticationToken))throw new IllegalArgumentException("Authentication required");
    if("/user/queue/notifications".equals(destination))return message;
    if(!hasWorkspaceMembership(destination,principal))throw new IllegalArgumentException("Workspace access denied");
   }else if(accessor.getCommand()==StompCommand.DISCONNECT){
    String sessionId=accessor.getSessionId();
    if(sessionId!=null)sessionUserIds.remove(sessionId);
   }
   return message;
  }
 }

 class WorkspaceOutboundInterceptor implements ChannelInterceptor {
  @Override public Message<?> preSend(Message<?> message,MessageChannel channel){
   StompHeaderAccessor accessor=MessageHeaderAccessor.getAccessor(message,StompHeaderAccessor.class);
   if(accessor==null||accessor.getCommand()!=StompCommand.MESSAGE)return message;
   String destination=accessor.getDestination();
   if(destination!=null&&destination.startsWith("/topic/workspaces/")){
    Long userId=sessionUserIds.get(accessor.getSessionId());
    if(!hasWorkspaceMembership(destination,userId))return null;
   }
   return message;
  }

  private boolean hasWorkspaceMembership(String destination,Long userId){
   String prefix="/topic/workspaces/";
   if(destination==null||!destination.startsWith(prefix)||userId==null)return false;
   String segment=destination.substring(prefix.length()).split("/")[0];
   try{return members.findByWorkspaceIdAndUserId(Long.valueOf(segment),userId).isPresent();}
   catch(NumberFormatException e){return false;}
  }
 }
}
