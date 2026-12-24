package school.web;

import java.util.List;
import java.util.Map;

import school.models.Teacher;

/** Handles requests to /teachers. */
public class TeacherServlet extends CrudServlet<Teacher> {
    private static final long serialVersionUID = 1L;

    @Override
    protected List<Teacher> findAll() {
        return services().teachers().getAll();
    }

    @Override
    protected Teacher findById(int id) {
        return services().teachers().getById(id);
    }

    @Override
    protected Teacher create(RequestBody body) {
        return services().teachers().create(body.getName("firstName"), body.getName("lastName"),
                body.getText("subject"));
    }

    @Override
    protected Teacher update(int id, RequestBody body) {
        return services().teachers().update(id, body.getName("firstName"), body.getName("lastName"),
                body.getText("subject"));
    }

    @Override
    protected void delete(int id) {
        services().teachers().delete(id);
    }

    @Override
    protected Map<String, Object> describe(Teacher teacher) {
        return new JsonObject()
                .add("id", teacher.getId())
                .add("firstName", teacher.getFirstName())
                .add("lastName", teacher.getLastName())
                .add("subject", teacher.getSubject())
                .build();
    }
}
