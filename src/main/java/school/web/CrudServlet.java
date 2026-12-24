package school.web;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import school.models.Identifiable;

/**
 * Connects HTTP requests with CRUD operations:
 * GET shows, POST creates, PUT changes and DELETE deletes.
 * Subclasses only choose the service and describe their entity.
 */
public abstract class CrudServlet<T extends Identifiable> extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected abstract List<T> findAll();

    protected abstract T findById(int id);

    protected abstract T create(RequestBody body);

    protected abstract T update(int id, RequestBody body);

    protected abstract void delete(int id);

    /** The fields of the entity in the order in which the client sees them. */
    protected abstract Map<String, Object> describe(T entity);

    protected WebServices services() {
        return WebServices.from(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Object body = ResourcePath.hasId(request)
                ? describe(findById(ResourcePath.getId(request)))
                : findAll().stream().map(this::describe).toList();
        JsonResponse.send(response, HttpServletResponse.SC_OK, body);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (ResourcePath.hasId(request)) {
            throw notAllowed("POST creates a new entry, so the address must not contain an id.");
        }
        T created = create(RequestBody.read(request));
        response.setHeader("Location", request.getContextPath() + request.getServletPath()
                + "/" + created.getId());
        JsonResponse.send(response, HttpServletResponse.SC_CREATED, describe(created));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        requireId(request);
        T updated = update(ResourcePath.getId(request), RequestBody.read(request));
        JsonResponse.send(response, HttpServletResponse.SC_OK, describe(updated));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) {
        requireId(request);
        delete(ResourcePath.getId(request));
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    protected static RequestException notAllowed(String message) {
        return new RequestException(HttpServletResponse.SC_METHOD_NOT_ALLOWED, message);
    }

    private static void requireId(HttpServletRequest request) {
        if (!ResourcePath.hasId(request)) {
            throw notAllowed("Add an id to the address, for example "
                    + request.getServletPath() + "/1.");
        }
    }
}
