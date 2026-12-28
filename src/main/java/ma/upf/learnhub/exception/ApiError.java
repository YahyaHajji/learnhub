package ma.upf.learnhub.exception;

import java.time.Instant;

/** The JSON body of every error response. */
public record ApiError(Instant timestamp, int status, String error, String message, String path) {}
