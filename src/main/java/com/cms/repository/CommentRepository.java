package com.cms.repository;

import com.cms.model.Comment;
import com.cms.model.Content;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByContentAndStatusOrderByCreatedAtDesc(Content content, String status);
    Page<Comment> findByStatus(String status, Pageable pageable);
    long countByStatus(String status);
    long countByContent(Content content);
}
