package com.cms.repository;

import com.cms.model.Content;
import com.cms.model.User;
import com.cms.util.ContentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ContentRepository extends JpaRepository<Content, Long> {
    Optional<Content> findBySlug(String slug);
    Page<Content> findByStatus(ContentStatus status, Pageable pageable);
    Page<Content> findByAuthor(User author, Pageable pageable);
    Page<Content> findByAuthorAndStatus(User author, ContentStatus status, Pageable pageable);
    List<Content> findByStatusOrderByPublishedAtDesc(ContentStatus status);
    long countByStatus(ContentStatus status);
    long countByAuthor(User author);

    @Query("SELECT c FROM Content c WHERE LOWER(c.title) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(c.excerpt) LIKE LOWER(CONCAT('%', :q, '%'))")
    Page<Content> search(@Param("q") String query, Pageable pageable);

    @Query("SELECT c FROM Content c WHERE c.category.id = :categoryId")
    Page<Content> findByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);
}
