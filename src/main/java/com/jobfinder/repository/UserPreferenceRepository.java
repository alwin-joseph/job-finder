package com.jobfinder.repository;

import com.jobfinder.model.UserPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserPreferenceRepository extends JpaRepository<UserPreference, Long> {
    List<UserPreference> findByActiveTrue();
    Optional<UserPreference> findByEmail(String email);
}
