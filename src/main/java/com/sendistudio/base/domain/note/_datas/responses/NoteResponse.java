package com.sendistudio.base.domain.note._datas.responses;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.sendistudio.base.domain.note._datas.enums.NoteStatusEnum;
import com.sendistudio.base.domain.note.entities.NoteEntity;

import io.swagger.v3.oas.annotations.media.Schema;

public record NoteResponse(
        long id,
        String title,
        @Nullable String content,
        NoteStatusEnum status,
        @Schema(type = "string", format = "date-time", example = "2026-10-20T09:00:00+07:00") Instant createdAt,
        @Schema(type = "string", format = "date-time", example = "2026-10-20T09:00:00+07:00") Instant updatedAt) {

    /** Maps a persisted (flushed) note; id and audit timestamps are always set by then. */
    public static NoteResponse from(NoteEntity note) {
        Long id = note.getId();
        Instant createdAt = note.getCreatedAt();
        Instant updatedAt = note.getUpdatedAt();
        if (id == null || createdAt == null || updatedAt == null) {
            throw new IllegalStateException("Note must be persisted and flushed before it is mapped");
        }
        return new NoteResponse(id, note.getTitle(), note.getContent(), note.getStatus(), createdAt, updatedAt);
    }
}
