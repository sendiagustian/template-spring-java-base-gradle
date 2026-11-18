package com.sendistudio.base.domain.note.controllers;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.sendistudio.base.app.annotations.ApiPageParams;
import com.sendistudio.base.app.annotations.ApiSortParams;
import com.sendistudio.base.app.annotations.ApiTokenHeader;
import com.sendistudio.base.app.annotations.PageParams;
import com.sendistudio.base.app.annotations.RateLimited;
import com.sendistudio.base.app.annotations.SortParams;
import com.sendistudio.base.constants.ScalarTagConst;
import com.sendistudio.base.data.enums.SortDirectionEnum;
import com.sendistudio.base.data.models.PageResultModel;
import com.sendistudio.base.data.models.PagingModel;
import com.sendistudio.base.data.models.SortingModel;
import com.sendistudio.base.data.models.UserModel;
import com.sendistudio.base.data.responses.DataPaginationResponse;
import com.sendistudio.base.data.responses.DataResponse;
import com.sendistudio.base.data.responses.WebResponse;
import com.sendistudio.base.domain.note._datas.requests.NoteFilterRequest;
import com.sendistudio.base.domain.note._datas.requests.NoteRequest;
import com.sendistudio.base.domain.note._datas.responses.NoteOptionsResponse;
import com.sendistudio.base.domain.note._datas.responses.NoteResponse;
import com.sendistudio.base.domain.note.services.NoteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

/*
 * Reference CRUD module (delete domain/note, its migration and its tag when the project starts). Writes are rate
 * limited; every call passes the caller's id to the service, which scopes all queries by owner.
 */
@RestController
@RequestMapping("/api/v1/notes")
@RequiredArgsConstructor
@ApiTokenHeader
@Tag(name = ScalarTagConst.NOTES)
public class NoteController {

    private final NoteService noteService;

    @GetMapping
    @ApiPageParams
    @ApiSortParams
    @Operation(summary = "List my notes")
    public ResponseEntity<DataPaginationResponse<List<NoteResponse>>> list(
            @Parameter(hidden = true) @AuthenticationPrincipal UserModel user,
            @Valid @ParameterObject @ModelAttribute NoteFilterRequest filter,
            @PageParams(maxSize = 50) PagingModel paging,
            @SortParams(defaultSortBy = "created_at", defaultDirection = SortDirectionEnum.DESC,
                    allowedFields = { "title", "created_at", "updated_at" }) SortingModel sorting) {
        PageResultModel<NoteResponse> page = noteService.list(user.id(), filter, paging, sorting);
        return ResponseEntity.ok(DataPaginationResponse.ok("Notes retrieved", page.items(), page.meta()));
    }

    @GetMapping("/options")
    @Operation(summary = "Note form options", description = "Dropdown choices generated from the enums.")
    public ResponseEntity<DataResponse<NoteOptionsResponse>> options() {
        return ResponseEntity.ok(DataResponse.ok("Note options retrieved", noteService.options()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Note detail")
    public ResponseEntity<DataResponse<NoteResponse>> detail(
            @Parameter(hidden = true) @AuthenticationPrincipal UserModel user,
            @PathVariable @Positive Long id) {
        return ResponseEntity.ok(DataResponse.ok("Note retrieved", noteService.detail(user.id(), id)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RateLimited(requests = 30)
    @Operation(summary = "Create a note")
    public ResponseEntity<DataResponse<NoteResponse>> create(
            @Parameter(hidden = true) @AuthenticationPrincipal UserModel user,
            @Valid @RequestBody NoteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(DataResponse.ok("Note created", noteService.create(user.id(), request)));
    }

    @PutMapping("/{id}")
    @RateLimited(requests = 30)
    @Operation(summary = "Replace a note", description = "Full replace: a field left out is cleared.")
    public ResponseEntity<DataResponse<NoteResponse>> update(
            @Parameter(hidden = true) @AuthenticationPrincipal UserModel user,
            @PathVariable @Positive Long id,
            @Valid @RequestBody NoteRequest request) {
        return ResponseEntity.ok(DataResponse.ok("Note updated", noteService.update(user.id(), id, request)));
    }

    @DeleteMapping("/{id}")
    @RateLimited(requests = 30)
    @Operation(summary = "Delete a note")
    public ResponseEntity<WebResponse> delete(
            @Parameter(hidden = true) @AuthenticationPrincipal UserModel user,
            @PathVariable @Positive Long id) {
        noteService.delete(user.id(), id);
        return ResponseEntity.ok(new WebResponse(true, "Note deleted"));
    }
}
