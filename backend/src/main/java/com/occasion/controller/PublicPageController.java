package com.occasion.controller;

import com.occasion.entity.OccasionPage;
import com.occasion.service.PageService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/p")
@RequiredArgsConstructor
public class PublicPageController {

    private final PageService pageService;

    @GetMapping("/{slug}")
    public String viewPublicPage(
            @PathVariable String slug,
            HttpServletRequest request,
            Model model) {

        String viewerIp = extractClientIp(request);
        String userAgent = request.getHeader("User-Agent");
        String referrer = request.getHeader("Referer");

        try {
            OccasionPage page = pageService.getPublishedPageForView(slug, viewerIp, userAgent, referrer);

            model.addAttribute("page", page);
            model.addAttribute("mediaItems", page.getMediaItems());
            model.addAttribute("template", page.getTemplate());

            return page.getTemplate().getCode();
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        }
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}