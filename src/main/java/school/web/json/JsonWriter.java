package school.web.json;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

/** Converts maps, collections, text, numbers and booleans to JSON. */
public final class JsonWriter {
    private JsonWriter() {
    }

    public static String write(Object value) {
        if (value == null || value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        if (value instanceof Map<?, ?> map) {
            return map.entrySet().stream()
                    .map(entry -> quote(entry.getKey().toString()) + ": " + write(entry.getValue()))
                    .collect(Collectors.joining(", ", "{", "}"));
        }
        if (value instanceof Collection<?> items) {
            return items.stream().map(JsonWriter::write)
                    .collect(Collectors.joining(",\n ", "[", "]"));
        }
        return quote(value.toString());
    }

    private static String quote(String text) {
        StringBuilder result = new StringBuilder("\"");
        for (char symbol : text.toCharArray()) {
            switch (symbol) {
                case '"' -> result.append("\\\"");
                case '\\' -> result.append("\\\\");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");
                default -> {
                    if (symbol < ' ') {
                        result.append(String.format("\\u%04x", (int) symbol));
                    } else {
                        result.append(symbol);
                    }
                }
            }
        }
        return result.append('"').toString();
    }
}
