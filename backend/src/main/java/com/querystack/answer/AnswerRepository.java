package com.querystack.answer;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {
    List<Answer> findByQuestionId(Long questionId, Sort sort);

    @Query("SELECT a FROM Answer a WHERE a.question.id = :questionId ORDER BY a.isAccepted DESC, a.voteCount DESC, a.createdAt ASC")
    List<Answer> findAnswersForQuestion(@Param("questionId") Long questionId);

    long countByAuthorId(Long authorId);
    long count();
}
