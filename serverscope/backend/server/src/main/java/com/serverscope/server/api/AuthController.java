package com.serverscope.server.api;

import com.serverscope.server.api.dto.LoginRequest;
import com.serverscope.server.api.dto.LoginResponse;
import com.serverscope.server.config.ServerScopeConfig;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {

    private final ServerScopeConfig config;

    public AuthController(ServerScopeConfig config) {
        this.config = config;
    }

    @PostMapping("/api/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        if (request == null ||
                isBlank(request.getUsername()) ||
                isBlank(request.getPassword())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new LoginResponse(false, "Username and password are required."));
        }

        String configuredUser = config.getUiUsername();
        String configuredPass = config.getUiPassword();

        if (request.getUsername().equals(configuredUser) &&
                request.getPassword().equals(configuredPass)) {
            return ResponseEntity.ok(new LoginResponse(true, "OK"));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new LoginResponse(false, "Invalid credentials."));
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
