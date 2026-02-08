package com.jobfinder.service;

import com.jobfinder.config.AgentDecisionService;
import com.jobfinder.config.JobAnalysisService;
import com.jobfinder.model.EnrichedJob;
import com.jobfinder.model.Job;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * AI-powered agent service using LangChain4j and LLM
 * Provides intelligent decision-making and analysis
 */
@Service
@Slf4j
public class AIAgentService {

    @Autowired
    private AgentDecisionService decisionService;

    @Autowired
    private JobAnalysisService analysisService;

    @Value("${agents.use-ai-decision-making:true}")
    private boolean useAI;

    /**
     * Determine if we should look up a company's location
     * Uses LLM to make intelligent decision
     */
    public boolean shouldLookupCompany(String companyName) {
        if (!useAI) {
            return true; // Fallback: always lookup
        }

        try {
            log.debug("Asking LLM: Should lookup company '{}'?", companyName);
            String response = decisionService.shouldLookupCompany(companyName);
            boolean should = response.trim().toUpperCase().contains("YES");
            log.debug("LLM decision: {}", should ? "YES" : "NO");
            return should;
        } catch (Exception e) {
            log.warn("AI decision failed, using fallback: {}", e.getMessage());
            return true; // Fallback to always lookup on error
        }
    }

    /**
     * Assess job relevance using AI
     * Returns relevance score (0-100)
     */
    public int assessJobRelevance(String keywords, Job job) {
        if (!useAI) {
            return 50; // Fallback: neutral score
        }

        try {
            log.debug("Asking LLM to assess relevance for: {}", job.getTitle());
            String response = decisionService.assessJobRelevance(
                    keywords,
                    job.getTitle(),
                    job.getCompany(),
                    truncate(job.getDescription(), 500));

            // Parse "SCORE: 85, REASON: ..." format
            int score = parseScore(response);
            log.debug("LLM relevance score: {} for '{}'", score, job.getTitle());
            return score;
        } catch (Exception e) {
            log.warn("AI relevance assessment failed: {}", e.getMessage());
            return 50; // Fallback score
        }
    }

    /**
     * Enrich job with AI insights
     */
    public void enrichJobWithAI(EnrichedJob enrichedJob, String userSkills) {
        if (!useAI) {
            return;
        }

        try {
            Job job = enrichedJob.getJob();
            String description = truncate(job.getDescription(), 500);

            // Get AI insights
            log.debug("Getting AI insights for: {}", job.getTitle());

            // 1. Job fit explanation
            String fitExplanation = analysisService.explainJobFit(
                    userSkills,
                    job.getTitle(),
                    job.getCompany(),
                    job.getLocation(),
                    description);
            enrichedJob.setAiJobFitExplanation(fitExplanation);

            // 2. Key requirements
            String keyReqs = analysisService.extractKeyRequirements(description);
            enrichedJob.setAiKeyRequirements(keyReqs);

            // 3. Interview prep tips
            String interviewTips = analysisService.suggestInterviewPrep(
                    job.getTitle(),
                    job.getCompany(),
                    description);
            enrichedJob.setAiInterviewTips(interviewTips);

            // 4. Relevance assessment
            String relevanceAssessment = decisionService.assessJobRelevance(
                    userSkills,
                    job.getTitle(),
                    job.getCompany(),
                    description);
            enrichedJob.setAiRelevanceScore(relevanceAssessment);
            enrichedJob.setRelevanceScore(parseScore(relevanceAssessment));

            log.info("AI enrichment completed for: {}", job.getTitle());

        } catch (Exception e) {
            log.error("Failed to enrich job with AI: {}", e.getMessage());
            // Continue without AI insights rather than failing
        }
    }

    /**
     * Generate intelligent email subject using AI
     */
    public String generateEmailSubject(int jobCount, String keywords) {
        if (!useAI) {
            return String.format("Your Daily Job Digest - %d New Jobs", jobCount);
        }

        try {
            String subject = decisionService.generateEmailSubject(jobCount, keywords);
            return subject.replaceAll("\"", "").trim();
        } catch (Exception e) {
            log.warn("AI subject generation failed: {}", e.getMessage());
            return String.format("Your Daily Job Digest - %d New Jobs", jobCount);
        }
    }

    // Helper methods

    private String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }

    private int parseScore(String response) {
        try {
            // Extract number from "SCORE: 85, REASON: ..." format
            if (response.contains("SCORE:")) {
                String scorePart = response.substring(response.indexOf("SCORE:") + 6);
                scorePart = scorePart.split(",")[0].trim();
                return Integer.parseInt(scorePart);
            }
        } catch (Exception e) {
            log.debug("Could not parse score from: {}", response);
        }
        return 50; // Default neutral score
    }
}
