package com.cms.service;

import com.cms.model.Media;
import com.cms.model.User;
import com.cms.repository.MediaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;

@Service
public class MediaService {

    private final MediaRepository mediaRepository;

    @Value("${app.cms.upload-dir}")
    private String uploadDir;

    public MediaService(MediaRepository mediaRepository) {
        this.mediaRepository = mediaRepository;
    }

    public Page<Media> findAll(int page, int size) {
        return mediaRepository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public Optional<Media> findById(Long id) {
        return mediaRepository.findById(id);
    }

    public long countAll() {
        return mediaRepository.count();
    }

    @Transactional
    public Media upload(MultipartFile file, User user) throws IOException {
        Path dir = Paths.get(uploadDir);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }

        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf("."));
        }
        String storedName = UUID.randomUUID() + ext;
        Path target = dir.resolve(storedName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        Media media = new Media();
        media.setFileName(original != null ? original : storedName);
        media.setFileUrl("/uploads/" + storedName);
        media.setFileSize(file.getSize());
        media.setMimeType(file.getContentType());
        media.setFileType(detectType(file.getContentType()));
        media.setUploadedBy(user);

        return mediaRepository.save(media);
    }

    @Transactional
    public void delete(Long id) {
        mediaRepository.findById(id).ifPresent(m -> {
            try {
                Path path = Paths.get(uploadDir).resolve(Paths.get(m.getFileUrl()).getFileName());
                Files.deleteIfExists(path);
            } catch (IOException ignored) {}
            mediaRepository.delete(m);
        });
    }

    private String detectType(String mime) {
        if (mime == null) return "other";
        if (mime.startsWith("image/")) return "image";
        if (mime.startsWith("video/")) return "video";
        if (mime.equals("application/pdf")) return "pdf";
        return "other";
    }
}
