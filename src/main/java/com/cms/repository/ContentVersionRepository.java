package com.cms.repository;

import com.cms.model.Content;
import com.cms.model.ContentVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContentVersionRepository extends JpaRepository<ContentVersion, Long> {
    List<ContentVersion> findByContentOrderByVersionDesc(Content content);
    long countByContent(Content content);
}
