package org.example.demo.services.gw2.json;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonTest {

    @Test
    void parsesObjectsArraysAndScalars() {
        Object parsed = Json.parse("""
                {"a": [1, 2, {"b": "x"}], "c": true, "d": null, "e": 1.5}
                """);

        Map<String, Object> object = Json.asObject(parsed);
        List<Object> array = Json.asArray(object.get("a"));

        assertEquals(3, array.size());
        assertEquals(1L, array.get(0));
        assertEquals("x", Json.string(Json.asObject(array.get(2)), "b"));
        assertEquals(Boolean.TRUE, object.get("c"));
        assertNull(object.get("d"));
        assertTrue(object.get("e") instanceof Double);
    }

    @Test
    void decodesEscapes() {
        Object parsed = Json.parse("\"line\\nquote\\\"unicode\\u00e9\"");

        assertEquals("line\nquote\"unicodeé", parsed);
    }

    @Test
    void rejectsMalformedJson() {
        assertThrows(JsonException.class, () -> Json.parse("{\"a\":1"));
        assertThrows(JsonException.class, () -> Json.parse("[1,2,]"));
        assertThrows(JsonException.class, () -> Json.parse("{} trailing"));
        assertThrows(JsonException.class, () -> Json.parse(null));
    }
}
