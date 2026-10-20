package com.querystack.question;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    Optional<Question> findBySlug(String slug);
    boolean existsBySlug(String slug);

    @Query("SELECT q FROM Question q WHERE q.isDraft = false")
    Page<Question> findAllPublished(Pageable pageable);

    @Query("SELECT q FROM Question q JOIN q.tags t WHERE q.isDraft = false AND t.name = :tagName")
    Page<Question> findByTagName(@Param("tagName") String tagName, Pageable pageable);

    @Query("SELECT q FROM Question q WHERE q.isDraft = false AND q.community.slug = :communitySlug")
    Page<Question> findByCommunitySlug(@Param("communitySlug") String communitySlug, Pageable pageable);

    @Query("SELECT q FROM Question q WHERE q.isDraft = false AND q.author.id = :authorId")
    Page<Question> findByAuthorId(@Param("authorId") Long authorId, Pageable pageable);

    @Query("SELECT q FROM Question q WHERE q.isDraft = false AND q.answerCount = 0")
    Page<Question> findUnanswered(Pageable pageable);

    @Query("SELECT q FROM Question q WHERE q.isDraft = false AND (LOWER(q.title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(q.content) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Question> searchQuestions(@Param("query") String query, Pageable pageable);

    @Query("SELECT q FROM Question q WHERE q.isDraft = false AND q.id IN (SELECT b.question.id FROM Bookmark b WHERE b.user.id = :userId)")
    Page<Question> findBookmarkedByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query(value = "SELECT * FROM questions q WHERE q.is_draft = false AND (q.author_id IN (SELECT f.target_id FROM follows f WHERE f.user_id = :userId AND f.target_type = 'USER') OR q.community_id IN (SELECT cm.community_id FROM community_members cm WHERE cm.user_id = :userId))",
           countQuery = "SELECT count(*) FROM questions q WHERE q.is_draft = false AND (q.author_id IN (SELECT f.target_id FROM follows f WHERE f.user_id = :userId AND f.target_type = 'USER') OR q.community_id IN (SELECT cm.community_id FROM community_members cm WHERE cm.user_id = :userId))",
           nativeQuery = true)
    Page<Question> findFollowingFeed(@Param("userId") Long userId, Pageable pageable);

    long countByAuthorId(Long authorId);
    long countByIsDraftFalse();
}
