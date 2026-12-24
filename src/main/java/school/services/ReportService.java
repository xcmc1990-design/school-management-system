package school.services;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;

import school.models.CourseResult;
import school.models.Enrollment;
import school.models.Mark;
import school.models.Student;
import school.models.StudentRanking;

/** Calculates averages, report cards and the student ranking. */
public class ReportService {
    private final StudentService studentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final MarkService markService;

    public ReportService(StudentService studentService, CourseService courseService,
                         EnrollmentService enrollmentService, MarkService markService) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.markService = markService;
    }

    public List<CourseResult> getReportCard(int studentId) {
        studentService.getById(studentId);
        List<CourseResult> results = new ArrayList<>();
        for (Enrollment enrollment : enrollmentService.getByStudent(studentId)) {
            List<Mark> marks = markService.getByEnrollment(enrollment.getId());
            String title = courseService.getById(enrollment.getCourseId()).getTitle();
            results.add(new CourseResult(title, marks.size(), weightedAverage(marks)));
        }
        return results;
    }

    /** The mean of the course averages. Courses without marks are not counted. */
    public OptionalDouble getOverallAverage(int studentId) {
        return getReportCard(studentId).stream()
                .map(CourseResult::average)
                .filter(OptionalDouble::isPresent)
                .mapToDouble(OptionalDouble::getAsDouble)
                .average();
    }

    /** Students with the highest overall average first. */
    public List<StudentRanking> getRanking() {
        List<StudentRanking> ranking = new ArrayList<>();
        for (Student student : studentService.getAll()) {
            getOverallAverage(student.getId())
                    .ifPresent(average -> ranking.add(new StudentRanking(student, average)));
        }
        ranking.sort(Comparator.comparingDouble(StudentRanking::average).reversed());
        return ranking;
    }

    private OptionalDouble weightedAverage(List<Mark> marks) {
        int totalWeight = 0;
        int weightedSum = 0;
        for (Mark mark : marks) {
            int weight = mark.getType().getWeight();
            totalWeight += weight;
            weightedSum += mark.getScore() * weight;
        }
        return totalWeight == 0
                ? OptionalDouble.empty()
                : OptionalDouble.of((double) weightedSum / totalWeight);
    }
}
