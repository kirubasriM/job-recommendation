package com.titu.job_recommendation.repository;

import com.titu.job_recommendation.entity.ResumeDocument;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeDocumentRepository extends JpaRepository<ResumeDocument, Long> {

    Optional<ResumeDocument> findTopByUserIdOrderByUploadedAtDescIdDesc(Long userId);
}
