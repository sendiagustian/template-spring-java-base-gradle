package com.sendistudio.base.data.responses;

import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.sendistudio.base.data.enums.ErrorCodeEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/*
 * Base response envelope: {success, code, message, data, meta, errors}. Null fields are omitted.
 */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({ "success", "code", "message", "errors" })
public class WebResponse {
    private boolean success;

    @Schema(description = "Machine-readable error code; only present on errors", example = "validation_failed")
    private @Nullable ErrorCodeEnum code;

    @Schema(description = "Human-readable message")
    private @Nullable String message;

    @Schema(description = "Present on validation failures: messages per snake_case field name",
            example = "{\"title\": [\"must not be blank\"]}")
    private @Nullable Map<String, List<String>> errors;

    public WebResponse(boolean success, @Nullable String message) {
        this.success = success;
        this.message = message;
    }

    public static WebResponse error(ErrorCodeEnum code, String message) {
        WebResponse response = new WebResponse(false, message);
        response.setCode(code);
        return response;
    }

    public static WebResponse error(ErrorCodeEnum code) {
        return error(code, code.getDefaultMessage());
    }

    public static WebResponse validationFailed(Map<String, List<String>> errors) {
        WebResponse response = error(ErrorCodeEnum.VALIDATION_FAILED);
        response.setErrors(errors);
        return response;
    }
}
