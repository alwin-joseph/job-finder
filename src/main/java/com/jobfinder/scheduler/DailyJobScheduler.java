package com.jobfinder.scheduler;

import com.jobfinder.agents.CoordinatorAgent;
import com.jobfinder.model.UserPreference;
import com.jobfinder.repository.UserPreferenceRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class DailyJobScheduler {
    
    @Autowired
    private CoordinatorAgent coordinatorAgent;
    
    @Autowired
    private UserPreferenceRepository preferenceRepository;
    
    @Value("${scheduler.enabled:true}")
    private boolean schedulerEnabled;
    
    /**
     * Run daily at 8:00 AM
     */
    @Scheduled(cron = "${scheduler.cron:0 0 8 * * ?}")
    public void runDailyJobSearch() {
        if (!schedulerEnabled) {
            log.debug("Scheduler is disabled");
            return;
        }
        
        log.info("====================================================");
        log.info("DAILY JOB SEARCH SCHEDULER TRIGGERED");
        log.info("====================================================");
        
        List<UserPreference> activeUsers = preferenceRepository.findByActiveTrue();
        log.info("Found {} active users", activeUsers.size());
        
        for (UserPreference user : activeUsers) {
            try {
                log.info("Processing user: {}", user.getEmail());
                coordinatorAgent.executeDailyJobSearch(user);
                
            } catch (Exception e) {
                log.error("Failed to process user: {}", user.getEmail(), e);
            }
        }
        
        log.info("====================================================");
        log.info("DAILY JOB SEARCH SCHEDULER COMPLETED");
        log.info("====================================================");
    }
    
    /**
     * Manual trigger for testing
     */
    public void triggerManualRun(String userEmail) {
        log.info("Manual trigger for user: {}", userEmail);
        
        UserPreference user = preferenceRepository.findByEmail(userEmail)
            .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));
        
        coordinatorAgent.executeDailyJobSearch(user);
    }
}
