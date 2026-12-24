package school.web;

import java.util.List;
import java.util.Map;

import school.models.Course;
import school.models.Enrollment;
import school.models.Mark;
import school.models.Student;
import school.services.MarkService;

/** Handles requests to /marks. */
public class MarkServlet extends CrudServlet<Mark> {
    private static final long serialVersionUID = 1L;

    @Override
    protected List<Mark> findAll() {
        return services().marks().getAll();
    }

    @Override
    protected Mark findById(int id) {
        return services().marks().getById(id);
    }

    @Override
    protected Mark create(RequestBody body) {
        return services().marks().create(body.getId("enrollmentId"),
                body.getAssessmentType("type"),
                body.getInt("score", MarkService.MIN_SCORE, MarkService.MAX_SCORE));
    }

    @Override
    protected Mark update(int id, RequestBody body) {
        return services().marks().update(id, body.getAssessmentType("type"),
                body.getInt("score", MarkService.MIN_SCORE, MarkService.MAX_SCORE));
    }

    @Override
    protected void delete(int id) {
        services().marks().delete(id);
    }

    @Override
    protected Map<String, Object> describe(Mark mark) {
        Enrollment enrollment = services().enrollments().getById(mark.getEnrollmentId());
        Student student = services().students().getById(enrollment.getStudentId());
        Course course = services().courses().getById(enrollment.getCourseId());
        return new JsonObject()
                .add("id", mark.getId())
                .add("enrollmentId", enrollment.getId())
                .add("student", student.getFullName())
                .add("course", course.getTitle())
                .add("type", mark.getType().name())
                .add("score", mark.getScore())
                .build();
    }
}
