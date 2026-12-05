package org.example.demo.services.gw2.json;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal JSON reader used to talk to the Guild Wars 2 API.
 *
 * <p>Keeping this tiny parser inside the project avoids adding an automatic
 * module dependency (Gson/Jackson), which would break the modular {@code jlink}
 * image used by the packaging step.</p>
 */
public final class Json {

    private Json() {
    }

    public static Object parse(String text) {
        if (text == null) {
            throw new JsonException("JSON text is null");
        }
        Parser parser = new Parser(text);
        Object value = parser.parseValue();
        parser.skipWhitespace();
        if (!parser.isAtEnd()) {
            throw parser.error("Unexpected trailing characters");
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> asObject(Object value) {
        if (value instanceof Map<?, ?> map) {
            return (Map<String, Object>) map;
        }
        throw new JsonException("Expected a JSON object");
    }

    @SuppressWarnings("unchecked")
    public static List<Object> asArray(Object value) {
        if (value instanceof List<?> list) {
            return (List<Object>) list;
        }
        throw new JsonException("Expected a JSON array");
    }

    public static long asLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String text) {
            return Long.parseLong(text);
        }
        throw new JsonException("Expected a number");
    }

    public static String string(Map<String, Object> object, String key) {
        Object value = object.get(key);
        if (value instanceof String text) {
            return text;
        }
        throw new JsonException("Missing string field '" + key + "'");
    }

    public static String stringOr(Map<String, Object> object, String key, String fallback) {
        Object value = object.get(key);
        return value instanceof String text ? text : fallback;
    }

    public static long longValue(Map<String, Object> object, String key) {
        Object value = object.get(key);
        if (value instanceof Number number) {
            return number.longValue();
        }
        throw new JsonException("Missing number field '" + key + "'");
    }

    public static long longOr(Map<String, Object> object, String key, long fallback) {
        Object value = object.get(key);
        return value instanceof Number number ? number.longValue() : fallback;
    }

    public static boolean boolOr(Map<String, Object> object, String key, boolean fallback) {
        Object value = object.get(key);
        return value instanceof Boolean bool ? bool : fallback;
    }

    private static final class Parser {

        private final String text;
        private int index;

        private Parser(String text) {
            this.text = text;
        }

        private Object parseValue() {
            skipWhitespace();
            if (isAtEnd()) {
                throw error("Unexpected end of JSON");
            }

            char current = text.charAt(index);
            return switch (current) {
                case '{' -> parseObject();
                case '[' -> parseArray();
                case '"' -> parseString();
                case 't' -> parseLiteral("true", Boolean.TRUE);
                case 'f' -> parseLiteral("false", Boolean.FALSE);
                case 'n' -> parseLiteral("null", null);
                default -> {
                    if (current == '-' || (current >= '0' && current <= '9')) {
                        yield parseNumber();
                    }
                    throw error("Unexpected character '" + current + "'");
                }
            };
        }

        private Map<String, Object> parseObject() {
            expect('{');
            Map<String, Object> object = new LinkedHashMap<>();
            skipWhitespace();

            if (peek() == '}') {
                index++;
                return object;
            }

            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                Object value = parseValue();
                object.put(key, value);
                skipWhitespace();

                char separator = next();
                if (separator == '}') {
                    return object;
                }
                if (separator != ',') {
                    throw error("Expected ',' or '}' in object");
                }
            }
        }

        private List<Object> parseArray() {
            expect('[');
            List<Object> array = new ArrayList<>();
            skipWhitespace();

            if (peek() == ']') {
                index++;
                return array;
            }

            while (true) {
                array.add(parseValue());
                skipWhitespace();

                char separator = next();
                if (separator == ']') {
                    return array;
                }
                if (separator != ',') {
                    throw error("Expected ',' or ']' in array");
                }
            }
        }

        private String parseString() {
            expect('"');
            StringBuilder result = new StringBuilder();

            while (!isAtEnd()) {
                char current = text.charAt(index++);
                if (current == '"') {
                    return result.toString();
                }
                if (current == '\\') {
                    if (isAtEnd()) {
                        throw error("Unterminated escape sequence");
                    }
                    char escaped = text.charAt(index++);
                    switch (escaped) {
                        case '"' -> result.append('"');
                        case '\\' -> result.append('\\');
                        case '/' -> result.append('/');
                        case 'b' -> result.append('\b');
                        case 'f' -> result.append('\f');
                        case 'n' -> result.append('\n');
                        case 'r' -> result.append('\r');
                        case 't' -> result.append('\t');
                        case 'u' -> result.append(parseUnicodeEscape());
                        default -> throw error("Invalid escape sequence '\\" + escaped + "'");
                    }
                } else {
                    if (current < 0x20) {
                        throw error("Unescaped control character in string");
                    }
                    result.append(current);
                }
            }

            throw error("Unterminated string");
        }

        private char parseUnicodeEscape() {
            if (index + 4 > text.length()) {
                throw error("Incomplete unicode escape");
            }
            String hex = text.substring(index, index + 4);
            index += 4;
            try {
                return (char) Integer.parseInt(hex, 16);
            } catch (NumberFormatException exception) {
                throw error("Invalid unicode escape '" + hex + "'");
            }
        }

        private Object parseNumber() {
            int start = index;

            if (peek() == '-') {
                index++;
            }
            while (!isAtEnd() && Character.isDigit(text.charAt(index))) {
                index++;
            }

            boolean decimal = false;
            if (!isAtEnd() && text.charAt(index) == '.') {
                decimal = true;
                index++;
                while (!isAtEnd() && Character.isDigit(text.charAt(index))) {
                    index++;
                }
            }

            if (!isAtEnd() && (text.charAt(index) == 'e' || text.charAt(index) == 'E')) {
                decimal = true;
                index++;
                if (!isAtEnd() && (text.charAt(index) == '+' || text.charAt(index) == '-')) {
                    index++;
                }
                while (!isAtEnd() && Character.isDigit(text.charAt(index))) {
                    index++;
                }
            }

            String number = text.substring(start, index);
            try {
                if (decimal) {
                    return Double.valueOf(number);
                }
                return Long.valueOf(number);
            } catch (NumberFormatException exception) {
                throw error("Invalid number '" + number + "'");
            }
        }

        private Object parseLiteral(String literal, Object value) {
            if (!text.startsWith(literal, index)) {
                throw error("Invalid literal");
            }
            index += literal.length();
            return value;
        }

        private void skipWhitespace() {
            while (!isAtEnd()) {
                char current = text.charAt(index);
                if (current == ' ' || current == '\t' || current == '\n' || current == '\r') {
                    index++;
                } else {
                    return;
                }
            }
        }

        private void expect(char expected) {
            skipWhitespace();
            if (isAtEnd()) {
                throw error("Expected '" + expected + "' but reached the end");
            }
            char actual = text.charAt(index++);
            if (actual != expected) {
                throw error("Expected '" + expected + "' but found '" + actual + "'");
            }
        }

        private char peek() {
            if (isAtEnd()) {
                throw error("Unexpected end of JSON");
            }
            return text.charAt(index);
        }

        private char next() {
            if (isAtEnd()) {
                throw error("Unexpected end of JSON");
            }
            return text.charAt(index++);
        }

        private boolean isAtEnd() {
            return index >= text.length();
        }

        private JsonException error(String message) {
            return new JsonException(message + " at position " + index);
        }
    }
}
