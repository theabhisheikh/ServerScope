package com.serverscope.server.api.dto;

public class CaptureFullResponse {

    private boolean success;
    private int exitCode;
    private String message;
    private String stdout;
    private String stderr;

    public CaptureFullResponse(boolean success, int exitCode, String message, String stdout, String stderr) {
        this.success = success;
        this.exitCode = exitCode;
        this.message = message;
        this.stdout = stdout;
        this.stderr = stderr;
    }

    public boolean isSuccess() {
        return success;
    }

    public int getExitCode() {
        return exitCode;
    }

    public String getMessage() {
        return message;
    }

    public String getStdout() {
        return stdout;
    }

    public String getStderr() {
        return stderr;
    }
}
