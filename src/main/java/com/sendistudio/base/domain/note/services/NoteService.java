package com.sendistudio.base.domain.note.services;

import java.util.Map;

import org.springframework.data.core.TypedPropertyPath;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sendistudio.base.app.handlers.exceptions.ResourceNotFoundException;
import com.sendistudio.base.app.utils.PageUtil;
import com.sendistudio.base.app.utils.SearchSpecificationUtil;
import com.sendistudio.base.data.models.PageResultModel;
import com.sendistudio.base.data.models.PagingModel;
import com.sendistudio.base.data.models.SortingModel;
import com.sendistudio.base.data.responses.OptionResponse;
import com.sendistudio.base.domain.note._datas.enums.NoteStatusEnum;
import com.sendistudio.base.domain.note._datas.requests.NoteFilterRequest;
import com.sendistudio.base.domain.note._datas.requests.NoteRequest;
import com.sendistudio.base.domain.note._datas.responses.NoteOptionsResponse;
import com.sendistudio.base.domain.note._datas.responses.NoteResponse;
import com.sendistudio.base.domain.note.entities.NoteEntity;
import com.sendistudio.base.domain.note.repositories.NoteRepository;

import lombok.RequiredArgsConstructor;

/**
 * Every method takes the caller's id and scopes the query by it, so a note of another user is never read or changed
 * (it answers 404, which also hides whether the id exists).
 */
@Service
@RequiredArgsConstructor
public class NoteService {

    // API sort name (snake_case) -> type-safe entity property; a renamed getter breaks the build, not the query
    private static final Map<String, TypedPropertyPath<NoteEntity, ?>> SORTABLE_FIELDS = Map.of(
            "id", NoteEntity::getId,
            "title", NoteEntity::getTitle,
            "created_at", NoteEntity::getCreatedAt,
            "updated_at", NoteEntity::getUpdatedAt);

    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, NoteEntity::getCreatedAt, NoteEntity::getId);

    private final NoteRepository noteRepository;

    @Transactional(readOnly = true)
    public PageResultModel<NoteResponse> list(String ownerId, NoteFilterRequest filter, PagingModel paging,
            SortingModel sorting) {
        Page<NoteEntity> page = noteRepository.findAll(
                NoteRepository.ownedBy(ownerId)
                        .and(NoteRepository.hasStatus(filter.status()))
                        .and(SearchSpecificationUtil.containsAny(filter.search(), "title", "content")),
                PageUtil.toPageable(paging, sorting, SORTABLE_FIELDS, DEFAULT_SORT));
        return new PageResultModel<>(page.map(NoteResponse::from).getContent(), PageUtil.toMeta(paging, page));
    }

    public NoteOptionsResponse options() {
        return new NoteOptionsResponse(OptionResponse.of(NoteStatusEnum.values()));
    }

    @Transactional(readOnly = true)
    public NoteResponse detail(String ownerId, Long id) {
        return NoteResponse.from(findOwned(ownerId, id));
    }

    @Transactional
    public NoteResponse create(String ownerId, NoteRequest request) {
        NoteEntity note = new NoteEntity();
        note.setOwnerId(ownerId);
        apply(note, request);
        return NoteResponse.from(noteRepository.save(note));
    }

    @Transactional
    public NoteResponse update(String ownerId, Long id, NoteRequest request) {
        NoteEntity note = findOwned(ownerId, id);
        apply(note, request);
        // flush now so auditing stamps updated_at before the response is built
        return NoteResponse.from(noteRepository.saveAndFlush(note));
    }

    @Transactional
    public void delete(String ownerId, Long id) {
        noteRepository.delete(findOwned(ownerId, id));
    }

    private NoteEntity findOwned(String ownerId, Long id) {
        return noteRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found."));
    }

    // explicit field-by-field copy: only what the request declares can change
    private void apply(NoteEntity note, NoteRequest request) {
        note.setTitle(request.title().trim());
        note.setContent(request.content());
        NoteStatusEnum status = request.status();
        note.setStatus(status == null ? NoteStatusEnum.DRAFT : status);
    }
}
