package in.codekerdos.reconciliation.exception;

import java.time.Instant;

public record ApiError(Instant timestamp, int status, String message, String path) {}
