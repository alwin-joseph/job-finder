package com.jobfinder.agents;

import com.jobfinder.a2a.messages.A2ARequest;
import com.jobfinder.a2a.messages.A2AResponse;
import com.jobfinder.agents.base.Agent;
import com.jobfinder.model.EnrichedJob;
import com.jobfinder.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class EmailNotificationAgent extends Agent {
    
    @Autowired
    private EmailService emailService;
    
    public EmailNotificationAgent() {
        super("email-agent", List.of("send-digest"));
    }
    
    @Override
    public A2AResponse handleRequest(A2ARequest request) {
        if (!validateCapability(request)) {
            return createErrorResponse(request, "Unsupported capability");
        }
        
        try {
            String recipient = (String) request.getParameters().get("recipient");
            @SuppressWarnings("unchecked")
            List<EnrichedJob> jobs = (List<EnrichedJob>) request.getParameters().get("jobs");
            
            log.info("Sending email digest to {} with {} jobs", recipient, jobs.size());
            
            if (jobs.isEmpty()) {
                log.info("No jobs to send, skipping email");
                return createSuccessResponse(request, Map.of(
                    "sent", false,
                    "reason", "No jobs to send"
                ));
            }
            
            emailService.sendJobDigest(recipient, jobs);
            
            return createSuccessResponse(request, Map.of(
                "sent", true,
                "recipient", recipient,
                "job_count", jobs.size()
            ));
            
        } catch (Exception e) {
            log.error("Email sending failed", e);
            return createErrorResponse(request, e.getMessage());
        }
    }
}
