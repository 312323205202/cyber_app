package com.timecapsule.repository;

import com.timecapsule.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data writes the SQL for these methods from their names.
public interface UserRepository extends JpaRepository<User, Long> {

    // Returns null when no user has this email.
    User findByEmail(String email);

    boolean existsByEmail(String email);
}
