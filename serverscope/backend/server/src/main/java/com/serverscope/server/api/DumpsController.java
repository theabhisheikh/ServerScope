package com.serverscope.server.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Dump export/import will be implemented in Phase 5.
 */
@RestController
public class DumpsController {

    @PostMapping("/api/dump/export")
    public ResponseEntity<Map<String, Object>> exportDump() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(Map.of("error", "dump_export_not_implemented_yet"));
    }

    @PostMapping("/api/dump/import")
    public ResponseEntity<Map<String, Object>> importDump() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(Map.of("error", "dump_import_not_implemented_yet"));
    }
}
