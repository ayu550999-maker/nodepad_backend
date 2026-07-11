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
        // 在当前用户的笔记集合上依次应用状态、收藏、分类、标签和关键词筛选。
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
        // 先确认用户存在，再建立笔记与用户的归属关系。
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("用户不存在"));
        Note note = new Note();
        note.setUser(user);
        applyRequest(note, request);
        return NoteResponse.from(noteRepository.save(note));
    }

    @Transactional
    public NoteResponse update(Long userId, Long noteId, NoteRequest request) {
        // 只能更新当前用户拥有的笔记。
        Note note = getOwnedNote(userId, noteId);
        applyRequest(note, request);
        return NoteResponse.from(noteRepository.save(note));
    }

    @Transactional
    public void delete(Long userId, Long noteId) {
        // 通过 deletedAt 标记软删除，以便后续在回收站恢复。
        Note note = getOwnedNote(userId, noteId);
        note.setDeletedAt(LocalDateTime.now());
        noteRepository.save(note);
    }

    @Transactional
    public NoteResponse restore(Long userId, Long noteId) {
        // 清空删除时间即可恢复笔记。
        Note note = getOwnedNote(userId, noteId);
        note.setDeletedAt(null);
        return NoteResponse.from(noteRepository.save(note));
    }

    @Transactional
    public void deletePermanently(Long userId, Long noteId) {
        // 仅对当前用户拥有的笔记执行物理删除。
        Note note = getOwnedNote(userId, noteId);
        noteRepository.delete(note);
    }

    private Note getOwnedNote(Long userId, Long noteId) {
        // 查询条件同时包含用户 ID，避免通过猜测 ID 越权访问他人笔记。
        return noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new EntityNotFoundException("记录不存在"));
    }

    private void applyRequest(Note note, NoteRequest request) {
        // 集中处理写入字段，确保创建和更新采用相同的标准化规则。
        note.setTitle(request.title().trim());
        note.setContent(request.content().trim());
        note.setCategory(normalizeText(request.category()));
        note.setTags(joinTags(request.tags()));
        note.setFavorite(Boolean.TRUE.equals(request.favorite()));
    }

    private String normalizeText(String value) {
        // 可选文本字段空值统一保存为空字符串。
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.trim();
    }

    private String normalizeFilter(String value) {
        // 筛选项为空时返回 null，表示不施加该条件。
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String joinTags(List<String> tags) {
        // 标签去空、去重后以逗号保存，兼顾简单存储与筛选。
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
        // 将数据库中的逗号分隔标签还原为集合。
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
        // 在标题、正文、分类和标签中执行不区分大小写的包含匹配。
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
