package com.cms.controller;

import com.cms.model.User;
import com.cms.service.*;
import com.cms.util.ContentStatus;
import com.cms.util.UserRole;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final ContentService contentService;
    private final UserService userService;
    private final CommentService commentService;
    private final MediaService mediaService;

    public DashboardController(ContentService contentService, UserService userService,
                               CommentService commentService, MediaService mediaService) {
        this.contentService = contentService;
        this.userService = userService;
        this.commentService = commentService;
        this.mediaService = mediaService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Authentication auth, Model model) {
        if (auth == null) {
            return "redirect:/login";
        }

        model.addAttribute("totalContent", contentService.countAll());
        model.addAttribute("draftCount", contentService.countByStatus(ContentStatus.DRAFT));
        model.addAttribute("pendingCount", contentService.countByStatus(ContentStatus.PENDING));
        model.addAttribute("publishedCount", contentService.countByStatus(ContentStatus.PUBLISHED));
        model.addAttribute("archivedCount", contentService.countByStatus(ContentStatus.ARCHIVED));
        model.addAttribute("scheduledCount", contentService.countByStatus(ContentStatus.SCHEDULED));
        model.addAttribute("authorCount", userService.countByRole(UserRole.AUTHOR) + userService.countByRole(UserRole.EDITOR) + userService.countByRole(UserRole.ADMIN));
        model.addAttribute("commentCount", commentService.countAll());
        model.addAttribute("pendingComments", commentService.countByStatus("PENDING"));
        model.addAttribute("mediaCount", mediaService.countAll());
        model.addAttribute("recentContent", contentService.findAll(0, 5).getContent());

        User current = userService.findByEmail(auth.getName()).orElse(null);
        model.addAttribute("currentUser", current);

        return "dashboard/admin";
    }
}
