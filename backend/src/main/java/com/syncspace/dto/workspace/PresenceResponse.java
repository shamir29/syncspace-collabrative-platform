package com.syncspace.dto.workspace;
import java.time.Instant;
public record PresenceResponse(Long userId,String fullName,String email,String role,boolean online,Instant lastSeen){}
