package com.querystack.bookmark;

import com.querystack.common.Exceptions.ResourceNotFoundException;
import com.querystack.question.Question;
import com.querystack.question.QuestionRepository;
import com.querystack.user.User;
import com.querystack.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;

    public BookmarkService(BookmarkRepository bookmarkRepository,
                           QuestionRepository questionRepository,
                           UserRepository userRepository) {
        this.bookmarkRepository = bookmarkRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public boolean toggleBookmark(Long userId, Long questionId) {
        Optional<Bookmark> existing = bookmarkRepository.findByUserIdAndQuestionId(userId, questionId);
        if (existing.isPresent()) {
            bookmarkRepository.delete(existing.get());
            return false;
        } else {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            Question question = questionRepository.findById(questionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

            Bookmark bookmark = Bookmark.builder()
                    .user(user)
                    .question(question)
                    .build();
            bookmarkRepository.save(bookmark);
            return true;
        }
    }

    @Transactional(readOnly = true)
    public boolean isBookmarked(Long userId, Long questionId) {
        return bookmarkRepository.existsByUserIdAndQuestionId(userId, questionId);
    }
}
