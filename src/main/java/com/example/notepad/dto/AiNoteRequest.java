package com.example.notepad.dto;

import jakarta.validation.constraints.NotBlank;

public record AiNoteRequest(
        String title,

        @NotBlank(message = "内容不能为空")
        String content
) {
}
