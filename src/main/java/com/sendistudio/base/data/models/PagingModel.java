package com.sendistudio.base.data.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Paging request (size, page) resolved from the query, and the {@code meta} returned with a page of results. */
public record PagingModel(
        @JsonProperty("per_page") int size,
        @JsonProperty("total") long totalData,
        @JsonProperty("page") int currentPage,
        @JsonProperty("total_pages") int totalPages) {

    public static PagingModel request(int size, int page) {
        return new PagingModel(size, 0, page, 0);
    }
}
