package com.cms.controller;

import com.cms.model.Tag;
import com.cms.service.TagService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("tags", tagService.findAll());
        return "tags/list";
    }

    @PostMapping("/create")
    public String create(
            @RequestParam String name,
            RedirectAttributes ra) {

        try {
            Tag tag = new Tag();
            tag.setName(name);

            tagService.create(tag);

            ra.addFlashAttribute(
                    "success", "Tag created successfully."
            );

        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute(
                    "error", "Tag name or slug already exists."
            );
        }

        return "redirect:/tags";
    }

    @PostMapping("/{id}/edit")
    public String edit(
            @PathVariable Long id,
            @RequestParam String name,
            RedirectAttributes ra) {

        try {
            Tag tag = tagService.findById(id)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Tag not found")
                    );

            tag.setName(name);
            tagService.update(tag);

            ra.addFlashAttribute(
                    "success", "Tag updated successfully."
            );

        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute(
                    "error", "Tag name or slug already exists."
            );
        }

        return "redirect:/tags";
    }

    @PostMapping("/{id}/delete")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes ra) {

        try {
            tagService.delete(id);

            ra.addFlashAttribute(
                    "success", "Tag deleted successfully."
            );

        } catch (Exception e) {

            ra.addFlashAttribute(
                    "error",
                    "Could not delete tag: " + e.getMessage()
            );
        }

        return "redirect:/tags";
    }
}