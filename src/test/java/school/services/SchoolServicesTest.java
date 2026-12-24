package school.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import school.exceptions.BusinessRuleException;
import school.exceptions.NotFoundException;
import school.models.AssessmentType;
import school.models.Course;
import school.models.Enrollment;
import school.models.Mark;
import school.models.Student;
import school.models.Teacher;
import school.repositories.InMemoryRepository;
import school.repositories.Repository;

class SchoolServicesTest {
    private StudentService studentService;
    private TeacherService teacherService;
    private CourseService courseService;
    private EnrollmentService enrollmentService;
    private MarkService markService;
    private ReportService reportService;

    private Teacher teacher;
    private Course math;
    private Student amina;
    private Student omar;

    @BeforeEach
    void setUp() {
        Repository<Student> students = new InMemoryRepository<>();
        Repository<Course> courses = new InMemoryRepository<>();
        Repository<Mark> marks = new InMemoryRepository<>();
        enrollmentService = new EnrollmentService(
                new InMemoryRepository<>(), students, courses, marks);
        studentService = new StudentService(students, enrollmentService);
        teacherService = new TeacherService(new InMemoryRepository<>(), courses);
        courseService = new CourseService(courses, teacherService, enrollmentService);
        markService = new MarkService(marks, enrollmentService);
        reportService = new ReportService(
                studentService, courseService, enrollmentService, markService);

        teacher = teacherService.create("Ivan", "Petrov", "Mathematics");
        math = courseService.create("Mathematics", teacher.getId(), 1);
        amina = studentService.create("Amina", "Ali", 10);
        omar = studentService.create("Omar", "Hassan", 11);
    }

    @Test
    void updatesStudent() {
        studentService.update(amina.getId(), "Amina", "Warsame", 11);
        Student saved = studentService.getById(amina.getId());
        assertEquals("Amina Warsame", saved.getFullName());
        assertEquals(11, saved.getGradeLevel());
    }

    @Test
    void doesNotReuseDeletedIds() {
        studentService.delete(omar.getId());
        Student next = studentService.create("Leila", "Garcia", 9);
        assertEquals(omar.getId() + 1, next.getId());
    }

    @Test
    void unknownIdIsReported() {
        assertThrows(NotFoundException.class, () -> studentService.getById(99));
        assertThrows(NotFoundException.class, () -> courseService.create("Art", 99, 5));
    }

    @Test
    void sameStudentCannotEnrollTwice() {
        courseService.update(math.getId(), "Mathematics", teacher.getId(), 5);
        enrollmentService.enroll(amina.getId(), math.getId());
        assertThrows(BusinessRuleException.class,
                () -> enrollmentService.enroll(amina.getId(), math.getId()));
    }

    @Test
    void fullCourseRejectsNewStudents() {
        enrollmentService.enroll(amina.getId(), math.getId());
        assertThrows(BusinessRuleException.class,
                () -> enrollmentService.enroll(omar.getId(), math.getId()));
        assertEquals(1, enrollmentService.countByCourse(math.getId()));
    }

    @Test
    void capacityCannotDropBelowEnrolledStudents() {
        courseService.update(math.getId(), "Mathematics", teacher.getId(), 2);
        enrollmentService.enroll(amina.getId(), math.getId());
        enrollmentService.enroll(omar.getId(), math.getId());
        assertThrows(BusinessRuleException.class,
                () -> courseService.update(math.getId(), "Mathematics", teacher.getId(), 1));
        assertEquals(2, courseService.getById(math.getId()).getCapacity());
    }

    @Test
    void teacherWithCourseCannotBeDeleted() {
        assertThrows(BusinessRuleException.class, () -> teacherService.delete(teacher.getId()));
        courseService.delete(math.getId());
        teacherService.delete(teacher.getId());
        assertTrue(teacherService.getAll().isEmpty());
    }

    @Test
    void courseWithStudentsCannotBeDeleted() {
        enrollmentService.enroll(amina.getId(), math.getId());
        assertThrows(BusinessRuleException.class, () -> courseService.delete(math.getId()));
    }

    @Test
    void deletingStudentRemovesEnrollmentsAndMarks() {
        Enrollment enrollment = enrollmentService.enroll(amina.getId(), math.getId());
        markService.create(enrollment.getId(), AssessmentType.TEST, 80);
        studentService.delete(amina.getId());
        assertTrue(enrollmentService.getAll().isEmpty());
        assertTrue(markService.getAll().isEmpty());
    }

    @Test
    void scoreMustBeInRange() {
        int enrollmentId = enrollmentService.enroll(amina.getId(), math.getId()).getId();
        assertThrows(BusinessRuleException.class,
                () -> markService.create(enrollmentId, AssessmentType.TEST, 101));
        assertThrows(BusinessRuleException.class,
                () -> markService.create(enrollmentId, AssessmentType.TEST, -1));
    }

    @Test
    void averageUsesWeights() {
        int enrollmentId = enrollmentService.enroll(amina.getId(), math.getId()).getId();
        markService.create(enrollmentId, AssessmentType.HOMEWORK, 100);
        markService.create(enrollmentId, AssessmentType.TEST, 70);
        markService.create(enrollmentId, AssessmentType.EXAM, 60);
        // (100 * 1 + 70 * 2 + 60 * 3) / 6 = 70
        assertEquals(70.0, reportService.getReportCard(amina.getId())
                .get(0).average().orElseThrow(), 0.001);
    }

    @Test
    void courseWithoutMarksIsNotCounted() {
        Course art = courseService.create("Art", teacher.getId(), 5);
        int enrollmentId = enrollmentService.enroll(amina.getId(), math.getId()).getId();
        enrollmentService.enroll(amina.getId(), art.getId());
        markService.create(enrollmentId, AssessmentType.EXAM, 90);
        assertEquals(90.0,
                reportService.getOverallAverage(amina.getId()).orElseThrow(), 0.001);
        assertTrue(reportService.getOverallAverage(omar.getId()).isEmpty());
    }

    @Test
    void rankingStartsWithBestStudent() {
        courseService.update(math.getId(), "Mathematics", teacher.getId(), 5);
        int first = enrollmentService.enroll(amina.getId(), math.getId()).getId();
        int second = enrollmentService.enroll(omar.getId(), math.getId()).getId();
        markService.create(first, AssessmentType.EXAM, 75);
        markService.create(second, AssessmentType.EXAM, 92);
        List<String> names = reportService.getRanking().stream()
                .map(place -> place.student().getFullName()).toList();
        assertEquals(List.of("Omar Hassan", "Amina Ali"), names);
    }
}
