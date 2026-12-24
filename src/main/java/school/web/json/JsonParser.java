package school.web.json;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reads one flat JSON object, for example {"title": "Physics", "capacity": 20}.
 * Values can be text, numbers, true, false or null. Nested objects and arrays are not needed.
 */
public final class JsonParser {
    private final String text;
    private int position;

    private JsonParser(String text) {
        this.text = text;
    }

    public static Map<String, Object> parseObject(String text) {
        JsonParser parser = new JsonParser(text);
        Map<String, Object> result = parser.readObject();
        parser.skipSpaces();
        if (parser.position != text.length()) {
            throw parser.error("unexpected text after the object");
        }
        return result;
    }

    private Map<String, Object> readObject() {
        Map<String, Object> result = new LinkedHashMap<>();
        expect('{');
        if (nextIs('}')) {
            position++;
            return result;
        }
        while (true) {
            skipSpaces();
            String key = readString();
            expect(':');
            if (result.containsKey(key)) {
                throw error("field \"" + key + "\" is repeated");
            }
            result.put(key, readValue());
            if (nextIs(',')) {
                position++;
            } else {
                expect('}');
                return result;
            }
        }
    }

    private Object readValue() {
        if (nextIs('"')) {
            return readString();
        }
        int start = position;
        while (position < text.length() && ",} \t\r\n".indexOf(text.charAt(position)) < 0) {
            position++;
        }
        String word = text.substring(start, position);
        switch (word) {
            case "true":
                return true;
            case "false":
                return false;
            case "null":
                return null;
            default:
                if (word.matches("-?(0|[1-9][0-9]{0,18})(\\.[0-9]{1,18})?")) {
                    return new BigDecimal(word);
                }
                position = start;
                throw error("text, a number, true, false or null is expected");
        }
    }

    private String readString() {
        expect('"');
        StringBuilder result = new StringBuilder();
        while (true) {
            char symbol = readChar();
            if (symbol == '"') {
                return result.toString();
            }
            if (symbol < ' ') {
                throw error("text contains a line break or a control character");
            }
            result.append(symbol == '\\' ? readEscape() : symbol);
        }
    }

    private char readEscape() {
        char symbol = readChar();
        return switch (symbol) {
            case '"', '\\', '/' -> symbol;
            case 'n' -> '\n';
            case 'r' -> '\r';
            case 't' -> '\t';
            case 'b' -> '\b';
            case 'f' -> '\f';
            case 'u' -> readUnicode();
            default -> throw error("unknown escape \\" + symbol);
        };
    }

    private char readUnicode() {
        int end = position + 4;
        if (end > text.length() || !text.substring(position, end).matches("[0-9a-fA-F]{4}")) {
            throw error("four hexadecimal digits are expected after \\u");
        }
        char symbol = (char) Integer.parseInt(text.substring(position, end), 16);
        position = end;
        return symbol;
    }

    private char readChar() {
        if (position >= text.length()) {
            throw error("the text ends too early");
        }
        return text.charAt(position++);
    }

    private boolean nextIs(char symbol) {
        skipSpaces();
        return position < text.length() && text.charAt(position) == symbol;
    }

    private void expect(char symbol) {
        if (!nextIs(symbol)) {
            throw error("'" + symbol + "' is expected");
        }
        position++;
    }

    private void skipSpaces() {
        while (position < text.length() && " \t\r\n".indexOf(text.charAt(position)) >= 0) {
            position++;
        }
    }

    private JsonException error(String message) {
        return new JsonException("Invalid JSON at position " + (position + 1) + ": " + message);
    }
}
