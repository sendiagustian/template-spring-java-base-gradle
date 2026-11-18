package com.sendistudio.base.data.entities;

import org.jspecify.annotations.Nullable;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

/**
 * Base for tables with an identity {@code id} and no audit timestamps. The id is null until the entity is persisted.
 * Tables with another key (uuid, composite) declare their own {@code @Id}.
 */
@Getter
@Setter
@MappedSuperclass
public abstract class IdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private @Nullable Long id;
}
