package com.cms.service;

import com.cms.model.Comment;
import com.cms.model.Content;
import com.cms.model.User;
import com.cms.repository.CommentRepository;
import com.cms.repository.ContentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final ContentRepository contentRepository;

    public CommentService(CommentRepository commentRepository, ContentRepository contentRepository) {
        this.commentRepository = commentRepository;
        this.contentRepository = contentRepository;
    }

    public Page<Comment> findAll(int page, int size) {
        return commentRepository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public Page<Comment> findByStatus(String status, int page, int size) {
        return commentRepository.findByStatus(status, PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public List<Comment> findApprovedByContent(Long contentId) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new IllegalArgumentException("Content not found"));
        return commentRepository.findByContentAndStatusOrderByCreatedAtDesc(content, "APPROVED");
    }

    public long countByStatus(String status) {
        return commentRepository.countByStatus(status);
    }

    public long countAll() {
        return commentRepository.count();
    }

    public Optional<Comment> findById(Long id) {
        return commentRepository.findById(id);
    }

    @Transactional
    public Comment add(Long contentId, String text, User user) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new IllegalArgumentException("Content not found"));
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setUser(user);
        comment.setComment(text);
        comment.setStatus("PENDING");
        return commentRepository.save(comment);
    }

    @Transactional
    public Comment moderate(Long id, String status) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        comment.setStatus(status);
        return commentRepository.save(comment);
    }

    @Transactional
    public void delete(Long id) {
        commentRepository.deleteById(id);
    }
}
