package com.cms.controller;

import com.cms.model.User;
import com.cms.service.CommentService;
import com.cms.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/comments")
public class CommentController {

    private final CommentService commentService;
    private final UserService userService;

    public CommentController(CommentService commentService, UserService userService) {
        this.commentService = commentService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(required = false) String status,
                       Model model) {
        if (status != null && !status.isBlank()) {
            model.addAttribute("comments", commentService.findByStatus(status, page, 20));
        } else {
            model.addAttribute("comments", commentService.findAll(page, 20));
        }
        model.addAttribute("currentStatus", status);
        return "comments/list";
    }

    @PostMapping("/add")
    public String add(@RequestParam Long contentId,
                      @RequestParam String comment,
                      Authentication auth, RedirectAttributes ra) {
        User user = userService.findByEmail(auth.getName()).orElseThrow();
        commentService.add(contentId, comment, user);
        ra.addFlashAttribute("success", "Comment submitted for moderation.");
        return "redirect:/contents/" + contentId;
    }

    @PostMapping("/{id}/moderate")
    public String moderate(@PathVariable Long id,
                           @RequestParam String status,
                           RedirectAttributes ra) {
        commentService.moderate(id, status);
        ra.addFlashAttribute("success", "Comment status updated to " + status);
        return "redirect:/comments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        commentService.delete(id);
        ra.addFlashAttribute("success", "Comment deleted.");
        return "redirect:/comments";
    }
}
