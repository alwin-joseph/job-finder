package com.jobfinder.agents;

import com.jobfinder.a2a.messages.A2ARequest;
import com.jobfinder.a2a.messages.A2AResponse;
import com.jobfinder.agents.base.Agent;
import com.jobfinder.model.Job;
import com.jobfinder.repository.JobRepository;
import com.jobfinder.service.external.AdzunaApiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class JobSearchAgent extends Agent {
    
    @Autowired
    private AdzunaApiService adzunaApi;
    
    @Autowired
    private JobRepository jobRepository;
    
    public JobSearchAgent() {
        super("job-search-agent", List.of("job-search"));
    }
    
    @Override
    public A2AResponse handleRequest(A2ARequest request) {
        if (!validateCapability(request)) {
            return createErrorResponse(request, "Unsupported capability");
        }
        
        try {
            String keywords = (String) request.getParameters().get("keywords");
            String location = (String) request.getParameters().get("location");
            String country = (String) request.getParameters().get("country");
            
            log.info("Searching jobs: keywords={}, location={}, country={}", 
                     keywords, location, country);
            
            // Search jobs via Adzuna API
            List<Job> jobs = adzunaApi.searchJobs(keywords, location, country);
            
            // Save jobs to database (skip duplicates)
            List<Job> newJobs = jobs.stream()
                .filter(job -> jobRepository.findByExternalId(job.getExternalId()).isEmpty())
                .peek(jobRepository::save)
                .toList();
            
            log.info("Found {} new jobs (total: {})", newJobs.size(), jobs.size());
            
            return createSuccessResponse(request, Map.of(
                "jobs", newJobs,
                "total_count", jobs.size(),
                "new_count", newJobs.size()
            ));
            
        } catch (Exception e) {
            log.error("Job search failed", e);
            return createErrorResponse(request, e.getMessage());
        }
    }
}
