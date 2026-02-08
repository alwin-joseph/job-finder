package com.jobfinder.agents;

import com.jobfinder.a2a.handlers.A2AMessageHandler;
import com.jobfinder.a2a.messages.A2ARequest;
import com.jobfinder.a2a.messages.A2AResponse;
import com.jobfinder.agents.base.Agent;
import com.jobfinder.model.*;
import com.jobfinder.repository.EnrichedJobRepository;
import com.jobfinder.repository.UserPreferenceRepository;
import com.jobfinder.service.AIAgentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

@Component
@Slf4j
public class CoordinatorAgent extends Agent {
    
    @Autowired
    private A2AMessageHandler messageHandler;
    
    @Autowired
    private EnrichedJobRepository enrichedJobRepository;
    
    @Autowired
    private UserPreferenceRepository preferenceRepository;
    
    @Autowired
    private AIAgentService aiAgentService;
    
    public CoordinatorAgent() {
        super("coordinator-agent", List.of("orchestrate"));
    }
    
    @Override
    public A2AResponse handleRequest(A2ARequest request) {
        return createErrorResponse(request, "Coordinator does not accept direct requests");
    }
    
    /**
     * Main workflow: Search jobs, analyze with AI, send email
     */
    public void executeDailyJobSearch(UserPreference userPref) {
        log.info("========================================");
        log.info("Starting job search for: {}", userPref.getEmail());
        log.info("Keywords: {}", userPref.getKeywords());
        log.info("Location: {}", userPref.getLocation());
        log.info("========================================");
        
        try {
            // Step 1: Search for jobs
            List<Job> jobs = searchJobs(userPref);
            
            if (jobs.isEmpty()) {
                log.info("No new jobs found.");
                return;
            }
            
            log.info("Found {} jobs", jobs.size());
            
            // Step 2: Enrich jobs with AI insights
            List<EnrichedJob> enrichedJobs = enrichJobsWithAI(jobs, userPref);
            
            if (enrichedJobs.isEmpty()) {
                log.info("No jobs passed AI filtering.");
                return;
            }
            
            // Step 3: Save enriched jobs
            enrichedJobs.forEach(enrichedJobRepository::save);
            log.info("Saved {} enriched jobs", enrichedJobs.size());
            
            // Step 4: Send email digest
            sendEmailDigest(userPref.getEmail(), enrichedJobs);
            log.info("Email sent to {}", userPref.getEmail());
            
            // Step 5: Update user preference
            userPref.setLastRunAt(LocalDateTime.now());
            preferenceRepository.save(userPref);
            
            log.info("========================================");
            log.info("Workflow completed!");
            log.info("Jobs found: {}", jobs.size());
            log.info("Jobs sent: {}", enrichedJobs.size());
            log.info("========================================");
            
        } catch (Exception e) {
            log.error("Workflow failed for: {}", userPref.getEmail(), e);
        }
    }
    
    /**
     * Search jobs using Adzuna API
     */
    private List<Job> searchJobs(UserPreference userPref) {
        A2ARequest request = A2ARequest.builder()
            .sourceAgentId(getAgentId())
            .targetAgentId("job-search-agent")
            .capability("job-search")
            .parameters(Map.of(
                "keywords", userPref.getKeywords(),
                "location", userPref.getLocation(),
                "country", userPref.getCountry()
            ))
            .build();
        
        A2AResponse response = messageHandler.sendAndWait(request, 60);
        
        if (!response.isSuccess()) {
            log.error("Job search failed: {}", response.getErrors());
            return List.of();
        }
        
        @SuppressWarnings("unchecked")
        List<Job> jobs = (List<Job>) response.getData().get("jobs");
        return jobs != null ? jobs : List.of();
    }
    
    /**
     * Enrich jobs with AI insights using Ollama
     */
    private List<EnrichedJob> enrichJobsWithAI(List<Job> jobs, UserPreference userPref) {
        List<EnrichedJob> enrichedJobs = new ArrayList<>();
        
        for (Job job : jobs) {
            try {
                // AI Decision: Should we include this job?
                if (!aiAgentService.shouldLookupCompany(job.getCompany())) {
                    log.debug("AI filtered out: {}", job.getCompany());
                    continue;
                }
                
                // Create enriched job
                EnrichedJob enrichedJob = EnrichedJob.builder()
                    .job(job)
                    .enrichedAt(LocalDateTime.now())
                    .sentInEmail(false)
                    .build();
                
                // Add AI insights
                aiAgentService.enrichJobWithAI(enrichedJob, userPref.getKeywords());
                
                enrichedJobs.add(enrichedJob);
                
                log.info("Enriched: {} at {} (Score: {})", 
                    job.getTitle(), 
                    job.getCompany(),
                    enrichedJob.getRelevanceScore());
                
            } catch (Exception e) {
                log.error("Failed to enrich: {}", job.getTitle(), e);
            }
        }
        
        // Sort by AI relevance score (highest first)
        enrichedJobs.sort((a, b) -> {
            Integer scoreA = a.getRelevanceScore() != null ? a.getRelevanceScore() : 0;
            Integer scoreB = b.getRelevanceScore() != null ? b.getRelevanceScore() : 0;
            return scoreB.compareTo(scoreA);
        });
        
        return enrichedJobs;
    }
    
    /**
     * Send email digest to user
     */
    private void sendEmailDigest(String email, List<EnrichedJob> jobs) {
        A2ARequest request = A2ARequest.builder()
            .sourceAgentId(getAgentId())
            .targetAgentId("email-agent")
            .capability("send-digest")
            .parameters(Map.of(
                "recipient", email,
                "jobs", jobs
            ))
            .build();
        
        messageHandler.sendAndWait(request, 30);
    }
}
