package com.jobfinder.service;

import com.jobfinder.model.EnrichedJob;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Slf4j
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private TemplateEngine templateEngine;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    public void sendJobDigest(String recipientEmail, List<EnrichedJob> jobs) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(recipientEmail);
            helper.setSubject("Your Daily Job Digest - " + 
                LocalDate.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
            
            String htmlContent = buildEmailContent(jobs);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Email sent successfully to {}", recipientEmail);
            
        } catch (MessagingException e) {
            log.error("Failed to send email to {}", recipientEmail, e);
            throw new RuntimeException("Email sending failed", e);
        }
    }
    
    private String buildEmailContent(List<EnrichedJob> jobs) {
        Context context = new Context();
        context.setVariable("jobs", jobs);
        context.setVariable("date", LocalDate.now());
        context.setVariable("totalJobs", jobs.size());
        
        return templateEngine.process("job-digest", context);
    }
}
