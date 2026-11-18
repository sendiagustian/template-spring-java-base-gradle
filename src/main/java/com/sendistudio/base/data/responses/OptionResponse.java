package com.sendistudio.base.data.responses;

import java.util.Arrays;
import java.util.List;

import com.sendistudio.base.app.converters.ValueEnum;

import io.swagger.v3.oas.annotations.media.Schema;

/** One dropdown choice, built from a {@link ValueEnum} so the frontend never keeps its own copy of the list. */
public record OptionResponse(
        @Schema(description = "Value to send back to the API", example = "published") String value,
        @Schema(description = "Text to display", example = "Published") String label) {

    public static List<OptionResponse> of(ValueEnum[] constants) {
        return Arrays.stream(constants).map(constant -> new OptionResponse(constant.value(), constant.label())).toList();
    }
}
