package com.shailendra.spring_ai.controller;


import com.shailendra.spring_ai.service.GeminiService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/gemini")
public class GeminiController {

    private final GeminiService geminiService;

    public GeminiController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping("/uploadResume")
    public Mono<String> uploadResume(@RequestPart("file") MultipartFile file) {
        return geminiService.processResume(file);
    }






}