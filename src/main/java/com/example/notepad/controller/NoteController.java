package com.example.notepad.controller;

import com.example.notepad.dto.NoteRequest;
import com.example.notepad.dto.NoteResponse;
import com.example.notepad.security.CurrentUser;
import com.example.notepad.service.NoteService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    /** 根据状态、关键词、分类、标签和收藏条件查询当前用户的笔记。 */
    @GetMapping
    public List<NoteResponse> list(
            @AuthenticationPrincipal CurrentUser user,
            @RequestParam(required = false, defaultValue = "active") String status,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) Boolean favorite
    ) {
        return noteService.list(user.id(), status, query, category, tag, favorite);
    }

    /** 创建一篇归属于当前用户的新笔记。 */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoteResponse create(@AuthenticationPrincipal CurrentUser user, @Valid @RequestBody NoteRequest request) {
        return noteService.create(user.id(), request);
    }

    /** 更新当前用户拥有的笔记。 */
    @PutMapping("/{id}")
    public NoteResponse update(
            @AuthenticationPrincipal CurrentUser user,
            @PathVariable Long id,
            @Valid @RequestBody NoteRequest request
    ) {
        return noteService.update(user.id(), id, request);
    }

    /** 软删除笔记，将其移动到回收站。 */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id) {
        noteService.delete(user.id(), id);
    }

    @PostMapping("/{id}/restore")
    /** 从回收站恢复笔记。 */
    public NoteResponse restore(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id) {
        return noteService.restore(user.id(), id);
    }

    @DeleteMapping("/{id}/permanent")
    /** 永久删除笔记。 */
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePermanently(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id) {
        noteService.deletePermanently(user.id(), id);
    }
}
