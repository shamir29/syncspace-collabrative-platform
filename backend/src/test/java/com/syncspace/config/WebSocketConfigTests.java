package com.syncspace.config;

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

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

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

	private Message<?> send(String destination,boolean authenticated) {
		StompHeaderAccessor accessor=StompHeaderAccessor.create(StompCommand.SEND);
		accessor.setDestination(destination);
		if(authenticated)accessor.setUser(new UsernamePasswordAuthenticationToken("member@example.test",null,List.of()));
		accessor.setLeaveMutable(true);
		return MessageBuilder.createMessage(new byte[0],accessor.getMessageHeaders());
	}
}
