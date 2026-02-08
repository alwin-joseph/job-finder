package com.jobfinder.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_preferences")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPreference {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String keywords; // comma-separated: "java,spring,microservices"
    
    @Column(nullable = false)
    private String location; // e.g., "Bangalore"
    
    @Column(nullable = false)
    private String country; // e.g., "in" for India
    
    @Column(nullable = false)
    private boolean active = true;
    
    private LocalDateTime createdAt;
    private LocalDateTime lastRunAt;
}
