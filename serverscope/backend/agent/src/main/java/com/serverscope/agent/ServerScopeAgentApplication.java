package com.serverscope.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the ServerScope agent.
 *
 * Phase 2 will add CLI handling, schedulers, and capture logic.
 */
@SpringBootApplication
public class ServerScopeAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServerScopeAgentApplication.class, args);
    }
}
