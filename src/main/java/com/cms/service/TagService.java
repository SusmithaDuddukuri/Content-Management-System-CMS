package com.cms.service;

import com.cms.model.Tag;
import com.cms.repository.TagRepository;
import com.cms.util.SlugGenerator;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public List<Tag> findAll() {
        return tagRepository.findAll();
    }

    public Optional<Tag> findById(Long id) {
        return tagRepository.findById(id);
    }

    @Transactional
    public Tag create(Tag tag) {
        tag.setName(tag.getName().trim());
        tag.setSlug(SlugGenerator.toSlug(tag.getName()));

        return tagRepository.save(tag);
    }

    @Transactional
    public Tag update(Tag tag) {
        tag.setName(tag.getName().trim());
        tag.setSlug(SlugGenerator.toSlug(tag.getName()));

        return tagRepository.save(tag);
    }

    @Transactional
    public Tag createIfNotExists(String name) {

        String cleanName = name.trim();

        return tagRepository.findByNameIgnoreCase(cleanName)
                .orElseGet(() -> {

                    Tag tag = new Tag();
                    tag.setName(cleanName);
                    tag.setSlug(SlugGenerator.toSlug(cleanName));

                    return tagRepository.save(tag);
                });
    }

    @Transactional
    public void delete(Long id) {

        Tag tag = tagRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Tag not found: " + id
                        )
                );

        // Remove all content-tag relationships first.
        tagRepository.deleteTagLinks(id);

        // Delete the tag itself.
        tagRepository.delete(tag);

        tagRepository.flush();
    }
}