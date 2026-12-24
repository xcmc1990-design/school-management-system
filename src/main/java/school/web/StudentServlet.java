package school.web;

import java.util.List;
import java.util.Map;

import school.models.Student;
import school.validation.InputRules;

/** Handles requests to /students. */
public class StudentServlet extends CrudServlet<Student> {
    private static final long serialVersionUID = 1L;

    @Override
    protected List<Student> findAll() {
        return services().students().getAll();
    }

    @Override
    protected Student findById(int id) {
        return services().students().getById(id);
    }

    @Override
    protected Student create(RequestBody body) {
        return services().students().create(body.getName("firstName"), body.getName("lastName"),
                body.getInt("gradeLevel",
                        InputRules.MIN_GRADE_LEVEL, InputRules.MAX_GRADE_LEVEL));
    }

    @Override
    protected Student update(int id, RequestBody body) {
        return services().students().update(id, body.getName("firstName"), body.getName("lastName"),
                body.getInt("gradeLevel",
                        InputRules.MIN_GRADE_LEVEL, InputRules.MAX_GRADE_LEVEL));
    }

    @Override
    protected void delete(int id) {
        services().students().delete(id);
    }

    @Override
    protected Map<String, Object> describe(Student student) {
        return new JsonObject()
                .add("id", student.getId())
                .add("firstName", student.getFirstName())
                .add("lastName", student.getLastName())
                .add("gradeLevel", student.getGradeLevel())
                .build();
    }
}
