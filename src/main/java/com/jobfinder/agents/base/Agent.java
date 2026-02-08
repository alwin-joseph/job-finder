package com.jobfinder.agents.base;

import com.jobfinder.a2a.messages.A2ARequest;
import com.jobfinder.a2a.messages.A2AResponse;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import java.util.List;

@Slf4j
@Getter
public abstract class Agent {
    
    protected final String agentId;
    protected final List<String> capabilities;
    
    public Agent(String agentId, List<String> capabilities) {
        this.agentId = agentId;
        this.capabilities = capabilities;
    }
    
    /**
     * Handle incoming A2A request
     */
    public abstract A2AResponse handleRequest(A2ARequest request);
    
    /**
     * Check if agent has a specific capability
     */
    public boolean hasCapability(String capability) {
        return capabilities.contains(capability);
    }
    
    /**
     * Validate request has required capability
     */
    protected boolean validateCapability(A2ARequest request) {
        if (!hasCapability(request.getCapability())) {
            log.warn("Agent {} does not support capability: {}", 
                    agentId, request.getCapability());
            return false;
        }
        return true;
    }
    
    /**
     * Create error response
     */
    protected A2AResponse createErrorResponse(A2ARequest request, String error) {
        return A2AResponse.builder()
            .requestId(request.getMessageId())
            .sourceAgentId(agentId)
            .status("FAILURE")
            .errors(List.of(error))
            .build();
    }
    
    /**
     * Create success response
     */
    protected A2AResponse createSuccessResponse(A2ARequest request, 
                                                java.util.Map<String, Object> data) {
        return A2AResponse.builder()
            .requestId(request.getMessageId())
            .sourceAgentId(agentId)
            .status("SUCCESS")
            .data(data)
            .build();
    }
}
