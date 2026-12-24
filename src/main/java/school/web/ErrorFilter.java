package school.web;

import java.io.IOException;
import java.util.Map;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import school.exceptions.BusinessRuleException;
import school.exceptions.DataAccessException;
import school.exceptions.NotFoundException;

/** Turns exceptions into JSON answers with a suitable HTTP status. */
public class ErrorFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            chain.doFilter(request, response);
        } catch (RequestException exception) {
            sendError(response, exception.getStatus(), exception.getMessage());
        } catch (NotFoundException exception) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, exception.getMessage());
        } catch (BusinessRuleException exception) {
            sendError(response, HttpServletResponse.SC_CONFLICT, exception.getMessage());
        } catch (DataAccessException exception) {
            // Details go to the server log only: they are useless and unsafe for the client.
            ((HttpServletRequest) request).getServletContext()
                    .log("Database error", exception);
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "The database is not available. Try again later.");
        }
    }

    private void sendError(ServletResponse response, int status, String message)
            throws IOException {
        if (!response.isCommitted()) {
            response.reset();
            JsonResponse.send((HttpServletResponse) response, status, Map.of("error", message));
        }
    }
}
