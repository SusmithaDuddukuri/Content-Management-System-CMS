package com.cms.controller;

import com.cms.model.Content;
import com.cms.model.SeoMetadata;
import com.cms.service.ContentService;
import com.cms.service.SeoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/seo")
public class SeoController {

    private final SeoService seoService;
    private final ContentService contentService;

    public SeoController(SeoService seoService, ContentService contentService) {
        this.seoService = seoService;
        this.contentService = contentService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("seoList", seoService.findAll());
        model.addAttribute("contentsWithoutSeo", seoService.findContentsWithoutSeo());
        return "seo/list";
    }

    @GetMapping("/edit/{contentId}")
    public String editForm(@PathVariable Long contentId, Model model) {
        Content content = contentService.findById(contentId)
                .orElseThrow(() -> new IllegalArgumentException("Content not found"));
        SeoMetadata seo = seoService.findByContentId(contentId).orElse(new SeoMetadata());
        if (seo.getContent() == null) {
            seo.setContent(content);
        }
        model.addAttribute("content", content);
        model.addAttribute("seo", seo);
        return "seo/edit";
    }

    @PostMapping("/edit/{contentId}")
    public String save(@PathVariable Long contentId,
                       @RequestParam(required = false) String metaTitle,
                       @RequestParam(required = false) String metaDescription,
                       @RequestParam(required = false) String metaKeywords,
                       @RequestParam(required = false) String canonicalUrl,
                       RedirectAttributes ra) {
        try {
            seoService.saveOrUpdate(contentId, metaTitle, metaDescription, metaKeywords, canonicalUrl);
            ra.addFlashAttribute("success", "SEO metadata saved.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/seo";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        seoService.delete(id);
        ra.addFlashAttribute("success", "SEO metadata deleted.");
        return "redirect:/seo";
    }
}