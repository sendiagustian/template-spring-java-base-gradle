package com.sendistudio.base.domain.system.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sendistudio.base.app.annotations.RateLimited;
import com.sendistudio.base.constants.ScalarTagConst;
import com.sendistudio.base.data.responses.DataResponse;
import com.sendistudio.base.domain.system._datas.responses.CsrfTokenResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

/*
 * Framework endpoint without a service: Spring Security resolves the token for the current request. Browsers can
 * read the XSRF-TOKEN cookie instead; clients without cookie support (mobile, scripts) call this first.
 */
@RestController
@RequestMapping("/api")
@Tag(name = ScalarTagConst.SECURITY)
public class CsrfTokenController {

    @GetMapping("/csrf-token")
    @RateLimited(requests = 60)
    @Operation(summary = "CSRF token", description = "Send the token in the X-XSRF-TOKEN header of every "
            + "POST, PUT, PATCH and DELETE request, together with the XSRF-TOKEN cookie set by this call.")
    public ResponseEntity<DataResponse<CsrfTokenResponse>> csrfToken(@Parameter(hidden = true) CsrfToken token) {
        return ResponseEntity.ok(DataResponse.ok("CSRF token issued",
                new CsrfTokenResponse(token.getHeaderName(), token.getToken())));
    }
}
