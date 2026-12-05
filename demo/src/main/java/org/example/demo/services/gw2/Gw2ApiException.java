package org.example.demo.services.gw2;

/**
 * Raised when the Guild Wars 2 API cannot be reached or returns an error.
 */
public class Gw2ApiException extends Exception {

    private final int statusCode;

    public Gw2ApiException(String message) {
        this(message, 0, null);
    }

    public Gw2ApiException(String message, Throwable cause) {
        this(message, 0, cause);
    }

    public Gw2ApiException(String message, int statusCode) {
        this(message, statusCode, null);
    }

    public Gw2ApiException(String message, int statusCode, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }

    public int statusCode() {
        return statusCode;
    }

    public boolean isNotFound() {
        return statusCode == 404;
    }
}
