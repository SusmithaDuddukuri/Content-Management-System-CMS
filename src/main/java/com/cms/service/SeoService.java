package com.cms.service;

import com.cms.model.Content;
import com.cms.model.SeoMetadata;
import com.cms.repository.ContentRepository;
import com.cms.repository.SeoMetadataRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SeoService {

    private final SeoMetadataRepository seoMetadataRepository;
    private final ContentRepository contentRepository;

    public SeoService(SeoMetadataRepository seoMetadataRepository, ContentRepository contentRepository) {
        this.seoMetadataRepository = seoMetadataRepository;
        this.contentRepository = contentRepository;
    }

    public List<SeoMetadata> findAll() {
        return seoMetadataRepository.findAll();
    }

    public Optional<SeoMetadata> findById(Long id) {
        return seoMetadataRepository.findById(id);
    }

    public Optional<SeoMetadata> findByContentId(Long contentId) {
        return contentRepository.findById(contentId)
                .flatMap(seoMetadataRepository::findByContent);
    }

    @Transactional
    public SeoMetadata saveOrUpdate(Long contentId, String metaTitle, String metaDescription,
                                    String metaKeywords, String canonicalUrl) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new IllegalArgumentException("Content not found"));

        SeoMetadata seo = seoMetadataRepository.findByContent(content).orElseGet(SeoMetadata::new);
        seo.setContent(content);
        seo.setMetaTitle(metaTitle);
        seo.setMetaDescription(metaDescription);
        seo.setMetaKeywords(metaKeywords);
        seo.setCanonicalUrl(canonicalUrl);
        return seoMetadataRepository.save(seo);
    }

    @Transactional
    public void delete(Long id) {
        seoMetadataRepository.deleteById(id);
    }

    public List<Content> findContentsWithoutSeo() {
        List<Long> seoContentIds = seoMetadataRepository.findAll().stream()
                .filter(s -> s.getContent() != null)
                .map(s -> s.getContent().getId())
                .toList();
        return contentRepository.findAll().stream()
                .filter(c -> !seoContentIds.contains(c.getId()))
                .toList();
    }
}