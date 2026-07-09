package com.example.notepad.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record AiChatRequest(
        @NotBlank(message = "消息不能为空")
        String message,

        List<AiChatMessage> history,

        String currentTitle,

        String currentContent
) {
}
