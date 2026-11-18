package com.sendistudio.base.domain.note._datas.requests;

import org.jspecify.annotations.Nullable;

import com.sendistudio.base.domain.note._datas.enums.NoteStatusEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

public record NoteFilterRequest(
        @Schema(description = "Case-insensitive search in title and content")
        @Size(max = 100)
        @Nullable String search,

        @Schema(description = "Only notes with this status")
        @Nullable NoteStatusEnum status) {
}
