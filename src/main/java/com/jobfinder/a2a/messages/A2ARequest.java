package com.jobfinder.a2a.messages;

import lombok.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class A2ARequest {
    
    @Builder.Default
    private String messageId = UUID.randomUUID().toString();
    
    private String sourceAgentId;
    private String targetAgentId;
    private String capability;
    private Map<String, Object> parameters;
    
    @Builder.Default
    private Instant timestamp = Instant.now();
    
    private Integer timeout; // seconds
}
