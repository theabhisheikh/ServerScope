package com.serverscope.server.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Report endpoints will be fully implemented in Phase 6.
 */
@RestController
public class ReportsController {

    @PostMapping("/api/report/basic")
    public ResponseEntity<Map<String, Object>> basicReport() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(Map.of("error", "report_not_implemented_yet"));
    }
}
