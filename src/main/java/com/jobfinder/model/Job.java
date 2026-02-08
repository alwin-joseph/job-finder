package com.jobfinder.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Job {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String externalId; // Adzuna job ID for deduplication
    
    @Column(nullable = false)
    private String title;
    
    @Column(nullable = false)
    private String company;
    
    @Column(length = 5000)
    private String description;
    
    private String location;
    
    @Column(nullable = false)
    private String url;
    
    private String salaryMin;
    private String salaryMax;
    private String currency;
    
    private LocalDate postedDate;
    
    @Column(nullable = false)
    private LocalDateTime fetchedAt;
    
    private String contractType; // full_time, part_time, contract
    private String category;
    
    @Column(nullable = false)
    private boolean processed = false;
}
