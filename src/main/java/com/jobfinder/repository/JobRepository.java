package com.jobfinder.repository;

import com.jobfinder.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    Optional<Job> findByExternalId(String externalId);
    List<Job> findByProcessedFalse();
    List<Job> findByFetchedAtAfter(LocalDateTime dateTime);
}
