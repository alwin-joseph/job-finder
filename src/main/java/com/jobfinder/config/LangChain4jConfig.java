package com.jobfinder.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class LangChain4jConfig {
    
    @Value("${langchain4j.ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;
    
    @Value("${langchain4j.ollama.chat-model.model-name:llama3.2}")
    private String modelName;
    
    @Value("${langchain4j.ollama.chat-model.temperature:0.7}")
    private Double temperature;
    
    @Value("${langchain4j.ollama.chat-model.timeout:60s}")
    private Duration timeout;
    
    /**
     * Ollama Chat Model - FREE Local LLM
     * No API keys needed! Runs on your computer.
     */
    @Bean
    public ChatLanguageModel chatLanguageModel() {
        return OllamaChatModel.builder()
            .baseUrl(ollamaBaseUrl)
            .modelName(modelName)
            .temperature(temperature)
            .timeout(timeout)
            .build();
    }
    
    /**
     * Agent Decision Service - Uses Ollama (free local AI)
     */
    @Bean
    public AgentDecisionService agentDecisionService(ChatLanguageModel chatModel) {
        return AiServices.create(AgentDecisionService.class, chatModel);
    }
    
    /**
     * Job Analysis Service - Uses Ollama (free local AI)
     */
    @Bean
    public JobAnalysisService jobAnalysisService(ChatLanguageModel chatModel) {
        return AiServices.create(JobAnalysisService.class, chatModel);
    }
}
