package com.example.notepad.service;

import com.example.notepad.dto.NoteRequest;
import com.example.notepad.dto.NoteResponse;
import com.example.notepad.entity.AppUser;
import com.example.notepad.entity.Note;
import com.example.notepad.repository.NoteRepository;
import com.example.notepad.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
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

    public List<NoteResponse> list(Long userId) {
        return noteRepository.findByUserIdOrderByUpdatedAtDesc(userId).stream()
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
        noteRepository.delete(note);
    }

    private Note getOwnedNote(Long userId, Long noteId) {
        return noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new EntityNotFoundException("记录不存在"));
    }

    private void applyRequest(Note note, NoteRequest request) {
        note.setTitle(request.title().trim());
        note.setContent(request.content().trim());
    }
}
