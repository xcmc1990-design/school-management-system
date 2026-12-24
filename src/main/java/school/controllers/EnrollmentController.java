package school.controllers;

import school.console.ConsoleIO;
import school.models.Enrollment;
import school.services.CourseService;
import school.services.EnrollmentService;
import school.services.StudentService;

/** Enrollments are created and removed, but never edited. */
public class EnrollmentController {
    private final EnrollmentService service;
    private final StudentService studentService;
    private final CourseService courseService;
    private final ConsoleIO io;

    public EnrollmentController(EnrollmentService service, StudentService studentService,
                                CourseService courseService, ConsoleIO io) {
        this.service = service;
        this.studentService = studentService;
        this.courseService = courseService;
        this.io = io;
    }

    public void showAll() {
        io.printList("Enrollments", service.getAll().stream().map(this::describe).toList());
    }

    public void enroll() {
        Enrollment enrollment = service.enroll(io.readId("Student"), io.readId("Course"));
        io.print("Enrolled: " + describe(enrollment));
    }

    public void remove() {
        service.delete(io.readId("Enrollment"));
        io.print("Enrollment and its marks removed.");
    }

    private String describe(Enrollment enrollment) {
        return String.format("#%d %s -> %s", enrollment.getId(),
                studentService.getById(enrollment.getStudentId()).getFullName(),
                courseService.getById(enrollment.getCourseId()).getTitle());
    }
}
