package com.sendistudio.base.domain.note._datas.requests;

import org.jspecify.annotations.Nullable;

import com.sendistudio.base.domain.note._datas.enums.NoteStatusEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body of create and update (full replace: a field left out is cleared). It declares only the fields a client may
 * set; owner and timestamps are not here, and any other field in the body is rejected.
 */
public record NoteRequest(
        @Schema(example = "Shopping list")
        @NotBlank
        @Size(max = 150)
        String title,

        @Schema(example = "Milk, eggs, bread")
        @Size(max = 2000)
        @Nullable String content,

        @Schema(description = "Defaults to draft when left out")
        @Nullable NoteStatusEnum status) {
}
