package com.cms.service;

import com.cms.model.*;
import com.cms.repository.*;
import com.cms.util.ContentStatus;
import com.cms.util.SlugGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class ContentService {

    private final ContentRepository contentRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final ContentVersionRepository versionRepository;
    private final SeoMetadataRepository seoRepository;

    public ContentService(ContentRepository contentRepository,
                          CategoryRepository categoryRepository,
                          TagRepository tagRepository,
                          ContentVersionRepository versionRepository,
                          SeoMetadataRepository seoRepository) {
        this.contentRepository = contentRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.versionRepository = versionRepository;
        this.seoRepository = seoRepository;
    }

    public Page<Content> findAll(int page, int size) {
        return contentRepository.findAll(PageRequest.of(page, size, Sort.by("updatedAt").descending()));
    }

    public Page<Content> findByStatus(ContentStatus status, int page, int size) {
        return contentRepository.findByStatus(status, PageRequest.of(page, size, Sort.by("updatedAt").descending()));
    }

    public Page<Content> findByAuthor(User author, int page, int size) {
        return contentRepository.findByAuthor(author, PageRequest.of(page, size, Sort.by("updatedAt").descending()));
    }

    public Page<Content> search(String query, int page, int size) {
        return contentRepository.search(query, PageRequest.of(page, size));
    }

    public Optional<Content> findById(Long id) {
        return contentRepository.findById(id);
    }

    public Optional<Content> findBySlug(String slug) {
        return contentRepository.findBySlug(slug);
    }

    public long countByStatus(ContentStatus status) {
        return contentRepository.countByStatus(status);
    }

    public long countAll() {
        return contentRepository.count();
    }

    @Transactional
    public Content create(Content content, Long categoryId, List<Long> tagIds, User author) {
        content.setAuthor(author);
        content.setSlug(uniqueSlug(SlugGenerator.toSlug(content.getTitle())));
        content.setStatus(ContentStatus.DRAFT);

        if (categoryId != null) {
            categoryRepository.findById(categoryId).ifPresent(content::setCategory);
        }

        if (tagIds != null && !tagIds.isEmpty()) {
            Set<Tag> tags = new HashSet<>();
            for (Long tid : tagIds) {
                tagRepository.findById(tid).ifPresent(tags::add);
            }
            content.setTags(tags);
        }

        Content saved = contentRepository.save(content);
        saveVersion(saved, author);
        return saved;
    }

    @Transactional
    public Content update(Long id, Content updated, Long categoryId, List<Long> tagIds, User editor) {
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Content not found"));

        content.setTitle(updated.getTitle());
        content.setContent(updated.getContent());
        content.setExcerpt(updated.getExcerpt());
        content.setFeaturedImage(updated.getFeaturedImage());

        if (categoryId != null) {
            categoryRepository.findById(categoryId).ifPresent(content::setCategory);
        } else {
            content.setCategory(null);
        }

        Set<Tag> tags = new HashSet<>();
        if (tagIds != null) {
            for (Long tid : tagIds) {
                tagRepository.findById(tid).ifPresent(tags::add);
            }
        }
        content.setTags(tags);

        Content saved = contentRepository.save(content);
        saveVersion(saved, editor);
        return saved;
    }

    @Transactional
    public Content changeStatus(Long id, ContentStatus newStatus, User actor) {
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Content not found"));

        ContentStatus current = content.getStatus();
        // Simple workflow rules
        if (newStatus == ContentStatus.PENDING && current != ContentStatus.DRAFT && current != ContentStatus.PENDING) {
            throw new IllegalStateException("Only Draft can be submitted for review");
        }
        if (newStatus == ContentStatus.PUBLISHED && current != ContentStatus.PENDING && current != ContentStatus.SCHEDULED) {
            // Allow Admin/Editor to publish from Pending
        }
        if (newStatus == ContentStatus.PUBLISHED) {
            content.setPublishedAt(LocalDateTime.now());
        }
        content.setStatus(newStatus);
        return contentRepository.save(content);
    }

    @Transactional
    public Content schedule(Long id, LocalDateTime scheduledAt) {
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Content not found"));
        content.setStatus(ContentStatus.SCHEDULED);
        content.setScheduledAt(scheduledAt);
        return contentRepository.save(content);
    }

    @Transactional
    public void delete(Long id) {
        contentRepository.deleteById(id);
    }

    private void saveVersion(Content content, User user) {
        long count = versionRepository.countByContent(content);
        ContentVersion version = new ContentVersion();
        version.setContent(content);
        version.setVersion((int) count + 1);
        version.setTitle(content.getTitle());
        version.setContentBody(content.getContent());
        version.setCreatedBy(user);
        versionRepository.save(version);
    }

    private String uniqueSlug(String base) {
        String slug = base;
        int i = 1;
        while (contentRepository.findBySlug(slug).isPresent()) {
            slug = base + "-" + i++;
        }
        return slug;
    }

    public List<ContentVersion> getVersions(Long contentId) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new IllegalArgumentException("Content not found"));
        return versionRepository.findByContentOrderByVersionDesc(content);
    }
}
