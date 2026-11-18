package com.sendistudio.base.domain.note.repositories;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sendistudio.base.domain.note._datas.enums.NoteStatusEnum;
import com.sendistudio.base.domain.note.entities.NoteEntity;

public interface NoteRepository extends JpaRepository<NoteEntity, Long>, JpaSpecificationExecutor<NoteEntity> {

    /** The only way to load one note: an id that belongs to another owner reads as not found. */
    Optional<NoteEntity> findByIdAndOwnerId(Long id, String ownerId);

    static Specification<NoteEntity> ownedBy(String ownerId) {
        return (root, query, cb) -> cb.equal(root.get("ownerId"), ownerId);
    }

    /** No restriction when {@code status} is null. */
    static Specification<NoteEntity> hasStatus(@Nullable NoteStatusEnum status) {
        return status == null
                ? Specification.unrestricted()
                : (root, query, cb) -> cb.equal(root.get("status"), status);
    }
}
