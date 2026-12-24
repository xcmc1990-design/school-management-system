package school.controllers;

import school.console.ConsoleIO;
import school.models.Course;
import school.services.CourseService;
import school.services.EnrollmentService;
import school.services.TeacherService;

public class CourseController implements CrudController {
    private static final int MIN_CAPACITY = 1;
    private static final int MAX_CAPACITY = 100;

    private final CourseService service;
    private final TeacherService teacherService;
    private final EnrollmentService enrollmentService;
    private final ConsoleIO io;

    public CourseController(CourseService service, TeacherService teacherService,
                            EnrollmentService enrollmentService, ConsoleIO io) {
        this.service = service;
        this.teacherService = teacherService;
        this.enrollmentService = enrollmentService;
        this.io = io;
    }

    @Override
    public void showAll() {
        io.printList("Courses", service.getAll().stream().map(this::describe).toList());
    }

    @Override
    public void showOne() {
        io.print(describe(service.getById(io.readId("Course"))));
    }

    @Override
    public void create() {
        Course course = service.create(io.readText("Title"), io.readId("Teacher"), readCapacity());
        io.print("Course created: " + describe(course));
    }

    @Override
    public void update() {
        Course course = service.getById(io.readId("Course"));
        io.print("Editing " + describe(course));
        course = service.update(course.getId(), io.readText("Title"), io.readId("Teacher"), readCapacity());
        io.print("Course updated: " + describe(course));
    }

    @Override
    public void delete() {
        service.delete(io.readId("Course"));
        io.print("Course deleted.");
    }

    private int readCapacity() {
        return io.readInt("Capacity", MIN_CAPACITY, MAX_CAPACITY);
    }

    private String describe(Course course) {
        return String.format("#%d %s, teacher: %s, places taken: %d/%d",
                course.getId(), course.getTitle(),
                teacherService.getById(course.getTeacherId()).getFullName(),
                enrollmentService.countByCourse(course.getId()), course.getCapacity());
    }
}
