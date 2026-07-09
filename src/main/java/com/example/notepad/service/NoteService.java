package com.example.notepad.service;

import com.example.notepad.dto.NoteRequest;
import com.example.notepad.dto.NoteResponse;
import com.example.notepad.entity.AppUser;
import com.example.notepad.entity.Note;
import com.example.notepad.repository.NoteRepository;
import com.example.notepad.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NoteService {
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    public NoteService(NoteRepository noteRepository, UserRepository userRepository) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
    }

    public List<NoteResponse> list(
            Long userId,
            String status,
            String query,
            String category,
            String tag,
            Boolean favorite
    ) {
        boolean trash = "trash".equalsIgnoreCase(status);
        String normalizedQuery = normalizeFilter(query);
        String normalizedCategory = normalizeFilter(category);
        String normalizedTag = normalizeFilter(tag);

        return noteRepository.findByUserIdOrderByUpdatedAtDesc(userId).stream()
                .filter(note -> trash == (note.getDeletedAt() != null))
                .filter(note -> favorite == null || note.isFavorite() == favorite)
                .filter(note -> normalizedCategory == null || normalizedCategory.equals(note.getCategory()))
                .filter(note -> normalizedTag == null || splitTags(note.getTags()).contains(normalizedTag))
                .filter(note -> matchesQuery(note, normalizedQuery))
                .map(NoteResponse::from)
                .toList();
    }

    @Transactional
    public NoteResponse create(Long userId, NoteRequest request) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("用户不存在"));
        Note note = new Note();
        note.setUser(user);
        applyRequest(note, request);
        return NoteResponse.from(noteRepository.save(note));
    }

    @Transactional
    public NoteResponse update(Long userId, Long noteId, NoteRequest request) {
        Note note = getOwnedNote(userId, noteId);
        applyRequest(note, request);
        return NoteResponse.from(noteRepository.save(note));
    }

    @Transactional
    public void delete(Long userId, Long noteId) {
        Note note = getOwnedNote(userId, noteId);
        note.setDeletedAt(LocalDateTime.now());
        noteRepository.save(note);
    }

    @Transactional
    public NoteResponse restore(Long userId, Long noteId) {
        Note note = getOwnedNote(userId, noteId);
        note.setDeletedAt(null);
        return NoteResponse.from(noteRepository.save(note));
    }

    @Transactional
    public void deletePermanently(Long userId, Long noteId) {
        Note note = getOwnedNote(userId, noteId);
        noteRepository.delete(note);
    }

    private Note getOwnedNote(Long userId, Long noteId) {
        return noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new EntityNotFoundException("记录不存在"));
    }

    private void applyRequest(Note note, NoteRequest request) {
        note.setTitle(request.title().trim());
        note.setContent(request.content().trim());
        note.setCategory(normalizeText(request.category()));
        note.setTags(joinTags(request.tags()));
        note.setFavorite(Boolean.TRUE.equals(request.favorite()));
    }

    private String normalizeText(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.trim();
    }

    private String normalizeFilter(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String joinTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return "";
        }
        Set<String> normalizedTags = new LinkedHashSet<>();
        for (String tag : tags) {
            String normalized = normalizeText(tag);
            if (!normalized.isEmpty()) {
                normalizedTags.add(normalized);
            }
        }
        return String.join(",", normalizedTags);
    }

    private Set<String> splitTags(String tags) {
        if (tags == null || tags.isBlank()) {
            return Set.of();
        }
        Set<String> result = new LinkedHashSet<>();
        for (String tag : tags.split(",")) {
            String normalized = normalizeText(tag);
            if (!normalized.isEmpty()) {
                result.add(normalized);
            }
        }
        return result;
    }

    private boolean matchesQuery(Note note, String query) {
        if (query == null) {
            return true;
        }
        String lowerQuery = query.toLowerCase(Locale.ROOT);
        String searchable = String.join(" ",
                note.getTitle(),
                note.getContent(),
                note.getCategory() == null ? "" : note.getCategory(),
                note.getTags() == null ? "" : note.getTags()
        ).toLowerCase(Locale.ROOT);
        return searchable.contains(lowerQuery);
    }
}
