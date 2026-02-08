package com.jobfinder.repository;

import com.jobfinder.model.EnrichedJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EnrichedJobRepository extends JpaRepository<EnrichedJob, Long> {
    List<EnrichedJob> findBySentInEmailFalse();
}
