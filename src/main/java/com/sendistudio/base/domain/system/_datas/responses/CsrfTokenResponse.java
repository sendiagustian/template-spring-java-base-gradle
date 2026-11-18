package com.sendistudio.base.domain.system._datas.responses;

import io.swagger.v3.oas.annotations.media.Schema;

public record CsrfTokenResponse(
        @Schema(description = "Header to send the token in", example = "X-XSRF-TOKEN") String headerName,
        @Schema(description = "Token value; also set as the XSRF-TOKEN cookie") String token) {
}
