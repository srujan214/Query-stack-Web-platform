package com.querystack.comment;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByQuestionId(Long questionId, Sort sort);
    List<Comment> findByAnswerId(Long answerId, Sort sort);
    long countByAuthorId(Long authorId);
}
