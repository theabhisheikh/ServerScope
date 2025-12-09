package com.serverscope.server.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.time.Instant;

@Service
public class BootstrapService {

    private static final Logger log = LoggerFactory.getLogger(BootstrapService.class);

    private final JdbcTemplate jdbcTemplate;

    public BootstrapService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void bootstrapIfNeeded() {
        try {
            Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM ss_customer", Long.class);
            if (count != null && count > 0) {
                return; // already bootstrapped
            }
        } catch (Exception e) {
            log.warn("Unable to count ss_customer during bootstrap: {}", e.getMessage());
            return;
        }

        String customerCode = env("SERVERSCOPE_CUSTOMER_CODE", "default");
        String customerName = env("SERVERSCOPE_CUSTOMER_NAME", customerCode);

        String serverCode = env("SERVERSCOPE_SERVER_CODE", "main");
        String serverName = env("SERVERSCOPE_SERVER_NAME", serverCode);

        String hostname = detectHostname(serverName);
        String ipPrivate = detectPrivateIp();

        log.info("Bootstrapping initial customer/server: customerCode={}, customerName={}, serverCode={}, serverName={}",
                customerCode, customerName, serverCode, serverName);

        try {
            Long customerId = jdbcTemplate.queryForObject(
                    "INSERT INTO ss_customer (ip_address_private, ip_address_public, code, name, description, created_at, updated_at) " +
                            "VALUES (NULL, NULL, ?, ?, NULL, NOW(), NOW()) RETURNING id",
                    Long.class,
                    customerCode,
                    customerName
            );

            jdbcTemplate.update(
                    "INSERT INTO ss_server (customer_id, code, hostname, ip_address_private, ip_address_public, environment, created_at, updated_at) " +
                            "VALUES (?, ?, ?, ?, NULL, NULL, NOW(), NOW())",
                    customerId,
                    serverCode,
                    hostname,
                    ipPrivate
            );
        } catch (Exception e) {
            log.warn("Bootstrap insert failed: {}", e.getMessage());
        }
    }

    private String env(String key, String defaultValue) {
        String v = System.getenv(key);
        if (v == null || v.trim().isEmpty()) return defaultValue;
        return v.trim();
    }

    private String detectHostname(String fallback) {
        try {
            String envOverride = System.getenv("SERVERSCOPE_SERVER_NAME");
            if (envOverride != null && !envOverride.trim().isEmpty()) {
                return envOverride.trim();
            }
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return fallback;
        }
    }

    private String detectPrivateIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return null;
        }
    }
}
