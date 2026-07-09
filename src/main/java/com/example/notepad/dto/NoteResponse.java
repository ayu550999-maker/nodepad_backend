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
        if (tags == null || tags.isBlank()) {
            return List.of();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .toList();
    }
}
