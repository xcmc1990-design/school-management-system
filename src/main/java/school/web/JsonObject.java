package school.web;

import java.util.LinkedHashMap;
import java.util.Map;

/** Builds a JSON object that keeps the order of its fields. */
final class JsonObject {
    private final Map<String, Object> fields = new LinkedHashMap<>();

    JsonObject add(String name, Object value) {
        fields.put(name, value);
        return this;
    }

    Map<String, Object> build() {
        return fields;
    }
}
