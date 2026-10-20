package com.querystack.reputation;

import com.querystack.common.Exceptions.ResourceNotFoundException;
import com.querystack.notification.NotificationService;
import com.querystack.reputation.ReputationDtos.BadgeItemDto;
import com.querystack.reputation.ReputationDtos.GamificationProgressDto;
import com.querystack.reputation.ReputationDtos.ReputationTransactionDto;
import com.querystack.user.User;
import com.querystack.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReputationService {

    private final UserRepository userRepository;
    private final ReputationTransactionRepository transactionRepository;
    private final BadgeRepository badgeRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final NotificationService notificationService;

    public ReputationService(UserRepository userRepository,
                             ReputationTransactionRepository transactionRepository,
                             BadgeRepository badgeRepository,
                             UserBadgeRepository userBadgeRepository,
                             NotificationService notificationService) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.badgeRepository = badgeRepository;
        this.userBadgeRepository = userBadgeRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public void addReputation(Long userId, int amount, String reason, Long sourceId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;

        int newRep = Math.max(0, user.getReputation() + amount);
        user.setReputation(newRep);

        if (amount > 0) {
            int newXp = user.getXp() + (amount * 2);
            user.setXp(newXp);

            int newLevel = (newXp / 100) + 1;
            if (newLevel > user.getLevel()) {
                user.setLevel(newLevel);
                notificationService.sendNotification(
                        userId,
                        null,
                        "LEVEL_UP",
                        "Level Up!",
                        "Congratulations! You reached Level " + newLevel + " (" + getLevelTitle(newLevel) + ").",
                        "/profile/" + user.getUsername()
                );
            }
        }

        userRepository.save(user);

        ReputationTransaction tx = ReputationTransaction.builder()
                .user(user)
                .amount(amount)
                .reason(reason)
                .sourceId(sourceId)
                .build();
        transactionRepository.save(tx);

        checkAndAwardBadges(user);
    }

    @Transactional
    public void checkAndAwardBadges(User user) {
        if (user.getReputation() >= 1000) {
            awardBadgeIfNotPresent(user, "top-contributor");
        }
    }

    @Transactional
    public void awardBadgeIfNotPresent(User user, String badgeSlug) {
        badgeRepository.findBySlug(badgeSlug).ifPresent(badge -> {
            if (!userBadgeRepository.existsByUserIdAndBadgeId(user.getId(), badge.getId())) {
                UserBadge ub = UserBadge.builder()
                        .user(user)
                        .badge(badge)
                        .build();
                userBadgeRepository.save(ub);

                user.setXp(user.getXp() + badge.getXpReward());
                userRepository.save(user);

                notificationService.sendNotification(
                        user.getId(),
                        null,
                        "BADGE_EARNED",
                        "New Badge Earned: " + badge.getName(),
                        "You earned the '" + badge.getName() + "' badge: " + badge.getDescription(),
                        "/profile/" + user.getUsername()
                );
            }
        });
    }

    @Transactional(readOnly = true)
    public GamificationProgressDto getGamificationProgress(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        int level = user.getLevel();
        int currentXp = user.getXp();
        int levelFloorXp = (level - 1) * 100;
        int nextLevelXp = level * 100;
        int xpInCurrentLevel = currentXp - levelFloorXp;
        int xpNeededForNextLevel = 100;
        double progress = Math.min(100.0, Math.max(0.0, (xpInCurrentLevel * 100.0) / xpNeededForNextLevel));

        List<BadgeItemDto> badges = userBadgeRepository.findByUserId(userId).stream()
                .map(ub -> BadgeItemDto.builder()
                        .id(ub.getBadge().getId())
                        .name(ub.getBadge().getName())
                        .slug(ub.getBadge().getSlug())
                        .description(ub.getBadge().getDescription())
                        .icon(ub.getBadge().getIcon())
                        .category(ub.getBadge().getCategory())
                        .awardedAt(ub.getAwardedAt())
                        .build())
                .collect(Collectors.toList());

        return GamificationProgressDto.builder()
                .level(level)
                .levelTitle(getLevelTitle(level))
                .currentXp(currentXp)
                .nextLevelXp(nextLevelXp)
                .xpInCurrentLevel(xpInCurrentLevel)
                .xpNeededForNextLevel(xpNeededForNextLevel)
                .progressPercent(progress)
                .reputation(user.getReputation())
                .streakDays(user.getStreakCount())
                .badges(badges)
                .build();
    }

    @Transactional(readOnly = true)
    public Page<ReputationTransactionDto> getReputationLedger(Long userId, Pageable pageable) {
        return transactionRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(tx -> ReputationTransactionDto.builder()
                        .id(tx.getId())
                        .amount(tx.getAmount())
                        .reason(tx.getReason())
                        .createdAt(tx.getCreatedAt())
                        .build());
    }

    public static String getLevelTitle(int level) {
        if (level >= 30) return "Grandmaster Architect";
        if (level >= 25) return "Principal Engineer";
        if (level >= 20) return "Lead Hacker";
        if (level >= 15) return "Senior Developer";
        if (level >= 10) return "Tech Explorer";
        if (level >= 5) return "Code Crafter";
        return "Apprentice Coder";
    }
}
