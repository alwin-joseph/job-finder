package com.jobfinder.agents;

import com.jobfinder.a2a.handlers.A2AMessageHandler;
import com.jobfinder.a2a.messages.A2ARequest;
import com.jobfinder.a2a.messages.A2AResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class JobSearchAgentTest {
    
    @Autowired
    private JobSearchAgent jobSearchAgent;
    
    @Autowired
    private A2AMessageHandler messageHandler;
    
    @BeforeEach
    void setUp() {
        messageHandler.registerAgent(jobSearchAgent);
    }
    
    @Test
    void testAgentRegistration() {
        assertEquals("job-search-agent", jobSearchAgent.getAgentId());
        assertTrue(jobSearchAgent.hasCapability("job-search"));
    }
    
    @Test
    void testJobSearchCapability() {
        A2ARequest request = A2ARequest.builder()
            .sourceAgentId("test-agent")
            .targetAgentId("job-search-agent")
            .capability("job-search")
            .parameters(Map.of(
                "keywords", "java",
                "location", "bangalore",
                "country", "in"
            ))
            .build();
        
        A2AResponse response = messageHandler.sendAndWait(request, 60);
        
        assertNotNull(response);
        // Note: Actual success depends on valid API credentials
        // In real tests, you'd mock the external API
    }
    
    @Test
    void testUnsupportedCapability() {
        A2ARequest request = A2ARequest.builder()
            .sourceAgentId("test-agent")
            .targetAgentId("job-search-agent")
            .capability("invalid-capability")
            .parameters(Map.of())
            .build();
        
        A2AResponse response = jobSearchAgent.handleRequest(request);
        
        assertTrue(response.isFailure());
        assertNotNull(response.getErrors());
    }
}
