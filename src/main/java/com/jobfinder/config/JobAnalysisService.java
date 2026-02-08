package com.jobfinder.config;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**
 * AI-powered job analysis service
 * Uses Claude to provide intelligent insights about jobs
 */
public interface JobAnalysisService {
    
    /**
     * Analyze why a job might be a good fit
     */
    @SystemMessage("You are a career advisor helping people understand job opportunities.")
    @UserMessage("""
        Analyze this job posting and explain in 2-3 sentences why it might be a good fit 
        for someone with skills in: {{userSkills}}
        
        Job Title: {{title}}
        Company: {{company}}
        Location: {{location}}
        Description: {{description}}
        
        Be specific and focus on matching skills and career growth.
        """)
    String explainJobFit(
        @V("userSkills") String userSkills,
        @V("title") String title,
        @V("company") String company,
        @V("location") String location,
        @V("description") String description
    );
    
    /**
     * Extract key requirements from job description
     */
    @SystemMessage("You are an expert at analyzing job descriptions.")
    @UserMessage("""
        Extract the top 3 key requirements or skills from this job description:
        {{description}}
        
        Return as a comma-separated list. Be concise.
        """)
    String extractKeyRequirements(@V("description") String description);
    
    /**
     * Suggest interview preparation tips
     */
    @SystemMessage("You are an interview preparation coach.")
    @UserMessage("""
        Given this job posting, suggest 2 key things to prepare for an interview:
        
        Title: {{title}}
        Company: {{company}}
        Description: {{description}}
        
        Be specific and actionable. Keep it brief (2-3 lines max).
        """)
    String suggestInterviewPrep(
        @V("title") String title,
        @V("company") String company,
        @V("description") String description
    );
}
