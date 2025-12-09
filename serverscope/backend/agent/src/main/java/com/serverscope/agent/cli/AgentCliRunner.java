package com.serverscope.agent.cli;

import com.serverscope.agent.capture.FullCaptureService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * CLI entry for agent.
 *
 * Usage (via wrapper script):
 *   serverscope-agent.sh full --customer-code=... --server-code=... --trigger-type=api --triggered-by=serverscope-server
 *
 * If no args are provided, the agent simply starts and stays idle (for future job polling).
 */
@Component
public class AgentCliRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AgentCliRunner.class);

    private final FullCaptureService fullCaptureService;

    public AgentCliRunner(FullCaptureService fullCaptureService) {
        this.fullCaptureService = fullCaptureService;
    }

    @Override
    public void run(String... args) throws Exception {
        if (args == null || args.length == 0) {
            log.info("ServerScope agent started with no CLI command (idle mode for future scheduling).");
            return;
        }

        String command = args[0];
        if ("full".equalsIgnoreCase(command)) {
            Map<String, String> opts = parseOptions(args);
            String customerCode = opts.get("customer-code");
            String serverCode = opts.get("server-code");
            String triggerType = opts.get("trigger-type");
            String triggeredBy = opts.get("triggered-by");

            log.info("Starting full capture: customerCode={}, serverCode={}, triggerType={}, triggeredBy={}",
                    customerCode, serverCode, triggerType, triggeredBy);

            boolean ok = fullCaptureService.runFullCapture(customerCode, serverCode, triggerType, triggeredBy);
            if (!ok) {
                System.exit(1);
            } else {
                System.exit(0);
            }
        } else {
            log.error("Unknown command: {}", command);
            System.err.println("Unknown command: " + command);
            System.err.println("Usage: serverscope-agent.sh full --customer-code=<code> --server-code=<code> [--trigger-type=api] [--triggered-by=serverscope-server]");
            System.exit(1);
        }
    }

    private Map<String, String> parseOptions(String[] args) {
        Map<String, String> map = new HashMap<>();
        for (int i = 1; i < args.length; i++) {
            String token = args[i];
            if (!token.startsWith("--")) continue;
            token = token.substring(2);
            String key;
            String value;
            int eq = token.indexOf('=');
            if (eq > 0) {
                key = token.substring(0, eq);
                value = token.substring(eq + 1);
            } else {
                key = token;
                if (i + 1 < args.length && !args[i + 1].startsWith("--")) {
                    value = args[++i];
                } else {
                    value = null;
                }
            }
            map.put(key, value);
        }
        return map;
    }
}
