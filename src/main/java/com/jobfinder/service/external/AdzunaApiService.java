package com.jobfinder.service.external;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobfinder.model.Job;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class AdzunaApiService {
    
    @Value("${apis.adzuna.base-url}")
    private String baseUrl;
    
    @Value("${apis.adzuna.app-id}")
    private String appId;
    
    @Value("${apis.adzuna.app-key}")
    private String appKey;
    
    private final OkHttpClient httpClient = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Search for jobs using Adzuna API
     * 
     * @param keywords Search keywords (e.g., "java developer")
     * @param location Location (e.g., "Bangalore")
     * @param country Country code (e.g., "in" for India)
     * @return List of jobs
     */
    public List<Job> searchJobs(String keywords, String location, String country) {
        try {
            // Build API URL
            String url = String.format(
                "%s/%s/search/1?app_id=%s&app_key=%s&what=%s&where=%s&results_per_page=20",
                baseUrl,
                country,
                appId,
                appKey,
                keywords.replace(" ", "+"),
                location.replace(" ", "+")
            );
            
            log.info("Calling Adzuna API: {}", url.replaceAll("app_key=[^&]*", "app_key=***"));
            
            Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    log.error("Adzuna API error: {}", response.code());
                    return List.of();
                }
                
                String responseBody = response.body().string();
                return parseJobsFromResponse(responseBody);
            }
            
        } catch (Exception e) {
            log.error("Error searching jobs from Adzuna", e);
            return List.of();
        }
    }
    
    private List<Job> parseJobsFromResponse(String jsonResponse) {
        List<Job> jobs = new ArrayList<>();
        
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            JsonNode results = root.get("results");
            
            if (results != null && results.isArray()) {
                for (JsonNode jobNode : results) {
                    Job job = Job.builder()
                        .externalId(jobNode.get("id").asText())
                        .title(jobNode.get("title").asText())
                        .company(jobNode.path("company").path("display_name").asText("Unknown"))
                        .description(jobNode.get("description").asText())
                        .location(jobNode.path("location").path("display_name").asText())
                        .url(jobNode.get("redirect_url").asText())
                        .salaryMin(jobNode.path("salary_min").asText(null))
                        .salaryMax(jobNode.path("salary_max").asText(null))
                        .currency("INR") // Default for India
                        .postedDate(parseDate(jobNode.get("created").asText()))
                        .fetchedAt(LocalDateTime.now())
                        .contractType(jobNode.path("contract_type").asText(null))
                        .category(jobNode.path("category").path("label").asText(null))
                        .processed(false)
                        .build();
                    
                    jobs.add(job);
                }
            }
            
            log.info("Parsed {} jobs from Adzuna response", jobs.size());
            
        } catch (Exception e) {
            log.error("Error parsing Adzuna response", e);
        }
        
        return jobs;
    }
    
    private LocalDate parseDate(String dateString) {
        try {
            // Adzuna returns ISO date format
            return LocalDate.parse(dateString.substring(0, 10));
        } catch (Exception e) {
            return LocalDate.now();
        }
    }
}
