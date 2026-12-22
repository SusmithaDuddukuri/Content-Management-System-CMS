package com.cms.repository;

import com.cms.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findBySlug(String slug);

    Optional<Tag> findByNameIgnoreCase(String name);

    boolean existsBySlug(String slug);

    @Modifying(
        flushAutomatically = true,
        clearAutomatically = true
    )
    @Query(
        value = "DELETE FROM content_tags WHERE tag_id = :tagId",
        nativeQuery = true
    )
    int deleteTagLinks(@Param("tagId") Long tagId);
}