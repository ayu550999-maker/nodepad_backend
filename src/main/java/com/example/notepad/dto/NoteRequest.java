package com.example.notepad.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record NoteRequest(
        @NotBlank(message = "标题不能为空")
        @Size(max = 120, message = "标题不能超过 120 个字符")
        String title,

        @NotBlank(message = "内容不能为空")
        String content,

        @Size(max = 60, message = "分类不能超过 60 个字符")
        String category,

        List<@Size(max = 40, message = "标签不能超过 40 个字符") String> tags,

        Boolean favorite
) {
}
