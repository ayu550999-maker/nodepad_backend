package com.example.notepad.controller;

import com.example.notepad.dto.AiChatRequest;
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

    @PostMapping("/chat")
    // 知识库问答入口：从认证主体中取得当前用户，防止跨用户检索。
    public AiResponse chat(
            @AuthenticationPrincipal CurrentUser user,
            @Valid @RequestBody AiChatRequest request
    ) {
        return aiService.chat(user.id(), request);
    }

    @PostMapping("/image-document")
    // 图片文档入口：Multipart 参数由 Spring 自动绑定为上传文件。
    public AiResponse imageToDocument(@RequestParam("image") MultipartFile image) {
        return aiService.imageToDocument(image);
    }
}
