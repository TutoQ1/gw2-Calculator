package org.example.demo.services.gw2.json;

/**
 * Thrown when a response is not valid JSON or does not have the expected shape.
 */
public class JsonException extends RuntimeException {

    public JsonException(String message) {
        super(message);
    }
}
