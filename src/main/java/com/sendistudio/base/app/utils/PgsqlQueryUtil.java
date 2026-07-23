package com.sendistudio.base.app.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Component;

import com.sendistudio.base.data.models.PagingModel;
import com.sendistudio.base.data.models.SortingModel;
import com.sendistudio.base.data.responses.DataPaginationResponse;

import lombok.RequiredArgsConstructor;

/**
 * Standard JDBC access for the project. Named parameters ({@code :paramName} +
 * {@code Map<String, ?>}) are the only supported style, including for queries with
 * no filters at all (use the zero-arg overloads) — this keeps every source in the
 * codebase on one parameter binding style instead of mixing positional {@code ?}
 * and named placeholders.
 */
@Component
@RequiredArgsConstructor
public class PgsqlQueryUtil {
    private final NamedParameterJdbcTemplate namedJdbcTemplate;

    private static final Map<String, Object> NO_PARAMS = Map.of();

    // ========================================================================
    // SECTION 1: NAMED QUERY (":paramName")
    // Cocok untuk semua query, sederhana maupun kompleks/join:
    // "SELECT * FROM users WHERE email = :email"
    // ========================================================================

    public <T> List<T> queryForList(String sql, Map<String, ?> params, RowMapper<T> rowMapper) {
        return namedJdbcTemplate.query(Objects.requireNonNull(sql), params, Objects.requireNonNull(rowMapper));
    }

    public <T> List<T> queryForList(String sql, RowMapper<T> rowMapper) {
        return queryForList(sql, NO_PARAMS, rowMapper);
    }

    public <T> Optional<T> queryForObject(String sql, Map<String, ?> params, RowMapper<T> rowMapper) {
        try {
            T result = namedJdbcTemplate.queryForObject(Objects.requireNonNull(sql), params,
                    Objects.requireNonNull(rowMapper));
            return Optional.ofNullable(result);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public <T> Optional<T> queryForObject(String sql, RowMapper<T> rowMapper) {
        return queryForObject(sql, NO_PARAMS, rowMapper);
    }

    public int exec(String sql, Map<String, ?> params) {
        return namedJdbcTemplate.update(Objects.requireNonNull(sql), params);
    }

    public int[] batchExec(String sql, SqlParameterSource[] batchArgs) {
        return namedJdbcTemplate.batchUpdate(Objects.requireNonNull(sql), Objects.requireNonNull(batchArgs));
    }

    public int[] batchExec(String sql, Map<String, ?>[] batchArgs) {
        return namedJdbcTemplate.batchUpdate(Objects.requireNonNull(sql), Objects.requireNonNull(batchArgs));
    }

    public <T> T queryForValue(String sql, Map<String, ?> params, Class<T> requiredType) {
        return namedJdbcTemplate.queryForObject(
                Objects.requireNonNull(sql), params, Objects.requireNonNull(requiredType));
    }

    public <T> T query(String sql, Map<String, ?> params, ResultSetExtractor<T> extractor) {
        return namedJdbcTemplate.query(
                Objects.requireNonNull(sql), params, Objects.requireNonNull(extractor));
    }

    public List<Map<String, Object>> queryForMapList(String sql, Map<String, ?> params) {
        return namedJdbcTemplate.queryForList(Objects.requireNonNull(sql), params);
    }

    public List<Map<String, Object>> queryForMapList(String sql) {
        return queryForMapList(sql, NO_PARAMS);
    }

    public <T> List<T> queryForValueList(String sql, Map<String, ?> params, Class<T> elementType) {
        return namedJdbcTemplate.queryForList(
                Objects.requireNonNull(sql), params, Objects.requireNonNull(elementType));
    }

    // ========================================================================
    // SECTION 1.5: NAMED QUERY WITH SORTING
    // Query dengan named parameters dan sorting support
    // ========================================================================

    /**
     * Query for list with sorting support
     * @param sql Base SQL query (without ORDER BY)
     * @param params Named parameters referenced by the SQL (":paramName")
     * @param rowMapper Row mapper for results
     * @param sorting Sorting configuration (can be null)
     * @param columnMapping Map of field names to database column names (e.g., "createdAt" -> "created_at")
     */
    public <T> List<T> queryForList(String sql, Map<String, ?> params, RowMapper<T> rowMapper,
            SortingModel sorting, Map<String, String> columnMapping) {
        String finalSql = buildSqlWithSorting(sql, sorting, columnMapping);
        return namedJdbcTemplate.query(Objects.requireNonNull(finalSql), params, Objects.requireNonNull(rowMapper));
    }

    // ========================================================================
    // SECTION 2: SORTING UTILITIES
    // Helper methods untuk build ORDER BY clause
    // ========================================================================

    /**
     * Build SQL with ORDER BY clause from SortingModel
     * @param baseSql Base SQL query
     * @param sorting Sorting configuration
     * @param columnMapping Map of API field names to DB column names (null if no mapping needed)
     * @return SQL with ORDER BY appended if sorting is active
     */
    private String buildSqlWithSorting(String baseSql, SortingModel sorting, Map<String, String> columnMapping) {
        return buildSqlWithSorting(baseSql, sorting, columnMapping, "id");
    }

    private String buildSqlWithSorting(String baseSql, SortingModel sorting, Map<String, String> columnMapping,
            String stableSortColumn) {
        if (sorting == null || !sorting.isActive()) {
            return baseSql;
        }

        String requestedSort = sorting.getSortBy();
        String sortColumn = requestedSort;
        if (columnMapping != null && !columnMapping.isEmpty()) {
            sortColumn = columnMapping.get(requestedSort);
            if (sortColumn == null || sortColumn.isBlank()) {
                return baseSql;
            }
        }

        String direction = sorting.getValidatedDirection();
        if (stableSortColumn == null || stableSortColumn.isBlank()
                || sortColumn.equalsIgnoreCase(stableSortColumn)) {
            return baseSql + " ORDER BY " + sortColumn + " " + direction;
        }
        return baseSql + " ORDER BY " + sortColumn + " " + direction + ", " + stableSortColumn + " ASC";
    }

    // ========================================================================
    // SECTION 3: PAGINATION UTILITIES
    // ========================================================================

    /**
     * Generic Pagination Helper
     */
    public <T> DataPaginationResponse<List<T>> queryForPage(
            String baseSql, // Query SELECT data (tanpa LIMIT/OFFSET)
            String countSql, // Query SELECT COUNT(*)
            Map<String, ?> params, // Named parameters (":paramName") untuk WHERE clause
            RowMapper<T> rowMapper,
            int page, // Halaman saat ini (1, 2, 3...)
            int size // Jumlah data per halaman
    ) {
        return queryForPage(baseSql, countSql, params, rowMapper, page, size, null, null);
    }

    /**
     * Generic Pagination Helper with Sorting Support
     */
    public <T> DataPaginationResponse<List<T>> queryForPage(
            String baseSql, // Query SELECT data (tanpa LIMIT/OFFSET dan ORDER BY)
            String countSql, // Query SELECT COUNT(*)
            Map<String, ?> params, // Named parameters (":paramName") untuk WHERE clause
            RowMapper<T> rowMapper,
            int page, // Halaman saat ini (1, 2, 3...)
            int size, // Jumlah data per halaman
            SortingModel sorting, // Sorting configuration (can be null)
            Map<String, String> columnMapping // Field to column mapping (can be null)
    ) {
        return queryForPage(baseSql, countSql, params, rowMapper, page, size, sorting, columnMapping, "id");
    }

    /**
     * Pagination contract used by controller argument resolvers. The stable sort
     * column must be a trusted SQL identifier supplied by the source.
     */
    public <T> DataPaginationResponse<List<T>> queryForPage(
            String baseSql,
            String countSql,
            Map<String, ?> params,
            RowMapper<T> rowMapper,
            PagingModel paging,
            SortingModel sorting,
            Map<String, String> columnMapping,
            String stableSortColumn) {
        Objects.requireNonNull(paging);
        int page = paging.getCurrentPage() == null ? 1 : paging.getCurrentPage();
        int size = paging.getSize() == null ? 10 : paging.getSize();
        return queryForPage(baseSql, countSql, params, rowMapper, page, size,
                sorting, columnMapping, stableSortColumn);
    }

    private <T> DataPaginationResponse<List<T>> queryForPage(
            String baseSql,
            String countSql,
            Map<String, ?> params,
            RowMapper<T> rowMapper,
            int requestedPage,
            int requestedSize,
            SortingModel sorting,
            Map<String, String> columnMapping,
            String stableSortColumn) {
        int page = Math.max(requestedPage, 1);
        int size = Math.max(requestedSize, 1);
        // 1. Hitung Total Data Dulu
        Integer totalItems = namedJdbcTemplate.queryForObject(countSql, params, Integer.class);
        if (totalItems == null) totalItems = 0;

        // OPTIMASI: Kalau data kosong, langsung return list kosong.
        if (totalItems == 0) {
            PagingModel paging = new PagingModel(size, 0, 1, 1);
            return new DataPaginationResponse<>(true, List.of(), paging);
        }

        // 2. Hitung Total Halaman
        int totalPages = (int) Math.ceil((double) totalItems / size);
        if (totalPages < 1) totalPages = 1; // Minimal 1 halaman walau data 0

        // 3. LOGIC SMART RESET:
        // Jika user minta page 10, padahal cuma ada 2 page, paksa set ke page terakhir.
        if (page > totalPages) {
            page = totalPages;
        }
        // Jika user minta page 0 atau minus
        if (page < 1) {
            page = 1;
        }

        // 4. Baru Hitung Offset setelah page dipastikan aman
        int offset = (page - 1) * size;

        // 5. Build SQL with Sorting (jika ada) kemudian tambahkan LIMIT OFFSET
        String sqlWithSorting = buildSqlWithSorting(baseSql, sorting, columnMapping, stableSortColumn);
        String finalSql = sqlWithSorting + " LIMIT :pgLimit OFFSET :pgOffset";

        // 6. Gabungkan parameter asli dengan parameter limit & offset
        Map<String, Object> pagedParams = new HashMap<>(params);
        pagedParams.put("pgLimit", size);
        pagedParams.put("pgOffset", offset);

        // 7. Eksekusi Query Data
        List<T> content = namedJdbcTemplate.query(finalSql, pagedParams, rowMapper);

        // 8. Buat Object PagingModel
        PagingModel pagingResult = new PagingModel(size, totalItems, page, totalPages);

        // 9. Return Response Wrapper Status true, Data List, dan Paging Info
        return new DataPaginationResponse<>(true, content, pagingResult);
    }
}
