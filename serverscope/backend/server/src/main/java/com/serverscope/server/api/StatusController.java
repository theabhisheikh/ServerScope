package com.serverscope.server.api;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
public class StatusController {

    private final JdbcTemplate jdbcTemplate;

    public StatusController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/api/status")
    public Map<String, Object> status() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "ok");
        result.put("timestamp", OffsetDateTime.now().toString());

        try {
            Integer one = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            result.put("dbStatus", (one != null && one == 1) ? "up" : "unknown");
        } catch (Exception e) {
            result.put("dbStatus", "down");
            result.put("dbError", e.getMessage());
        }

        return result;
    }
}
