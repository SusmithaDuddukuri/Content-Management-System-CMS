package com.cms.controller;

import com.cms.model.Content;
import com.cms.model.User;
import com.cms.service.CategoryService;
import com.cms.service.ContentService;
import com.cms.service.TagService;
import com.cms.service.UserService;
import com.cms.util.ContentStatus;
import com.cms.util.UserRole;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/contents")
public class ContentController {

    private final ContentService contentService;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final UserService userService;

    public ContentController(ContentService contentService, CategoryService categoryService,
                             TagService tagService, UserService userService) {
        this.contentService = contentService;
        this.categoryService = categoryService;
        this.tagService = tagService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(required = false) String status,
                       @RequestParam(required = false) String q,
                       Authentication auth, Model model) {
        User current = userService.findByEmail(auth.getName()).orElseThrow();
        var pageable = contentService.findAll(page, 10);

        if (q != null && !q.isBlank()) {
            pageable = contentService.search(q, page, 10);
        } else if (status != null && !status.isBlank()) {
            pageable = contentService.findByStatus(ContentStatus.valueOf(status), page, 10);
        } else if (current.getRole() == UserRole.AUTHOR || current.getRole() == UserRole.CONTRIBUTOR) {
            pageable = contentService.findByAuthor(current, page, 10);
        }

        model.addAttribute("contents", pageable);
        model.addAttribute("statuses", ContentStatus.values());
        model.addAttribute("currentStatus", status);
        model.addAttribute("query", q);
        return "contents/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("content", new Content());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("tags", tagService.findAll());
        model.addAttribute("statuses", ContentStatus.values());
        return "contents/create";
    }

    @PostMapping("/create")
    public String create(@RequestParam String title,
                         @RequestParam(required = false) String excerpt,
                         @RequestParam(required = false) String body,
                         @RequestParam(required = false) String featuredImage,
                         @RequestParam(required = false) Long categoryId,
                         @RequestParam(required = false) List<Long> tagIds,
                         Authentication auth, RedirectAttributes ra) {
        User author = userService.findByEmail(auth.getName()).orElseThrow();
        Content content = new Content();
        content.setTitle(title);
        content.setExcerpt(excerpt);
        content.setContent(body);
        content.setFeaturedImage(featuredImage);
        contentService.create(content, categoryId, tagIds, author);
        ra.addFlashAttribute("success", "Content created successfully as Draft.");
        return "redirect:/contents";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Content content = contentService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Content not found"));
        model.addAttribute("content", content);
        model.addAttribute("versions", contentService.getVersions(id));
        return "contents/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Content content = contentService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Content not found"));
        model.addAttribute("content", content);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("tags", tagService.findAll());
        model.addAttribute("selectedTagIds", content.getTags().stream().map(t -> t.getId()).collect(Collectors.toList()));
        return "contents/edit";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id,
                       @RequestParam String title,
                       @RequestParam(required = false) String excerpt,
                       @RequestParam(required = false) String body,
                       @RequestParam(required = false) String featuredImage,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) List<Long> tagIds,
                       Authentication auth, RedirectAttributes ra) {
        User editor = userService.findByEmail(auth.getName()).orElseThrow();
        Content updated = new Content();
        updated.setTitle(title);
        updated.setExcerpt(excerpt);
        updated.setContent(body);
        updated.setFeaturedImage(featuredImage);
        contentService.update(id, updated, categoryId, tagIds, editor);
        ra.addFlashAttribute("success", "Content updated.");
        return "redirect:/contents/" + id;
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id,
                               @RequestParam ContentStatus status,
                               Authentication auth, RedirectAttributes ra) {
        User actor = userService.findByEmail(auth.getName()).orElseThrow();
        try {
            contentService.changeStatus(id, status, actor);
            ra.addFlashAttribute("success", "Status changed to " + status);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/contents/" + id;
    }

    @PostMapping("/{id}/schedule")
    public String schedule(
        @PathVariable Long id,
        @RequestParam String scheduleDate,
        @RequestParam String scheduleTime,
        RedirectAttributes ra) {
            try {
                java.time.LocalDate date =
                java.time.LocalDate.parse(scheduleDate);

                java.time.LocalTime time =
                java.time.LocalTime.parse(scheduleTime);

                LocalDateTime scheduledAt =
                LocalDateTime.of(date, time)
                        .withSecond(0)
                        .withNano(0);

                if (!scheduledAt.isAfter(LocalDateTime.now())) {
                    throw new IllegalArgumentException(
                    "Please select a future date and time."
                    );
                }

                contentService.schedule(id, scheduledAt);

                ra.addFlashAttribute(
                    "success",
                    "Content scheduled successfully for "
                        + scheduledAt.toLocalDate()
                        + " at "
                        + scheduledAt.toLocalTime()
                );

            } catch (Exception e) {

                ra.addFlashAttribute(
                   "error",
                   "Scheduling failed: " + e.getMessage()
                );
        }

            return "redirect:/contents/" + id + "/workflow";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        contentService.delete(id);
        ra.addFlashAttribute("success", "Content deleted.");
        return "redirect:/contents";
    }

    @GetMapping("/{id}/workflow")
    public String workflow(@PathVariable Long id, Model model) {
        Content content = contentService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Content not found"));
        model.addAttribute("content", content);
        model.addAttribute("statuses", ContentStatus.values());
        return "contents/workflow";
    }
}