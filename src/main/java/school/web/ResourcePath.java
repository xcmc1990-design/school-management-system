package school.web;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Reads the id from the end of an address: 5 from /students/5. */
final class ResourcePath {
    private ResourcePath() {
    }

    static boolean hasId(HttpServletRequest request) {
        String path = request.getPathInfo();
        return path != null && !path.equals("/");
    }

    static int getId(HttpServletRequest request) {
        return parseId(request.getPathInfo().substring(1));
    }

    static int parseId(String text) {
        if (text.matches("[1-9][0-9]{0,8}")) {
            return Integer.parseInt(text);
        }
        throw new RequestException(HttpServletResponse.SC_NOT_FOUND,
                "The address must end with a number, for example /students/1.");
    }
}
