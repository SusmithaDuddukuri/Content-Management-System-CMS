package com.cms.repository;

import com.cms.model.Content;
import com.cms.model.SeoMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SeoMetadataRepository extends JpaRepository<SeoMetadata, Long> {
    Optional<SeoMetadata> findByContent(Content content);
}
