package school.data;

import java.util.List;

import school.models.AssessmentType;
import school.models.Course;
import school.models.Enrollment;
import school.services.CourseService;
import school.services.EnrollmentService;
import school.services.MarkService;
import school.services.StudentService;
import school.services.TeacherService;

/** Fills the empty in-memory database with sample data at startup. */
public class DemoDataGenerator {
    private static final int STUDENT_COUNT = 10;
    private static final int COURSES_PER_STUDENT = 2;
    private static final int COURSE_CAPACITY = 6;

    private static final List<String> FIRST_NAMES = List.of(
            "Amina", "Daniel", "Hodan", "Ivan", "Leila", "Marcus", "Nadia", "Omar", "Sofia", "Yusuf");
    private static final List<String> LAST_NAMES = List.of(
            "Ali", "Brown", "Petrov", "Hassan", "Garcia", "Novak", "Warsame");
    private static final List<String> SUBJECTS = List.of(
            "Mathematics", "Physics", "History", "Computer Science");

    private final TeacherService teacherService;
    private final StudentService studentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final MarkService markService;

    public DemoDataGenerator(TeacherService teacherService, StudentService studentService,
                             CourseService courseService, EnrollmentService enrollmentService,
                             MarkService markService) {
        this.teacherService = teacherService;
        this.studentService = studentService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.markService = markService;
    }

    public void generateDataBase() {
        for (int i = 0; i < SUBJECTS.size(); i++) {
            String subject = SUBJECTS.get(i);
            int teacherId = teacherService.create(
                    pick(FIRST_NAMES, i * 3 + 1), pick(LAST_NAMES, i * 2 + 3), subject).getId();
            courseService.create(subject, teacherId, COURSE_CAPACITY);
        }

        List<Course> courses = courseService.getAll();
        for (int i = 0; i < STUDENT_COUNT; i++) {
            int studentId = studentService.create(
                    pick(FIRST_NAMES, i), pick(LAST_NAMES, i), 9 + i % 3).getId();
            for (int j = 0; j < COURSES_PER_STUDENT; j++) {
                Enrollment enrollment = enrollmentService.enroll(
                        studentId, pick(courses, i + j).getId());
                addMarks(enrollment.getId(), i * 7 + j * 11);
            }
        }
    }

    private void addMarks(int enrollmentId, int seed) {
        for (AssessmentType type : AssessmentType.values()) {
            int score = 60 + (seed + type.ordinal() * 13) % 41;
            markService.create(enrollmentId, type, score);
        }
    }

    private static <T> T pick(List<T> values, int index) {
        return values.get(index % values.size());
    }
}
