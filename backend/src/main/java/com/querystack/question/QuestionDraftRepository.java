package com.querystack.question;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QuestionDraftRepository extends JpaRepository<QuestionDraft, Long> {
    Optional<QuestionDraft> findByUserId(Long userId);
    void deleteByUserId(Long userId);
}
