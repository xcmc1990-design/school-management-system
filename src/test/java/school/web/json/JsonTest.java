package school.web.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class JsonTest {

    @Test
    void readsAllKindsOfValues() {
        Map<String, Object> result = JsonParser.parseObject(
                " { \"name\" : \"Asha\", \"level\":10, \"active\": true, \"note\": null } ");
        assertEquals("Asha", result.get("name"));
        assertEquals(new BigDecimal("10"), result.get("level"));
        assertEquals(true, result.get("active"));
        assertTrue(result.containsKey("note"));
        assertTrue(JsonParser.parseObject("{}").isEmpty());
    }

    @Test
    void readsEscapedSymbols() {
        assertEquals("a\"b\\c\nd\u0416",
                JsonParser.parseObject("{\"t\": \"a\\\"b\\\\c\\nd\\u0416\"}").get("t"));
    }

    @Test
    void rejectsWrongJson() {
        List<String> wrong = Arrays.asList("", "[]", "{", "{\"a\"}", "{\"a\": }", "{\"a\": 1,}",
                "{\"a\": 01}", "{\"a\": 1} x", "{\"a\": \"b}", "{\"a\": 1, \"a\": 2}",
                "{\"a\": {}}", "{\"a\": \"\\u00zz\"}", "{a: 1}");
        for (String text : wrong) {
            assertThrows(JsonException.class, () -> JsonParser.parseObject(text));
        }
    }

    @Test
    void writesNestedData() {
        assertEquals("[{\"id\": 1}, {\"id\": null}]".replace("}, {", "},\n {"),
                JsonWriter.write(Arrays.asList(Map.of("id", 1),
                        java.util.Collections.singletonMap("id", null))));
    }

    @Test
    void writtenTextCanBeReadBack() {
        String text = "\"quotes\" \\ \t line\nend \u0001 Жанна";
        String json = JsonWriter.write(Map.of("text", text));
        assertEquals(text, JsonParser.parseObject(json).get("text"));
    }
}
