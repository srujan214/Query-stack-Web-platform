package com.querystack.user;

import com.querystack.common.Exceptions.ResourceNotFoundException;
import com.querystack.user.UserDtos.LeaderboardUserDto;
import com.querystack.user.UserDtos.UserProfileResponse;
import com.querystack.user.UserDtos.UserSummaryDto;
import com.querystack.user.UserDtos.UserUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .bio(user.getBio())
                .reputation(user.getReputation())
                .xp(user.getXp())
                .level(user.getLevel())
                .role(user.getRole())
                .emailVerified(user.getEmailVerified())
                .streakCount(user.getStreakCount())
                .createdAt(user.getCreatedAt())
                .questionCount(0)
                .answerCount(0)
                .badgeCount(0)
                .badges(new ArrayList<>())
                .build();
    }

    @Transactional(readOnly = true)
    public UserSummaryDto getUserSummary(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToSummary(user);
    }

    @Transactional
    public UserSummaryDto updateProfile(Long userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio().trim());
        }
        if (request.getAvatarUrl() != null && !request.getAvatarUrl().isBlank()) {
            user.setAvatarUrl(request.getAvatarUrl().trim());
        }

        userRepository.save(user);
        return mapToSummary(user);
    }

    @Transactional(readOnly = true)
    public List<LeaderboardUserDto> getTopContributors(int limit) {
        List<User> topUsers = userRepository.findTopContributors(PageRequest.of(0, limit));
        List<LeaderboardUserDto> results = new ArrayList<>();
        int rank = 1;
        for (User user : topUsers) {
            String badge = "Top Contributor";
            if (rank == 1) badge = "★ Top 1%";
            else if (rank <= 3) badge = "★ Top 3%";
            else if (rank <= 5) badge = "★ Top 5%";
            else if (rank <= 10) badge = "★ Top 10%";

            results.add(LeaderboardUserDto.builder()
                    .rank(rank++)
                    .id(user.getId())
                    .username(user.getUsername())
                    .fullName(user.getFullName())
                    .avatarUrl(user.getAvatarUrl())
                    .reputation(user.getReputation())
                    .xp(user.getXp())
                    .level(user.getLevel())
                    .topBadge(badge)
                    .build());
        }
        return results;
    }

    @Transactional(readOnly = true)
    public Page<UserSummaryDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::mapToSummary);
    }

    @Transactional(readOnly = true)
    public Page<UserSummaryDto> searchUsers(String query, Pageable pageable) {
        return userRepository.searchUsers(query, pageable).map(this::mapToSummary);
    }

    public UserSummaryDto mapToSummary(User user) {
        return UserSummaryDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .reputation(user.getReputation())
                .level(user.getLevel())
                .role(user.getRole())
                .build();
    }
}
