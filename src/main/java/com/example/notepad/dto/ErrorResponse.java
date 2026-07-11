package com.example.notepad.dto;

import java.time.LocalDateTime;

public record ErrorResponse(String message, LocalDateTime timestamp) {
    public static ErrorResponse of(String message) {
        // 统一构造错误响应，便于前端读取 message 字段。
        return new ErrorResponse(message, LocalDateTime.now());
    }
}
