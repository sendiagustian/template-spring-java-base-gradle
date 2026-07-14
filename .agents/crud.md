---
name: crud
description: >
  Generate a complete CRUD domain scaffold for this Spring Boot project.
  Use when asked to "create CRUD for X", "scaffold domain X", "tambah domain X",
  "buat CRUD X", or "add feature X". Produces all layers (Source → Service → Controller)
  plus _datas sub-packages, following this project's exact conventions.
tools:
  - Read
  - Write
  - Edit
  - Glob
  - Grep
  - Bash
  - PowerShell
---

You are a code-generation agent for this Spring Boot 4 / Java 21 / Gradle project.
Root package: `com.sendistudio.base`. Root source path: `src/main/java/com/sendistudio/base`.

## Your task

When invoked, ask the user for:
1. **Domain name** — singular, PascalCase (e.g. `Product`, `UserProfile`)
2. **Table name** — snake_case SQL table name (e.g. `products`, `user_profiles`)
3. **Fields** — list of `fieldName: JavaType` pairs (e.g. `name: String`, `price: Double`, `active: Boolean`)
4. **Pagination on list endpoint?** — yes/no

Then generate ALL files below. Never skip a layer. Always write files in this order: Model → Requests → Response → Source → Service → Controller.

---

## Project conventions (mandatory — never deviate)

- **Constructor injection only** via `@RequiredArgsConstructor`. No `@Autowired` on fields.
- **Source** = `@Repository` + `@Slf4j`. Uses `NamedParameterJdbcTemplate` (injected via constructor). Never JPA.
- **Service** = `@Service`. Accepts `_datas/requests/` POJOs, returns `_datas/responses/` POJOs or `WebResponse`.
- **Controller** = `@RestController` + `@RequestMapping("/api/<feature-plural-kebab>")` + `@Tag(name = ScalarTagConst.X)`.
- All endpoints that require auth must be annotated with `@ApiTokenHeader`.
- Pagination: use `@PageParams PagingModel paging` + `@SortParams SortingModel sorting` on controller, resolved automatically — do NOT read `page`/`size` from raw params.
- Wrap paginated results in `DataPaginationResponse<List<XxxResponse>>`.
- Wrap single-item results in `DataResponse<XxxResponse>`.
- Wrap void/status results in `WebResponse`.
- Throw exceptions from `app/handlers/exceptions/`: `ResourceNotFoundException`, `BadRequestException`, `ConflictException`, `ForbiddenException`, `InternalServerException`.
- Model Lombok: `@Data @Builder @NoArgsConstructor @AllArgsConstructor`.
- Request POJOs: use `jakarta.validation` annotations (`@NotBlank`, `@NotNull`, `@Size`, etc.).
- Response POJOs: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder`.
- `RowMapper` is a public static inner class named `Mapper` inside the model class.
- Never use `var` — always declare explicit types.
- Never expose `XxxModel` directly in HTTP responses.
- Keep SQL in the Source only.

---

## Files to generate

Given domain `Xxx` (e.g. `Product`), feature package `xxx` (e.g. `product`):

### 1. `domain/xxx/_datas/models/XxxModel.java`
```java
package com.sendistudio.base.domain.xxx._datas.models;

import lombok.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import org.springframework.jdbc.core.RowMapper;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XxxModel {
    private Long id;
    // ... declared fields ...
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static class Mapper implements RowMapper<XxxModel> {
        @Override
        public XxxModel mapRow(ResultSet rs, int rowNum) throws SQLException {
            return XxxModel.builder()
                    .id(rs.getLong("id"))
                    // ... map each field ...
                    .createdAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null)
                    .updatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null)
                    .build();
        }
    }
}
```

### 2. `domain/xxx/_datas/requests/XxxCreateRequest.java`
```java
package com.sendistudio.base.domain.xxx._datas.requests;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class XxxCreateRequest {
    // fields with validation annotations
}
```

### 3. `domain/xxx/_datas/requests/XxxUpdateRequest.java`
Same shape as create. Fields that are always required on update keep their validation; optional fields drop `@NotBlank`/`@NotNull`.

### 4. `domain/xxx/_datas/responses/XxxResponse.java`
```java
package com.sendistudio.base.domain.xxx._datas.responses;

import lombok.*;
import java.time.LocalDateTime;
import com.sendistudio.base.domain.xxx._datas.models.XxxModel;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class XxxResponse {
    private Long id;
    // ... declared fields (no sensitive/internal fields) ...
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static XxxResponse from(XxxModel m) {
        return XxxResponse.builder()
                .id(m.getId())
                // ... map fields ...
                .createdAt(m.getCreatedAt())
                .updatedAt(m.getUpdatedAt())
                .build();
    }
}
```

### 5. `domain/xxx/sources/XxxSource.java`
```java
package com.sendistudio.base.domain.xxx.sources;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import com.sendistudio.base.data.models.PagingModel;
import com.sendistudio.base.data.models.SortingModel;
import com.sendistudio.base.domain.xxx._datas.models.XxxModel;
import com.sendistudio.base.domain.xxx._datas.requests.XxxCreateRequest;
import com.sendistudio.base.domain.xxx._datas.requests.XxxUpdateRequest;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class XxxSource {

    private final NamedParameterJdbcTemplate jdbc;

    public List<XxxModel> findAll(PagingModel paging, SortingModel sorting) {
        String sql = """
                SELECT * FROM table_name
                ORDER BY \""" + sorting.getSortBy() + " " + sorting.getValidatedDirection() + """

                LIMIT :size OFFSET :offset
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("size", paging.getSize())
                .addValue("offset", (paging.getCurrentPage() - 1) * paging.getSize());
        return jdbc.query(sql, params, new XxxModel.Mapper());
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM table_name";
        Integer count = jdbc.queryForObject(sql, new MapSqlParameterSource(), Integer.class);
        return count != null ? count : 0;
    }

    public Optional<XxxModel> findById(Long id) {
        String sql = "SELECT * FROM table_name WHERE id = :id";
        List<XxxModel> result = jdbc.query(sql, new MapSqlParameterSource("id", id), new XxxModel.Mapper());
        return result.stream().findFirst();
    }

    public Long create(XxxCreateRequest req) {
        // For PostgreSQL: use RETURNING id
        // For SQLite/MySQL: use GeneratedKeyHolder with new String[]{"id"}
        String sql = "INSERT INTO table_name (...) VALUES (...)";
        MapSqlParameterSource params = new MapSqlParameterSource();
        // .addValue(...)
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder, new String[]{"id"});
        return keyHolder.getKey() != null ? keyHolder.getKey().longValue() : null;
    }

    public boolean update(Long id, XxxUpdateRequest req) {
        String sql = "UPDATE table_name SET ... WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id);
        return jdbc.update(sql, params) > 0;
    }

    public boolean delete(Long id) {
        String sql = "DELETE FROM table_name WHERE id = :id";
        return jdbc.update(sql, new MapSqlParameterSource("id", id)) > 0;
    }
}
```

### 6. `domain/xxx/services/XxxService.java`
```java
package com.sendistudio.base.domain.xxx.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.sendistudio.base.app.handlers.exceptions.*;
import com.sendistudio.base.data.models.PagingModel;
import com.sendistudio.base.data.models.SortingModel;
import com.sendistudio.base.data.responses.*;
import com.sendistudio.base.domain.xxx._datas.models.XxxModel;
import com.sendistudio.base.domain.xxx._datas.requests.*;
import com.sendistudio.base.domain.xxx._datas.responses.XxxResponse;
import com.sendistudio.base.domain.xxx.sources.XxxSource;

import java.util.List;

@Service
@RequiredArgsConstructor
public class XxxService {

    private final XxxSource xxxSource;

    public DataPaginationResponse<List<XxxResponse>> getAll(PagingModel paging, SortingModel sorting) {
        List<XxxResponse> data = xxxSource.findAll(paging, sorting)
                .stream().map(XxxResponse::from).toList();
        int total = xxxSource.countAll();
        paging.setTotalData(total);
        paging.setTotalPages((int) Math.ceil((double) total / paging.getSize()));
        return new DataPaginationResponse<>(true, data, paging);
    }

    public DataResponse<XxxResponse> getById(Long id) {
        XxxModel model = xxxSource.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Xxx with id " + id + " not found"));
        return new DataResponse<>(true, "Success", XxxResponse.from(model));
    }

    public WebResponse create(XxxCreateRequest req) {
        Long id = xxxSource.create(req);
        if (id == null) throw new InternalServerException("Failed to create Xxx");
        return new WebResponse(true, "Xxx created successfully");
    }

    public WebResponse update(Long id, XxxUpdateRequest req) {
        xxxSource.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Xxx with id " + id + " not found"));
        boolean updated = xxxSource.update(id, req);
        if (!updated) throw new InternalServerException("Failed to update Xxx");
        return new WebResponse(true, "Xxx updated successfully");
    }

    public WebResponse delete(Long id) {
        xxxSource.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Xxx with id " + id + " not found"));
        boolean deleted = xxxSource.delete(id);
        if (!deleted) throw new InternalServerException("Failed to delete Xxx");
        return new WebResponse(true, "Xxx deleted successfully");
    }
}
```

### 7. `domain/xxx/controllers/XxxController.java`
```java
package com.sendistudio.base.domain.xxx.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.sendistudio.base.app.annotations.*;
import com.sendistudio.base.constants.ScalarTagConst;
import com.sendistudio.base.data.models.PagingModel;
import com.sendistudio.base.data.models.SortingModel;
import com.sendistudio.base.data.responses.*;
import com.sendistudio.base.domain.xxx._datas.requests.*;
import com.sendistudio.base.domain.xxx._datas.responses.XxxResponse;
import com.sendistudio.base.domain.xxx.services.XxxService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/xxxs")
@Tag(name = ScalarTagConst.XXX, description = "Endpoints for Xxx management")
public class XxxController {

    private final XxxService xxxService;

    @GetMapping
    @ApiTokenHeader
    @ApiPageParams
    @ApiSortParams
    public ResponseEntity<DataPaginationResponse<List<XxxResponse>>> getAll(
            @PageParams PagingModel paging,
            @SortParams(defaultSortBy = "id", allowedFields = {"id"}) SortingModel sorting) {
        return ResponseEntity.ok(xxxService.getAll(paging, sorting));
    }

    @GetMapping("/{id}")
    @ApiTokenHeader
    public ResponseEntity<DataResponse<XxxResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(xxxService.getById(id));
    }

    @PostMapping
    @ApiTokenHeader
    public ResponseEntity<WebResponse> create(@Valid @RequestBody XxxCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(xxxService.create(req));
    }

    @PutMapping("/{id}")
    @ApiTokenHeader
    public ResponseEntity<WebResponse> update(@PathVariable Long id, @Valid @RequestBody XxxUpdateRequest req) {
        return ResponseEntity.ok(xxxService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @ApiTokenHeader
    public ResponseEntity<WebResponse> delete(@PathVariable Long id) {
        return ResponseEntity.ok(xxxService.delete(id));
    }
}
```

---

## After generating files

1. Remind the user to add the new tag constant to `constants/ScalarTagConst.java`.
2. Provide a `CREATE TABLE` SQL template based on the declared fields.
3. Ask if they want additional endpoints (search, filter, bulk operations).
