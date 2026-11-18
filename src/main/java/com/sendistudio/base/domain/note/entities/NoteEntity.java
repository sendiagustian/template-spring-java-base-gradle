package com.sendistudio.base.domain.note.entities;

import org.jspecify.annotations.Nullable;

import com.sendistudio.base.data.entities.BaseEntity;
import com.sendistudio.base.domain.note._datas.enums.NoteStatusEnum;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Reference entity: a note owned by one user. {@code ownerId} is set by the service from the authenticated principal,
 * never from the request, and every query is scoped by it.
 */
@Getter
@Setter
@Entity
@Table(name = "notes")
public class NoteEntity extends BaseEntity {

    @Column(name = "owner_id", nullable = false, updatable = false, length = 100)
    private String ownerId = "";

    @Column(name = "title", nullable = false, length = 150)
    private String title = "";

    @Column(name = "content", length = 2000)
    private @Nullable String content;

    // stored as the enum value ("draft", ...), never the ordinal
    @Convert(converter = NoteStatusEnum.Converter.class)
    @Column(name = "status", nullable = false, length = 20)
    private NoteStatusEnum status = NoteStatusEnum.DRAFT;
}
