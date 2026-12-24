package school.web;

import java.util.List;
import java.util.Map;

import school.models.Course;
import school.models.Enrollment;
import school.models.Student;

/** Handles requests to /enrollments. */
public class EnrollmentServlet extends CrudServlet<Enrollment> {
    private static final long serialVersionUID = 1L;

    @Override
    protected List<Enrollment> findAll() {
        return services().enrollments().getAll();
    }

    @Override
    protected Enrollment findById(int id) {
        return services().enrollments().getById(id);
    }

    @Override
    protected Enrollment create(RequestBody body) {
        return services().enrollments().enroll(
                body.getId("studentId"), body.getId("courseId"));
    }

    @Override
    protected Enrollment update(int id, RequestBody body) {
        throw notAllowed("An enrollment cannot be changed. Delete it and create a new one.");
    }

    @Override
    protected void delete(int id) {
        services().enrollments().delete(id);
    }

    @Override
    protected Map<String, Object> describe(Enrollment enrollment) {
        Student student = services().students().getById(enrollment.getStudentId());
        Course course = services().courses().getById(enrollment.getCourseId());
        return new JsonObject()
                .add("id", enrollment.getId())
                .add("studentId", student.getId())
                .add("student", student.getFullName())
                .add("courseId", course.getId())
                .add("course", course.getTitle())
                .build();
    }
}
