package com.cms.controller;

import com.cms.model.User;
import com.cms.service.MediaService;
import com.cms.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/media")
public class MediaController {

    private final MediaService mediaService;
    private final UserService userService;

    public MediaController(MediaService mediaService, UserService userService) {
        this.mediaService = mediaService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("mediaPage", mediaService.findAll(page, 12));
        return "media/list";
    }

    @GetMapping("/upload")
    public String uploadForm() {
        return "media/upload";
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file,
                         Authentication auth, RedirectAttributes ra) {
        try {
            User user = userService.findByEmail(auth.getName()).orElseThrow();
            mediaService.upload(file, user);
            ra.addFlashAttribute("success", "File uploaded successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Upload failed: " + e.getMessage());
        }
        return "redirect:/media";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        mediaService.delete(id);
        ra.addFlashAttribute("success", "Media deleted.");
        return "redirect:/media";
    }
}
