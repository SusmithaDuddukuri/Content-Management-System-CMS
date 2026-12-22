package com.cms.config;

import com.cms.model.*;
import com.cms.repository.*;
import com.cms.util.ContentStatus;
import com.cms.util.SlugGenerator;
import com.cms.util.UserRole;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final ContentRepository contentRepository;
    private final PasswordEncoder passwordEncoder;
    private final MediaRepository mediaRepository;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           TagRepository tagRepository,
                           ContentRepository contentRepository,
                           MediaRepository mediaRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.contentRepository = contentRepository;
        this.mediaRepository = mediaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            userRepository.findByEmail("admin@cms.com")
            .ifPresent(this::seedSampleMedia);
            return;
        }

        // Users
        User admin = createUser("admin@cms.com", "admin123", "Admin User", UserRole.ADMIN);
        User editor = createUser("editor@cms.com", "editor123", "Sarah Johnson", UserRole.EDITOR);
        User author = createUser("author@cms.com", "author123", "John Smith", UserRole.AUTHOR);
        User contributor = createUser("contributor@cms.com", "contrib123", "Emily Davis", UserRole.CONTRIBUTOR);

        // Categories
        Category catJava = createCategory("Java", "Java programming and Spring ecosystem");
        Category catSpring = createCategory("Spring Boot", "Spring Boot tutorials and guides");
        Category catDb = createCategory("Database", "Database design and ORM");

        // Tags
        Tag tagSpring = createTag("Spring Boot");
        Tag tagHibernate = createTag("Hibernate");
        Tag tagRest = createTag("REST API");
        Tag tagBest = createTag("Best Practices");

        // Sample contents
        Content c1 = new Content();
        c1.setTitle("10 Best Java Full Stack Practices");
        c1.setSlug(SlugGenerator.toSlug(c1.getTitle()));
        c1.setExcerpt("Learn the best practices for building Java full stack applications with Spring Boot, Hibernate, and MySQL...");
        c1.setContent("<p>Building robust Java full stack applications requires following proven practices. This guide covers architecture, security, testing, and deployment.</p><h3>1. Use Layered Architecture</h3><p>Separate controllers, services, and repositories clearly.</p>");
        c1.setStatus(ContentStatus.PUBLISHED);
        c1.setAuthor(author);
        c1.setCategory(catJava);
        c1.getTags().add(tagBest);
        c1.getTags().add(tagSpring);
        c1.setPublishedAt(LocalDateTime.now().minusDays(1));
        contentRepository.save(c1);

        Content c2 = new Content();
        c2.setTitle("Spring Boot Microservices Guide");
        c2.setSlug(SlugGenerator.toSlug(c2.getTitle()));
        c2.setExcerpt("A comprehensive guide to building microservices with Spring Boot and Spring Cloud...");
        c2.setContent("<p>Microservices architecture allows independent deployment and scaling of services.</p>");
        c2.setStatus(ContentStatus.PUBLISHED);
        c2.setAuthor(editor);
        c2.setCategory(catSpring);
        c2.getTags().add(tagSpring);
        c2.setPublishedAt(LocalDateTime.now().minusDays(2));
        contentRepository.save(c2);

        Content c3 = new Content();
        c3.setTitle("Hibernate Performance Tuning");
        c3.setSlug(SlugGenerator.toSlug(c3.getTitle()));
        c3.setExcerpt("Optimize your Hibernate queries and improve application performance with these tips...");
        c3.setContent("<p>N+1 queries, fetch strategies, and second-level cache are key topics.</p>");
        c3.setStatus(ContentStatus.DRAFT);
        c3.setAuthor(author);
        c3.setCategory(catDb);
        c3.getTags().add(tagHibernate);
        contentRepository.save(c3);

        Content c4 = new Content();
        c4.setTitle("REST API Best Practices");
        c4.setSlug(SlugGenerator.toSlug(c4.getTitle()));
        c4.setExcerpt("Learn how to design and build RESTful APIs following industry best practices...");
        c4.setContent("<p>Use proper HTTP methods, status codes, and versioning.</p>");
        c4.setStatus(ContentStatus.PENDING);
        c4.setAuthor(contributor);
        c4.setCategory(catSpring);
        c4.getTags().add(tagRest);
        contentRepository.save(c4);

        Content c5 = new Content();
        c5.setTitle("Docker for Java Developers");
        c5.setSlug(SlugGenerator.toSlug(c5.getTitle()));
        c5.setExcerpt("A beginner's guide to containerizing Java applications with Docker...");
        c5.setContent("<p>Docker helps package applications with their dependencies.</p>");
        c5.setStatus(ContentStatus.SCHEDULED);
        c5.setAuthor(editor);
        c5.setCategory(catJava);
        c5.setScheduledAt(LocalDateTime.now().plusDays(3));
        contentRepository.save(c5);
        seedSampleMedia(admin);
    }

    private User createUser(String email, String password, String name, UserRole role) {
        User u = new User();
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(password));
        u.setName(name);
        u.setRole(role);
        u.setEnabled(true);
        return userRepository.save(u);
    }

    private Category createCategory(String name, String desc) {
        Category c = new Category();
        c.setName(name);
        c.setSlug(SlugGenerator.toSlug(name));
        c.setDescription(desc);
        return categoryRepository.save(c);
    }

    private Tag createTag(String name) {
        Tag t = new Tag();
        t.setName(name);
        t.setSlug(SlugGenerator.toSlug(name));
        return tagRepository.save(t);
    }
    
    private void seedSampleMedia(User admin) {
        createSampleMedia(
            admin,
            "spring-boot-tutorial.jpg",
            "/uploads/sample/spring-boot-tutorial.jpg",
            "image",
            58343L,
            "image/jpeg",
            LocalDateTime.of(2024, 11, 15, 10, 0)
        );

        createSampleMedia(
            admin,
            "java-best-practices.pdf",
            "/uploads/sample/java-best-practices.pdf",
            "pdf",
            2756L,
            "application/pdf",
            LocalDateTime.of(2024, 11, 14, 10, 0)
        );

        createSampleMedia(
            admin,
            "spring-boot-demo.mp4",
            "/uploads/sample/spring-boot-demo.mp4",
            "video",
            37827L,
            "video/mp4",
            LocalDateTime.of(2024, 11, 12, 10, 0)
        );

        createSampleMedia(
            admin,
            "cms-architecture-diagram.png",
            "/uploads/sample/cms-architecture-diagram.png",
            "image",
            30238L,
            "image/png",
            LocalDateTime.of(2024, 11, 10, 10, 0)
        );
    }

    private void createSampleMedia(User admin,
                               String fileName,
                               String fileUrl,
                               String fileType,
                               Long fileSize,
                               String mimeType,
                               LocalDateTime createdAt) {

        boolean exists = mediaRepository.findAll()
            .stream()
            .anyMatch(media -> media.getFileName().equals(fileName));

        if (exists) {
            return;
        }

        Media media = new Media();
        media.setFileName(fileName);
        media.setFileUrl(fileUrl);
        media.setFileType(fileType);
        media.setFileSize(fileSize);
        media.setMimeType(mimeType);
        media.setCreatedAt(createdAt);
        media.setUploadedBy(admin);

        mediaRepository.save(media);
    }
}