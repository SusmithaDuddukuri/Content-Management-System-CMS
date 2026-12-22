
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
        return mediaRepository.findAll(
                PageRequest.of(page, size, Sort.by("createdAt").descending())
        );
    }

    public Optional<Media> findById(Long id) {
        return mediaRepository.findById(id);
    }

    public long countAll() {
        return mediaRepository.count();
    }

    private Path getUploadDirectory() throws IOException {
        Path directory = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(directory);
        return directory;
    }

    @Transactional
    public Media upload(MultipartFile file, User user) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file.");
        }

        Path directory = getUploadDirectory();

        String original = Paths.get(
                file.getOriginalFilename() == null
                        ? "uploaded-file"
                        : file.getOriginalFilename()
        ).getFileName().toString();

        String extension = "";

        int dot = original.lastIndexOf(".");
        if (dot >= 0) {
            extension = original.substring(dot);
        }

        String storedName = UUID.randomUUID() + extension;

        Path target = directory.resolve(storedName).normalize();

        if (!target.startsWith(directory)) {
            throw new IllegalArgumentException("Invalid file name.");
        }

        Files.copy(
                file.getInputStream(),
                target,
                StandardCopyOption.REPLACE_EXISTING
        );

        Media media = new Media();
        media.setFileName(original);
        media.setFileUrl("/uploads/" + storedName);
        media.setFileSize(file.getSize());
        media.setMimeType(file.getContentType());
        media.setFileType(detectType(file.getContentType()));
        media.setUploadedBy(user);

        return mediaRepository.save(media);
    }

    public Path getFilePath(Media media) {

        if (media.getFileUrl() == null || media.getFileUrl().isBlank()) {
            throw new IllegalArgumentException("Media file path is empty.");
        }

        String relativePath = media.getFileUrl()
                .replaceFirst("^/uploads/?", "");

        if (relativePath.isBlank() || relativePath.contains("\\")) {
            throw new IllegalArgumentException("Invalid media file path.");
        }

        Path basePath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Path filePath = basePath.resolve(relativePath).normalize();

        if (!filePath.startsWith(basePath)) {
            throw new IllegalArgumentException("Invalid media file path.");
        }

        return filePath;
    }

    @Transactional
    public void delete(Long id) {
        mediaRepository.findById(id).ifPresent(media -> {
            try {
                Files.deleteIfExists(getFilePath(media));
            } catch (IOException e) {
                throw new RuntimeException("Unable to delete media file.", e);
            }

            mediaRepository.delete(media);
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
