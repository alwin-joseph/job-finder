package com.jobfinder.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "enriched_jobs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrichedJob {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;
    
    private LocalDateTime enrichedAt;
    
    private boolean sentInEmail = false;
    
    // AI-powered insights (powered by LangChain4j + Ollama)
    @Column(length = 1000)
    private String aiRelevanceScore; // "SCORE: 85, REASON: ..."
    
    @Column(length = 2000)
    private String aiJobFitExplanation; // Why this job is a good fit
    
    @Column(length = 500)
    private String aiKeyRequirements; // Extracted key requirements
    
    @Column(length = 1000)
    private String aiInterviewTips; // Interview preparation suggestions
    
    private Integer relevanceScore; // Parsed from aiRelevanceScore (0-100)
}
