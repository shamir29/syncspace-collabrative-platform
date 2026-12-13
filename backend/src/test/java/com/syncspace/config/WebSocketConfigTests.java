package com.syncspace.config;

import com.syncspace.entity.User;
import com.syncspace.repository.UserRepository;
import com.syncspace.repository.WorkspaceMemberRepository;
import com.syncspace.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WebSocketConfigTests {
	@Test
	void rejectsAuthenticatedClientSendsToBrokerTopics() {
		JwtService jwt=mock(JwtService.class);
		UserRepository users=mock(UserRepository.class);
		WorkspaceMemberRepository members=mock(WorkspaceMemberRepository.class);
		WebSocketConfig config=new WebSocketConfig(jwt,users,members,"http://localhost:5173");
		var interceptor=config.new WebSocketJwtInterceptor(jwt,users,members);
		Message<?> message=send("/topic/workspaces/1",true);

		assertThrows(IllegalArgumentException.class,()->interceptor.preSend(message,mock(MessageChannel.class)));
	}

	@Test
	void allowsAuthenticatedClientSendsOnlyToApplicationDestinations() {
		JwtService jwt=mock(JwtService.class);
		UserRepository users=mock(UserRepository.class);
		WorkspaceMemberRepository members=mock(WorkspaceMemberRepository.class);
		WebSocketConfig config=new WebSocketConfig(jwt,users,members,"http://localhost:5173");
		var interceptor=config.new WebSocketJwtInterceptor(jwt,users,members);

		assertNotNull(interceptor.preSend(send("/app/client-events",true),mock(MessageChannel.class)));
		assertThrows(IllegalArgumentException.class,()->interceptor.preSend(send("/app/client-events",false),mock(MessageChannel.class)));
	}

	@Test
	void allowsWorkspaceSubscriptionsOnlyForMembers() {
		JwtService jwt=mock(JwtService.class);
		UserRepository users=mock(UserRepository.class);
		WorkspaceMemberRepository members=mock(WorkspaceMemberRepository.class);
		User user=new User();
		user.setId(7L);
		user.setEmail("member@example.test");
		when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
		when(members.findByWorkspaceIdAndUserId(42L,user.getId())).thenReturn(Optional.empty());
		WebSocketConfig config=new WebSocketConfig(jwt,users,members,"http://localhost:5173");
		var interceptor=config.new WebSocketJwtInterceptor(jwt,users,members);

		assertThrows(IllegalArgumentException.class,()->interceptor.preSend(subscribe("/topic/workspaces/42",user.getEmail()),mock(MessageChannel.class)));
		when(members.findByWorkspaceIdAndUserId(42L,user.getId())).thenReturn(Optional.of(mock(com.syncspace.entity.WorkspaceMember.class)));
		assertNotNull(interceptor.preSend(subscribe("/topic/workspaces/42/board",user.getEmail()),mock(MessageChannel.class)));
		assertThrows(IllegalArgumentException.class,()->interceptor.preSend(subscribe("/topic/workspaces/42",null),mock(MessageChannel.class)));
		assertThrows(IllegalArgumentException.class,()->interceptor.preSend(subscribe("/topic/admin",user.getEmail()),mock(MessageChannel.class)));
		assertNotNull(interceptor.preSend(subscribe("/user/queue/notifications",user.getEmail()),mock(MessageChannel.class)));
	}

	@Test
	void outboundWorkspaceEventsStopReachingRemovedMembers() {
		JwtService jwt=mock(JwtService.class);
		UserRepository users=mock(UserRepository.class);
		WorkspaceMemberRepository members=mock(WorkspaceMemberRepository.class);
		User user=new User();
		user.setId(7L);
		user.setEmail("member@example.test");
		when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
		when(users.findById(user.getId())).thenReturn(Optional.of(user));
		when(members.findByWorkspaceIdAndUserId(42L,user.getId())).thenReturn(Optional.empty());
		WebSocketConfig config=new WebSocketConfig(jwt,users,members,"http://localhost:5173");
		var inbound=config.new WebSocketJwtInterceptor(jwt,users,members);
		var outbound=config.new WorkspaceOutboundInterceptor();
		assertNotNull(inbound.preSend(connect(user.getId(),"session-1"),mock(MessageChannel.class)));
		Message<?> event=workspaceEvent("/topic/workspaces/42","session-1");

		assertNull(outbound.preSend(event,mock(MessageChannel.class)));
		when(members.findByWorkspaceIdAndUserId(42L,user.getId())).thenReturn(Optional.of(mock(com.syncspace.entity.WorkspaceMember.class)));
		assertSame(event,outbound.preSend(event,mock(MessageChannel.class)));
		assertNotNull(inbound.preSend(disconnect("session-1"),mock(MessageChannel.class)));
		assertNull(outbound.preSend(event,mock(MessageChannel.class)));
	}

	private Message<?> send(String destination,boolean authenticated) {
		StompHeaderAccessor accessor=StompHeaderAccessor.create(StompCommand.SEND);
		accessor.setDestination(destination);
		if(authenticated)accessor.setUser(new UsernamePasswordAuthenticationToken("member@example.test",null,List.of()));
		accessor.setLeaveMutable(true);
		return MessageBuilder.createMessage(new byte[0],accessor.getMessageHeaders());
	}

	private Message<?> subscribe(String destination,String email) {
		StompHeaderAccessor accessor=StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
		accessor.setDestination(destination);
		if(email!=null)accessor.setUser(new UsernamePasswordAuthenticationToken(email,null,List.of()));
		accessor.setLeaveMutable(true);
		return MessageBuilder.createMessage(new byte[0],accessor.getMessageHeaders());
	}

	private Message<?> workspaceEvent(String destination,String sessionId) {
		StompHeaderAccessor accessor=StompHeaderAccessor.create(StompCommand.MESSAGE);
		accessor.setDestination(destination);
		accessor.setSessionId(sessionId);
		accessor.setLeaveMutable(true);
		return MessageBuilder.createMessage(new byte[0],accessor.getMessageHeaders());
	}

	private Message<?> connect(Long userId,String sessionId) {
		StompHeaderAccessor accessor=StompHeaderAccessor.create(StompCommand.CONNECT);
		accessor.setSessionId(sessionId);
		accessor.setSessionAttributes(Map.of("syncspaceUserId",userId));
		accessor.setLeaveMutable(true);
		return MessageBuilder.createMessage(new byte[0],accessor.getMessageHeaders());
	}

	private Message<?> disconnect(String sessionId) {
		StompHeaderAccessor accessor=StompHeaderAccessor.create(StompCommand.DISCONNECT);
		accessor.setSessionId(sessionId);
		accessor.setLeaveMutable(true);
		return MessageBuilder.createMessage(new byte[0],accessor.getMessageHeaders());
	}
}
