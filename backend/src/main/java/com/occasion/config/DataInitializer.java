package com.occasion.config;

import com.occasion.entity.Template;
import com.occasion.repository.TemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final TemplateRepository templateRepository;

    @Override
    public void run(String... args) {
        List<Template> defaultTemplates = List.of(
                Template.builder()
                        .code("classic-celebration")
                        .name("Classic Celebration")
                        .description("Warm festive card layout with hero banner, heartfelt letter block, and responsive photo grid.")
                        .occasionType("ALL")
                        .previewImageUrl("/images/templates/classic-celebration.png")
                        .supportsReducedMotion(true)
                        .active(true)
                        .build(),
                Template.builder()
                        .code("polaroid-memories")
                        .name("Polaroid Memories")
                        .description("Scrapbook-inspired gallery layout featuring framed photo cards, captions, and milestone timeline.")
                        .occasionType("ALL")
                        .previewImageUrl("/images/templates/polaroid-memories.png")
                        .supportsReducedMotion(true)
                        .active(true)
                        .build(),
                Template.builder()
                        .code("minimal-elegance")
                        .name("Minimal Elegance")
                        .description("Clean editorial typography layout with soft contrast, full-bleed photos, and reduced-motion transitions.")
                        .occasionType("ALL")
                        .previewImageUrl("/images/templates/minimal-elegance.png")
                        .supportsReducedMotion(true)
                        .active(true)
                        .build()
        );

        for (Template template : defaultTemplates) {
            if (!templateRepository.existsByCode(template.getCode())) {
                templateRepository.save(template);
            }
        }
    }
}