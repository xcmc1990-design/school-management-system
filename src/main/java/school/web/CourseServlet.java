package school.web;

import java.util.List;
import java.util.Map;

import school.models.Course;
import school.validation.InputRules;

/** Handles requests to /courses. */
public class CourseServlet extends CrudServlet<Course> {
    private static final long serialVersionUID = 1L;

    @Override
    protected List<Course> findAll() {
        return services().courses().getAll();
    }

    @Override
    protected Course findById(int id) {
        return services().courses().getById(id);
    }

    @Override
    protected Course create(RequestBody body) {
        return services().courses().create(body.getText("title"), body.getId("teacherId"),
                body.getInt("capacity", InputRules.MIN_CAPACITY, InputRules.MAX_CAPACITY));
    }

    @Override
    protected Course update(int id, RequestBody body) {
        return services().courses().update(id, body.getText("title"), body.getId("teacherId"),
                body.getInt("capacity", InputRules.MIN_CAPACITY, InputRules.MAX_CAPACITY));
    }

    @Override
    protected void delete(int id) {
        services().courses().delete(id);
    }

    @Override
    protected Map<String, Object> describe(Course course) {
        return new JsonObject()
                .add("id", course.getId())
                .add("title", course.getTitle())
                .add("teacherId", course.getTeacherId())
                .add("teacher", services().teachers()
                        .getById(course.getTeacherId()).getFullName())
                .add("enrolled", services().enrollments().countByCourse(course.getId()))
                .add("capacity", course.getCapacity())
                .build();
    }
}
