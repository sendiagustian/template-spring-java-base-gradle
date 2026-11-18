package com.sendistudio.base.domain.note._datas.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.sendistudio.base.app.converters.ValueEnum;
import com.sendistudio.base.app.converters.ValueEnumConverter;

/** Lifecycle of a note. Values match the CHECK constraint ck_notes_status on notes.status. */
public enum NoteStatusEnum implements ValueEnum {
    /** Still being written; the default for a new note. */
    DRAFT("draft", "Draft"),
    /** Finished and ready to be read. */
    PUBLISHED("published", "Published"),
    /** Kept for reference; no longer in active use. */
    ARCHIVED("archived", "Archived");

    private final String value;
    private final String label;

    NoteStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }

    @Override
    public String value() {
        return value;
    }

    @Override
    public String label() {
        return label;
    }

    @JsonCreator
    public static NoteStatusEnum fromValue(String value) {
        return ValueEnum.fromValue(NoteStatusEnum.class, value);
    }

    /** Stores the value (e.g. {@code published}) in notes.status. */
    public static class Converter extends ValueEnumConverter<NoteStatusEnum> {
        public Converter() {
            super(NoteStatusEnum.class);
        }
    }
}
