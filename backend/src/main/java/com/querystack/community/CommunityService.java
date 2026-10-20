package com.querystack.community;

import com.querystack.common.Exceptions.BadRequestException;
import com.querystack.common.Exceptions.DuplicateResourceException;
import com.querystack.common.Exceptions.ResourceNotFoundException;
import com.querystack.community.CommunityDtos.CommunityCreateRequest;
import com.querystack.community.CommunityDtos.CommunityResponse;
import com.querystack.user.User;
import com.querystack.user.UserDtos.UserSummaryDto;
import com.querystack.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CommunityService {

    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository memberRepository;
    private final UserRepository userRepository;

    public CommunityService(CommunityRepository communityRepository,
                            CommunityMemberRepository memberRepository,
                            UserRepository userRepository) {
        this.communityRepository = communityRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<CommunityResponse> getRecommendedCommunities(Long currentUserId, int limit) {
        return communityRepository.findTopCommunities(PageRequest.of(0, limit))
                .stream()
                .map(comm -> mapToDto(comm, currentUserId))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<CommunityResponse> getAllCommunities(Long currentUserId, Pageable pageable) {
        return communityRepository.findAll(pageable)
                .map(comm -> mapToDto(comm, currentUserId));
    }

    @Transactional(readOnly = true)
    public CommunityResponse getCommunityBySlug(String slug, Long currentUserId) {
        Community community = communityRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Community not found with slug: " + slug));
        return mapToDto(community, currentUserId);
    }

    @Transactional
    public CommunityResponse createCommunity(Long userId, CommunityCreateRequest request) {
        String slug = request.getSlug().toLowerCase().trim().replaceAll("[^a-z0-9-]", "");
        if (communityRepository.existsBySlug(slug)) {
            throw new DuplicateResourceException("Community slug '" + slug + "' is already in use");
        }

        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Community community = Community.builder()
                .name(request.getName().trim())
                .slug(slug)
                .description(request.getDescription())
                .iconUrl(request.getIconUrl() != null ? request.getIconUrl() : "https://api.dicebear.com/7.x/identicon/svg?seed=" + slug)
                .bannerUrl(request.getBannerUrl())
                .rules(request.getRules())
                .creator(creator)
                .memberCount(1)
                .questionCount(0)
                .build();

        Community saved = communityRepository.save(community);

        CommunityMember member = CommunityMember.builder()
                .community(saved)
                .user(creator)
                .role("ADMIN")
                .build();
        memberRepository.save(member);

        return mapToDto(saved, userId);
    }

    @Transactional
    public void joinCommunity(Long userId, Long communityId) {
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new ResourceNotFoundException("Community not found"));

        if (memberRepository.existsByCommunityIdAndUserId(communityId, userId)) {
            throw new BadRequestException("You are already a member of this community");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        CommunityMember member = CommunityMember.builder()
                .community(community)
                .user(user)
                .role("MEMBER")
                .build();
        memberRepository.save(member);

        community.setMemberCount(community.getMemberCount() + 1);
        communityRepository.save(community);
    }

    @Transactional
    public void leaveCommunity(Long userId, Long communityId) {
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new ResourceNotFoundException("Community not found"));

        if (!memberRepository.existsByCommunityIdAndUserId(communityId, userId)) {
            throw new BadRequestException("You are not a member of this community");
        }

        memberRepository.deleteByCommunityIdAndUserId(communityId, userId);
        community.setMemberCount(Math.max(0, community.getMemberCount() - 1));
        communityRepository.save(community);
    }

    public CommunityResponse mapToDto(Community community, Long currentUserId) {
        boolean isMember = false;
        String userRole = null;

        if (currentUserId != null) {
            Optional<CommunityMember> membership = memberRepository.findByCommunityIdAndUserId(community.getId(), currentUserId);
            if (membership.isPresent()) {
                isMember = true;
                userRole = membership.get().getRole();
            }
        }

        UserSummaryDto creatorDto = UserSummaryDto.builder()
                .id(community.getCreator().getId())
                .username(community.getCreator().getUsername())
                .fullName(community.getCreator().getFullName())
                .avatarUrl(community.getCreator().getAvatarUrl())
                .reputation(community.getCreator().getReputation())
                .level(community.getCreator().getLevel())
                .role(community.getCreator().getRole())
                .build();

        return CommunityResponse.builder()
                .id(community.getId())
                .slug(community.getSlug())
                .name(community.getName())
                .description(community.getDescription())
                .iconUrl(community.getIconUrl())
                .bannerUrl(community.getBannerUrl())
                .rules(community.getRules())
                .memberCount(community.getMemberCount())
                .questionCount(community.getQuestionCount())
                .creator(creatorDto)
                .isMember(isMember)
                .userRole(userRole)
                .createdAt(community.getCreatedAt())
                .build();
    }
}
