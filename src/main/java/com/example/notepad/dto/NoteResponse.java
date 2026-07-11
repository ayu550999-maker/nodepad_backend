package com.example.notepad.dto;

import com.example.notepad.entity.Note;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public record NoteResponse(
        Long id,
        String title,
        String content,
        String category,
        List<String> tags,
        boolean favorite,
        LocalDateTime deletedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static NoteResponse from(Note note) {
        // 将数据库实体转换为接口响应，避免直接暴露实体对象。
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getCategory() == null ? "" : note.getCategory(),
                parseTags(note.getTags()),
                note.isFavorite(),
                note.getDeletedAt(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }

    private static List<String> parseTags(String tags) {
        // 将数据库的逗号分隔标签转为前端更易使用的列表。
        if (tags == null || tags.isBlank()) {
            return List.of();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .toList();
    }
}
