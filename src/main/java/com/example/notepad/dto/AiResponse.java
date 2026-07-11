package com.example.notepad.dto;

import java.util.List;

public record AiResponse(String result, List<AiSource> sources) {
    public AiResponse(String result) {
        this(result, List.of());
    }
}
