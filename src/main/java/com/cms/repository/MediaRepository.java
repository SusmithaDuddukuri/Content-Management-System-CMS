package com.cms.repository;

import com.cms.model.Media;
import com.cms.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaRepository extends JpaRepository<Media, Long> {
    Page<Media> findByUploadedBy(User user, Pageable pageable);
    Page<Media> findByFileType(String fileType, Pageable pageable);
}
