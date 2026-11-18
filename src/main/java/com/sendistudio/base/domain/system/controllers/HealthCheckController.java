package com.sendistudio.base.domain.system.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sendistudio.base.app.annotations.RateLimited;
import com.sendistudio.base.constants.ScalarTagConst;
import com.sendistudio.base.data.enums.ErrorCodeEnum;
import com.sendistudio.base.data.responses.WebResponse;
import com.sendistudio.base.domain.system.services.HealthCheckService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Tag(name = ScalarTagConst.HEALTH_CHECK)
public class HealthCheckController {

    private final HealthCheckService healthCheckService;

    @GetMapping("/service-check")
    @Operation(summary = "Service status")
    public ResponseEntity<WebResponse> serviceCheck() {
        return ResponseEntity.ok(new WebResponse(true, "Service is up and running"));
    }

    // public and touches the database, so it is limited
    @GetMapping("/database-check")
    @RateLimited(requests = 30)
    @Operation(summary = "Database connectivity")
    public ResponseEntity<WebResponse> databaseCheck() {
        if (healthCheckService.isDatabaseUp()) {
            return ResponseEntity.ok(new WebResponse(true, "Database is up and running"));
        }
        return ResponseEntity.status(503).body(WebResponse.error(ErrorCodeEnum.SERVICE_UNAVAILABLE,
                "Database is unreachable"));
    }
}
