package school.web;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import school.models.AssessmentType;
import school.validation.InputRules;
import school.web.json.JsonException;
import school.web.json.JsonParser;

/** The JSON object sent by the client. Every field is checked before it is used. */
public class RequestBody {
    private static final int MAX_LENGTH = 10_000;

    private final Map<String, Object> fields;

    RequestBody(Map<String, Object> fields) {
        this.fields = fields;
    }

    public static RequestBody read(HttpServletRequest request) throws IOException {
        String contentType = request.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("application/json")) {
            throw new RequestException(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                    "Send the data as JSON (Content-Type: application/json).");
        }
        try {
            return new RequestBody(JsonParser.parseObject(readText(request)));
        } catch (JsonException exception) {
            throw badRequest(exception.getMessage());
        }
    }

    public String getName(String field) {
        String value = getString(field);
        if (!InputRules.isName(value)) {
            throw badRequest("\"" + field + "\" must contain letters only, up to "
                    + InputRules.MAX_TEXT_LENGTH + " characters.");
        }
        return value;
    }

    public String getText(String field) {
        String value = getString(field);
        if (!InputRules.isText(value)) {
            throw badRequest("\"" + field + "\" must contain 1 to "
                    + InputRules.MAX_TEXT_LENGTH + " characters.");
        }
        return value;
    }

    public int getId(String field) {
        return getInt(field, 1, Integer.MAX_VALUE);
    }

    public int getInt(String field, int min, int max) {
        if (fields.get(field) instanceof BigDecimal number) {
            try {
                int value = number.intValueExact();
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (ArithmeticException ignored) {
                // The message below explains what to send.
            }
        }
        throw badRequest("\"" + field + "\" must be a whole number from " + min
                + " to " + max + ".");
    }

    public AssessmentType getAssessmentType(String field) {
        String value = getString(field);
        return Arrays.stream(AssessmentType.values())
                .filter(type -> type.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> badRequest("\"" + field + "\" must be one of "
                        + Arrays.toString(AssessmentType.values()) + "."));
    }

    private String getString(String field) {
        if (fields.get(field) instanceof String value) {
            return value.trim();
        }
        throw badRequest("\"" + field + "\" is required and must be text.");
    }

    private static String readText(HttpServletRequest request) throws IOException {
        // JSON is always UTF-8. Without this line Tomcat would spoil Russian letters.
        request.setCharacterEncoding("UTF-8");
        BufferedReader reader = request.getReader();
        StringBuilder text = new StringBuilder();
        int symbol;
        while ((symbol = reader.read()) != -1) {
            if (text.length() == MAX_LENGTH) {
                throw new RequestException(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                        "The request is too long.");
            }
            text.append((char) symbol);
        }
        return text.toString();
    }

    private static RequestException badRequest(String message) {
        return new RequestException(HttpServletResponse.SC_BAD_REQUEST, message);
    }
}
