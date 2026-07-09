package com.example.notepad.controller;

import com.example.notepad.dto.AiAskRequest;
import com.example.notepad.dto.AiChatRequest;
import com.example.notepad.dto.AiNoteRequest;
import com.example.notepad.dto.AiResponse;
import com.example.notepad.security.CurrentUser;
import com.example.notepad.service.AiService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/summarize")
    public AiResponse summarize(@Valid @RequestBody AiNoteRequest request) {
        return aiService.summarize(request);
    }

    @PostMapping("/title")
    public AiResponse generateTitle(@Valid @RequestBody AiNoteRequest request) {
        return aiService.generateTitle(request);
    }

    @PostMapping("/ask")
    public AiResponse ask(
            @AuthenticationPrincipal CurrentUser user,
            @Valid @RequestBody AiAskRequest request
    ) {
        return aiService.ask(user.id(), request);
    }

    @PostMapping("/chat")
    public AiResponse chat(
            @AuthenticationPrincipal CurrentUser user,
            @Valid @RequestBody AiChatRequest request
    ) {
        return aiService.chat(user.id(), request);
    }

    @PostMapping("/image-document")
    public AiResponse imageToDocument(@RequestParam("image") MultipartFile image) {
        return aiService.imageToDocument(image);
    }
}
