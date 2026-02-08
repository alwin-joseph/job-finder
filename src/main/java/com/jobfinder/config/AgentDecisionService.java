package com.jobfinder.config;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**
 * AI-powered decision making service for agents
 * LangChain4j will automatically implement this interface using LLM
 */
public interface AgentDecisionService {

    /**
     * Determine if a company name should be looked up based on context
     */
    @SystemMessage("You are an intelligent agent assistant helping with job search automation.")
    @UserMessage("""
            Should I look up the headquarters location for company "{{companyName}}"?
            Consider if it's a well-known company or if the name seems legitimate.
            Respond with only: YES or NO
            """)
    String shouldLookupCompany(@V("companyName") String companyName);

    /**
     * Assess if a job is worth including based on description
     */
    @SystemMessage("You are a job relevance analyst.")
    @UserMessage("""
            Given this job posting, is it relevant for someone with keywords: {{keywords}}?

            Job Title: {{title}}
            Company: {{company}}
            Description: {{description}}

            Respond with a relevance score from 0-100 and a brief reason.
            Format: SCORE: X, REASON: brief explanation
            """)
    String assessJobRelevance(
            @V("keywords") String keywords,
            @V("title") String title,
            @V("company") String company,
            @V("description") String description);

    /**
     * Generate a personalized email subject line
     */
    @SystemMessage("You are an email subject line expert.")
    @UserMessage("""
            Generate a compelling subject line for a job digest email with {{count}} jobs.
            The jobs are related to: {{keywords}}
            Make it professional but engaging. Max 60 characters.
            Return only the subject line, no quotes.
            """)
    String generateEmailSubject(
            @V("count") int jobCount,
            @V("keywords") String keywords);
}
