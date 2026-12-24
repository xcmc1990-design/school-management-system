package school.web;

import java.io.IOException;
import java.util.Map;
import java.util.OptionalDouble;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import school.models.CourseResult;
import school.models.Student;
import school.models.StudentRanking;
import school.services.ReportService;

/** Handles GET requests to /reports/ranking and /reports/students/{id}. */
public class ReportServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String STUDENT_PATH = "/students/";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String path = request.getPathInfo() == null ? "" : request.getPathInfo();
        Object report;
        if (path.equals("/ranking")) {
            report = reports().getRanking().stream().map(this::describe).toList();
        } else if (path.startsWith(STUDENT_PATH)) {
            report = getReportCard(ResourcePath.parseId(path.substring(STUDENT_PATH.length())));
        } else {
            throw new RequestException(HttpServletResponse.SC_NOT_FOUND,
                    "Use /reports/ranking or /reports/students/1.");
        }
        JsonResponse.send(response, HttpServletResponse.SC_OK, report);
    }

    private Map<String, Object> getReportCard(int studentId) {
        Student student = services().students().getById(studentId);
        return new JsonObject()
                .add("studentId", studentId)
                .add("student", student.getFullName())
                .add("gradeLevel", student.getGradeLevel())
                .add("courses", reports().getReportCard(studentId).stream()
                        .map(this::describe).toList())
                .add("overallAverage", round(reports().getOverallAverage(studentId)))
                .build();
    }

    private Map<String, Object> describe(CourseResult result) {
        return new JsonObject()
                .add("course", result.courseTitle())
                .add("marks", result.markCount())
                .add("average", round(result.average()))
                .build();
    }

    private Map<String, Object> describe(StudentRanking place) {
        return new JsonObject()
                .add("studentId", place.student().getId())
                .add("student", place.student().getFullName())
                .add("average", round(OptionalDouble.of(place.average())))
                .build();
    }

    /** One digit after the point, or null while there are no marks. */
    private static Double round(OptionalDouble average) {
        return average.isPresent() ? Math.round(average.getAsDouble() * 10) / 10.0 : null;
    }

    private WebServices services() {
        return WebServices.from(getServletContext());
    }

    private ReportService reports() {
        return services().reports();
    }
}
