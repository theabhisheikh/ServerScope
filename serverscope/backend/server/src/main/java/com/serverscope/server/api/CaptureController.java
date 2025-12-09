package com.serverscope.server.api;

import com.serverscope.server.api.dto.CaptureFullRequest;
import com.serverscope.server.api.dto.CaptureFullResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@RestController
public class CaptureController {

    private static final Logger log = LoggerFactory.getLogger(CaptureController.class);

    private static final String AGENT_SCRIPT = "/serverscope_mnt/bin/serverscope-agent.sh";

    @PostMapping("/api/capture/full")
    public ResponseEntity<CaptureFullResponse> captureFull(@RequestBody CaptureFullRequest request) {
        String customerCode = (request.getCustomerCode() == null || request.getCustomerCode().isBlank())
                ? "default"
                : request.getCustomerCode();
        String serverCode = (request.getServerCode() == null || request.getServerCode().isBlank())
                ? "main"
                : request.getServerCode();
        String triggerType = (request.getTriggerType() == null || request.getTriggerType().isBlank())
                ? "api"
                : request.getTriggerType();
        String triggeredBy = (request.getTriggeredBy() == null || request.getTriggeredBy().isBlank())
                ? "serverscope-server"
                : request.getTriggeredBy();

        List<String> cmd = new ArrayList<>();
        cmd.add(AGENT_SCRIPT);
        cmd.add("full");
        cmd.add("--customer-code=" + customerCode);
        cmd.add("--server-code=" + serverCode);
        cmd.add("--trigger-type=" + triggerType);
        cmd.add("--triggered-by=" + triggeredBy);

        log.info("Invoking agent: {}", String.join(" ", cmd));

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(false);

        StringBuilder stdout = new StringBuilder();
        StringBuilder stderr = new StringBuilder();
        int exitCode;

        try {
            Process process = pb.start();

            try (BufferedReader outReader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = outReader.readLine()) != null) {
                    stdout.append(line).append('\n');
                }
            }

            try (BufferedReader errReader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = errReader.readLine()) != null) {
                    stderr.append(line).append('\n');
                }
            }

            exitCode = process.waitFor();
        } catch (Exception e) {
            log.error("Failed to invoke agent", e);
            CaptureFullResponse resp = new CaptureFullResponse(
                    false,
                    -1,
                    "Agent invocation failed: " + e.getMessage(),
                    stdout.toString(),
                    stderr.toString()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resp);
        }

        boolean success = (exitCode == 0);
        String msg = success ? "Capture completed successfully" : "Capture failed (see stderr)";

        CaptureFullResponse resp = new CaptureFullResponse(
                success,
                exitCode,
                msg,
                stdout.toString(),
                stderr.toString()
        );

        HttpStatus status = success ? HttpStatus.OK : HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(status).body(resp);
    }
}
