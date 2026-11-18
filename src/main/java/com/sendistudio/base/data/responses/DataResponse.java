package com.sendistudio.base.data.responses;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonPropertyOrder({ "success", "message", "data" })
public class DataResponse<T> extends WebResponse {
    private @Nullable T data;

    public DataResponse(boolean success, @Nullable String message, @Nullable T data) {
        super(success, message);
        this.data = data;
    }

    public static <T> DataResponse<T> ok(String message, T data) {
        return new DataResponse<>(true, message, data);
    }
}
