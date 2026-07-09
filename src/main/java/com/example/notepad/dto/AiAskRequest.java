package com.example.notepad.dto;

import jakarta.validation.constraints.NotBlank;

public record AiAskRequest(
        @NotBlank(message = "问题不能为空")
        String question
) {
}
