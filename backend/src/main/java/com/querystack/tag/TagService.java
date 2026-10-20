package com.querystack.tag;

import com.querystack.common.Exceptions.DuplicateResourceException;
import com.querystack.common.Exceptions.ResourceNotFoundException;
import com.querystack.tag.TagDtos.TagResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Transactional(readOnly = true)
    public List<TagResponse> getTrendingTags(int limit) {
        return tagRepository.findTrendingTags(PageRequest.of(0, limit))
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<TagResponse> getAllTags(Pageable pageable) {
        return tagRepository.findAll(pageable).map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public Page<TagResponse> searchTags(String query, Pageable pageable) {
        return tagRepository.searchTags(query, pageable).map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public TagResponse getTagByName(String name) {
        Tag tag = tagRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found: " + name));
        return mapToDto(tag);
    }

    @Transactional
    public TagResponse createTag(TagDtos.TagCreateRequest request) {
        String cleanName = request.getName().toLowerCase().trim().replaceAll("[^a-z0-9-]", "");
        if (tagRepository.findByName(cleanName).isPresent()) {
            throw new DuplicateResourceException("Tag already exists: " + cleanName);
        }
        Tag tag = Tag.builder()
                .name(cleanName)
                .description(request.getDescription())
                .questionCount(0)
                .build();
        return mapToDto(tagRepository.save(tag));
    }

    public TagResponse mapToDto(Tag tag) {
        return TagResponse.builder()
                .id(tag.getId())
                .name(tag.getName())
                .description(tag.getDescription())
                .questionCount(tag.getQuestionCount())
                .build();
    }
}
