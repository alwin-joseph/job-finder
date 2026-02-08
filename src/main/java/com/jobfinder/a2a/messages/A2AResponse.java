package com.jobfinder.a2a.messages;

import lombok.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class A2AResponse {
    
    private String messageId;
    private String requestId;
    private String sourceAgentId;
    
    @Builder.Default
    private String status = "SUCCESS"; // SUCCESS, FAILURE, PARTIAL
    
    private Map<String, Object> data;
    private List<String> errors;
    
    @Builder.Default
    private Instant timestamp = Instant.now();
    
    public boolean isSuccess() {
        return "SUCCESS".equals(status);
    }
    
    public boolean isFailure() {
        return "FAILURE".equals(status);
    }
}
