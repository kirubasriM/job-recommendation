package com.titu.job_recommendation.repository;

import com.titu.job_recommendation.entity.UserSession;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    @Query("SELECT s FROM UserSession s JOIN FETCH s.user WHERE s.tokenHash = :tokenHash")
    Optional<UserSession> findActiveSessionWithUser(@Param("tokenHash") String tokenHash);
}
