package com.jobfinder.a2a.handlers;

import com.jobfinder.a2a.messages.A2ARequest;
import com.jobfinder.a2a.messages.A2AResponse;
import com.jobfinder.agents.base.Agent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.*;
import java.util.List;

@Component
@Slf4j
public class A2AMessageHandler {
    
    private final Map<String, Agent> agents = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(10);
    
    public void registerAgent(Agent agent) {
        agents.put(agent.getAgentId(), agent);
        log.info("Registered agent: {} with capabilities: {}", 
                 agent.getAgentId(), agent.getCapabilities());
    }
    
    /**
     * Send message and wait for response (synchronous)
     */
    public A2AResponse sendAndWait(A2ARequest request) {
        return sendAndWait(request, 30); // default 30 seconds timeout
    }
    
    public A2AResponse sendAndWait(A2ARequest request, int timeoutSeconds) {
        Agent targetAgent = agents.get(request.getTargetAgentId());
        
        if (targetAgent == null) {
            log.error("Target agent not found: {}", request.getTargetAgentId());
            return A2AResponse.builder()
                .requestId(request.getMessageId())
                .status("FAILURE")
                .errors(List.of("Target agent not found: " + request.getTargetAgentId()))
                .build();
        }
        
        try {
            log.debug("Sending request {} from {} to {} for capability: {}", 
                     request.getMessageId(),
                     request.getSourceAgentId(),
                     request.getTargetAgentId(),
                     request.getCapability());
            
            Future<A2AResponse> future = executor.submit(() -> 
                targetAgent.handleRequest(request)
            );
            
            A2AResponse response = future.get(timeoutSeconds, TimeUnit.SECONDS);
            
            log.debug("Received response {} with status: {}", 
                     response.getMessageId(), response.getStatus());
            
            return response;
            
        } catch (TimeoutException e) {
            log.error("Request {} timed out after {} seconds", 
                     request.getMessageId(), timeoutSeconds);
            return A2AResponse.builder()
                .requestId(request.getMessageId())
                .sourceAgentId(request.getTargetAgentId())
                .status("FAILURE")
                .errors(List.of("Request timed out"))
                .build();
                
        } catch (Exception e) {
            log.error("Error processing request: {}", request.getMessageId(), e);
            return A2AResponse.builder()
                .requestId(request.getMessageId())
                .sourceAgentId(request.getTargetAgentId())
                .status("FAILURE")
                .errors(List.of(e.getMessage()))
                .build();
        }
    }
    
    /**
     * Send message asynchronously (fire and forget)
     */
    public CompletableFuture<A2AResponse> sendAsync(A2ARequest request) {
        return CompletableFuture.supplyAsync(() -> sendAndWait(request), executor);
    }
    
    /**
     * Broadcast message to all agents with a specific capability
     */
    public List<A2AResponse> broadcast(String capability, A2ARequest request) {
        return agents.values().stream()
            .filter(agent -> agent.hasCapability(capability))
            .map(agent -> {
                A2ARequest agentRequest = A2ARequest.builder()
                    .messageId(request.getMessageId())
                    .sourceAgentId(request.getSourceAgentId())
                    .targetAgentId(agent.getAgentId())
                    .capability(capability)
                    .parameters(request.getParameters())
                    .build();
                return sendAndWait(agentRequest);
            })
            .toList();
    }
    
    public void shutdown() {
        executor.shutdown();
    }
}
