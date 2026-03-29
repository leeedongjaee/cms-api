package com.malgn.domain.user.repository;

import com.malgn.domain.user.entity.EmailVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface EmailVerificationRepository extends JpaRepository<EmailVerification, Long> {

    Optional<EmailVerification> findTopByEmailAndVerifiedFalseOrderByCreatedAtDesc(String email);

    @Query("SELECT COUNT(e) > 0 FROM EmailVerification e WHERE e.email = :email AND e.verified = true")
    boolean existsVerifiedByEmail(@Param("email") String email);

    @Modifying
    @Query("DELETE FROM EmailVerification e WHERE e.expiresAt < :now")
    void deleteAllExpired(@Param("now") LocalDateTime now);

    @Modifying
    @Query("DELETE FROM EmailVerification e WHERE e.email = :email AND e.verified = false")
    void deleteAllPendingByEmail(@Param("email") String email);
}
