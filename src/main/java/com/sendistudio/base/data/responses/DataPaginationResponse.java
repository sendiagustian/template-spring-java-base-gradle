package com.sendistudio.base.data.responses;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.sendistudio.base.data.models.PagingModel;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonPropertyOrder({ "success", "message", "data", "meta" })
public class DataPaginationResponse<T> extends WebResponse {
    private @Nullable T data;
    private @Nullable PagingModel meta;

    public DataPaginationResponse(boolean success, @Nullable String message, @Nullable T data,
            @Nullable PagingModel meta) {
        super(success, message);
        this.data = data;
        this.meta = meta;
    }

    public static <T> DataPaginationResponse<T> ok(String message, T data, PagingModel meta) {
        return new DataPaginationResponse<>(true, message, data, meta);
    }
}
