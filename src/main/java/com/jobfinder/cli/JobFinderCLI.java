package com.jobfinder.cli;

import com.jobfinder.model.UserPreference;
import com.jobfinder.repository.EnrichedJobRepository;
import com.jobfinder.repository.UserPreferenceRepository;
import com.jobfinder.scheduler.DailyJobScheduler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Scanner;

@Component
@Slf4j
public class JobFinderCLI implements CommandLineRunner {
    
    @Autowired
    private UserPreferenceRepository preferenceRepository;
    
    @Autowired
    private EnrichedJobRepository enrichedJobRepository;
    
    @Autowired
    private DailyJobScheduler scheduler;
    
    @Override
    public void run(String... args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("    JOB FINDER MULTI-AGENT SYSTEM");
        System.out.println("=".repeat(60) + "\n");
        
        while (true) {
            printMenu();
            System.out.print("Enter choice: ");
            
            String choice = scanner.nextLine().trim();
            
            try {
                switch (choice) {
                    case "1" -> createUserPreference(scanner);
                    case "2" -> listUserPreferences();
                    case "3" -> runJobSearchNow(scanner);
                    case "4" -> viewRecentJobs();
                    case "5" -> toggleScheduler();
                    case "6" -> {
                        System.out.println("\nGoodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } catch (Exception e) {
                log.error("Error processing command", e);
                System.out.println("Error: " + e.getMessage());
            }
            
            System.out.println();
        }
    }
    
    private void printMenu() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("MENU:");
        System.out.println("1. Create User Preference");
        System.out.println("2. List User Preferences");
        System.out.println("3. Run Job Search Now");
        System.out.println("4. View Recent Jobs");
        System.out.println("5. Toggle Scheduler");
        System.out.println("6. Exit");
        System.out.println("-".repeat(60));
    }
    
    private void createUserPreference(Scanner scanner) {
        System.out.println("\n--- Create User Preference ---");
        
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        
        if (preferenceRepository.findByEmail(email).isPresent()) {
            System.out.println("User with this email already exists!");
            return;
        }
        
        System.out.print("Keywords (comma-separated, e.g., 'java,spring,microservices'): ");
        String keywords = scanner.nextLine().trim();
        
        System.out.print("Preferred Job Location (e.g., 'Bangalore'): ");
        String location = scanner.nextLine().trim();
        
        System.out.print("Country Code (e.g., 'in' for India, 'us' for USA): ");
        String country = scanner.nextLine().trim().toLowerCase();
        
        UserPreference preference = UserPreference.builder()
            .email(email)
            .keywords(keywords)
            .location(location)
            .country(country)
            .active(true)
            .createdAt(LocalDateTime.now())
            .build();
        
        preferenceRepository.save(preference);
        
        System.out.println("\n✓ User preference created successfully!");
        System.out.println("You will receive daily job emails at: " + email);
    }
    
    private void listUserPreferences() {
        System.out.println("\n--- User Preferences ---");
        
        var users = preferenceRepository.findAll();
        
        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }
        
        for (UserPreference user : users) {
            System.out.println("\nEmail: " + user.getEmail());
            System.out.println("Keywords: " + user.getKeywords());
            System.out.println("Location: " + user.getLocation() + " (" + user.getCountry() + ")");
            System.out.println("Active: " + (user.isActive() ? "Yes" : "No"));
            System.out.println("Last Run: " + (user.getLastRunAt() != null ? 
                user.getLastRunAt() : "Never"));
            System.out.println("-".repeat(40));
        }
    }
    
    private void runJobSearchNow(Scanner scanner) {
        System.out.println("\n--- Run Job Search Now ---");
        
        var users = preferenceRepository.findByActiveTrue();
        
        if (users.isEmpty()) {
            System.out.println("No active users found. Create a user preference first.");
            return;
        }
        
        System.out.println("Active users:");
        for (int i = 0; i < users.size(); i++) {
            System.out.println((i + 1) + ". " + users.get(i).getEmail());
        }
        
        System.out.print("Select user (number): ");
        int choice = Integer.parseInt(scanner.nextLine().trim());
        
        if (choice < 1 || choice > users.size()) {
            System.out.println("Invalid choice.");
            return;
        }
        
        UserPreference user = users.get(choice - 1);
        
        System.out.println("\nStarting job search for: " + user.getEmail());
        System.out.println("This may take a few minutes...\n");
        
        scheduler.triggerManualRun(user.getEmail());
        
        System.out.println("\n✓ Job search completed!");
    }
    
    private void viewRecentJobs() {
        System.out.println("\n--- Recent Jobs ---");
        
        var jobs = enrichedJobRepository.findAll();
        
        if (jobs.isEmpty()) {
            System.out.println("No jobs found. Run a job search first.");
            return;
        }
        
        jobs.stream()
            .sorted((a, b) -> b.getEnrichedAt().compareTo(a.getEnrichedAt()))
            .limit(10)
            .forEach(job -> {
                System.out.println("\nTitle: " + job.getJob().getTitle());
                System.out.println("Company: " + job.getJob().getCompany());
                System.out.println("Location: " + job.getJob().getLocation());
                if (job.getRelevanceScore() != null) {
                    System.out.println("AI Relevance: " + job.getRelevanceScore() + "%");
                }
                System.out.println("URL: " + job.getJob().getUrl());
                System.out.println("-".repeat(40));
            });
    }
    
    private void toggleScheduler() {
        System.out.println("\nScheduler control is managed via application.yml");
        System.out.println("Set 'scheduler.enabled: false' to disable daily runs");
    }
}
