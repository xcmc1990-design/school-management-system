package school.web;

import java.io.IOException;

import javax.servlet.http.HttpServletResponse;

import school.web.json.JsonWriter;

final class JsonResponse {
    private JsonResponse() {
    }

    static void send(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(JsonWriter.write(body));
    }
}
