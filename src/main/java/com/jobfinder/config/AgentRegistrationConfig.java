package com.jobfinder.config;

import com.jobfinder.a2a.handlers.A2AMessageHandler;
import com.jobfinder.agents.CoordinatorAgent;
import com.jobfinder.agents.EmailNotificationAgent;
import com.jobfinder.agents.JobSearchAgent;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration to register all agents with the A2A message handler
 * This runs before CommandLineRunner, ensuring agents are available
 */
@Configuration
@Slf4j
public class AgentRegistrationConfig {

    @Autowired
    private A2AMessageHandler messageHandler;

    @Autowired
    private JobSearchAgent jobSearchAgent;

    @Autowired
    private EmailNotificationAgent emailNotificationAgent;

    @Autowired
    private CoordinatorAgent coordinatorAgent;

    @PostConstruct
    public void registerAgents() {
        log.info("Registering agents with A2A message handler...");

        messageHandler.registerAgent(jobSearchAgent);
        messageHandler.registerAgent(emailNotificationAgent);
        messageHandler.registerAgent(coordinatorAgent);

        log.info("All agents registered successfully");
    }
}
