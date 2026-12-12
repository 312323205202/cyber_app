package com.timecapsule.repository;

import com.timecapsule.model.Capsule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Spring Data writes the SQL for these methods from their names.
// Both methods filter by user id, so a user only ever gets their own capsules.
public interface CapsuleRepository extends JpaRepository<Capsule, Long> {

    List<Capsule> findByUserIdOrderByUnlockAtAsc(Long userId);

    // Returns null when the capsule does not exist or belongs to someone else.
    Capsule findByIdAndUserId(Long id, Long userId);
}
