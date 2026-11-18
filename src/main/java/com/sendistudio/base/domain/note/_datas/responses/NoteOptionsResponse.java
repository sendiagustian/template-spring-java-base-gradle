package com.sendistudio.base.domain.note._datas.responses;

import java.util.List;

import com.sendistudio.base.data.responses.OptionResponse;

/** Choices the note form needs, generated from the enums. */
public record NoteOptionsResponse(List<OptionResponse> statuses) {
}
