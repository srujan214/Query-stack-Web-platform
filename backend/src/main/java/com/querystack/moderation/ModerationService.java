package com.querystack.moderation;

import com.querystack.answer.AnswerRepository;
import com.querystack.comment.CommentRepository;
import com.querystack.common.Exceptions.ResourceNotFoundException;
import com.querystack.moderation.ModerationDtos.*;
import com.querystack.notification.NotificationService;
import com.querystack.question.QuestionRepository;
import com.querystack.user.User;
import com.querystack.user.UserDtos.UserSummaryDto;
import com.querystack.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ModerationService {

    private final ReportRepository reportRepository;
    private final ModerationActionRepository actionRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final CommentRepository commentRepository;
    private final NotificationService notificationService;

    public ModerationService(ReportRepository reportRepository,
                             ModerationActionRepository actionRepository,
                             UserRepository userRepository,
                             QuestionRepository questionRepository,
                             AnswerRepository answerRepository,
                             CommentRepository commentRepository,
                             NotificationService notificationService) {
        this.reportRepository = reportRepository;
        this.actionRepository = actionRepository;
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.commentRepository = commentRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ReportResponse submitReport(Long reporterId, ReportCreateRequest request) {
        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Report report = Report.builder()
                .reporter(reporter)
                .targetType(request.getTargetType().toUpperCase())
                .targetId(request.getTargetId())
                .reason(request.getReason())
                .details(request.getDetails())
                .status("PENDING")
                .build();

        return mapToReportResponse(reportRepository.save(report));
    }

    @Transactional(readOnly = true)
    public Page<ReportResponse> getReports(String status, Pageable pageable) {
        if (status != null && !status.isBlank()) {
            return reportRepository.findByStatusOrderByCreatedAtDesc(status.toUpperCase(), pageable)
                    .map(this::mapToReportResponse);
        }
        return reportRepository.findAll(pageable).map(this::mapToReportResponse);
    }

    @Transactional
    public ReportResponse resolveReport(Long moderatorId, ModerationActionRequest request) {
        Report report = reportRepository.findById(request.getReportId())
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));

        User moderator = userRepository.findById(moderatorId)
                .orElseThrow(() -> new ResourceNotFoundException("Moderator not found"));

        report.setStatus("RESOLVED");
        report.setModerator(moderator);
        report.setModeratorNotes(request.getNotes());
        reportRepository.save(report);

        ModerationAction action = ModerationAction.builder()
                .moderator(moderator)
                .actionType(request.getActionType())
                .targetType(report.getTargetType())
                .targetId(report.getTargetId())
                .reason(request.getNotes() != null ? request.getNotes() : "Resolved report #" + report.getId())
                .build();
        actionRepository.save(action);

        if ("SUSPEND_USER".equalsIgnoreCase(request.getActionType())) {
            if ("USER".equalsIgnoreCase(report.getTargetType())) {
                userRepository.findById(report.getTargetId()).ifPresent(u -> {
                    u.setIsSuspended(true);
                    userRepository.save(u);
                });
            }
        } else if ("DELETE_CONTENT".equalsIgnoreCase(request.getActionType())) {
            if ("QUESTION".equalsIgnoreCase(report.getTargetType())) {
                questionRepository.deleteById(report.getTargetId());
            } else if ("ANSWER".equalsIgnoreCase(report.getTargetType())) {
                answerRepository.deleteById(report.getTargetId());
            } else if ("COMMENT".equalsIgnoreCase(report.getTargetType())) {
                commentRepository.deleteById(report.getTargetId());
            }
        }

        return mapToReportResponse(report);
    }

    @Transactional(readOnly = true)
    public Page<ModerationActionResponse> getAuditLog(Pageable pageable) {
        return actionRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(a -> ModerationActionResponse.builder()
                        .id(a.getId())
                        .moderator(mapUser(a.getModerator()))
                        .actionType(a.getActionType())
                        .targetType(a.getTargetType())
                        .targetId(a.getTargetId())
                        .reason(a.getReason())
                        .createdAt(a.getCreatedAt())
                        .build());
    }

    public ReportResponse mapToReportResponse(Report r) {
        return ReportResponse.builder()
                .id(r.getId())
                .reporter(mapUser(r.getReporter()))
                .targetType(r.getTargetType())
                .targetId(r.getTargetId())
                .reason(r.getReason())
                .details(r.getDetails())
                .status(r.getStatus())
                .moderator(r.getModerator() != null ? mapUser(r.getModerator()) : null)
                .moderatorNotes(r.getModeratorNotes())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    private UserSummaryDto mapUser(User user) {
        if (user == null) return null;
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
