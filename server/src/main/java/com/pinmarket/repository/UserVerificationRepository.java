package com.pinmarket.repository;

import com.pinmarket.domain.UserVerification;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserVerificationRepository
        extends JpaRepository<UserVerification, String> {

    @EntityGraph(attributePaths = {"user", "grantedBy"})
    List<UserVerification> findAllByOrderByVerifiedAtDesc();
}
