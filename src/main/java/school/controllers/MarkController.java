package school.controllers;

import school.console.ConsoleIO;
import school.models.AssessmentType;
import school.models.Enrollment;
import school.models.Mark;
import school.services.CourseService;
import school.services.EnrollmentService;
import school.services.MarkService;
import school.services.StudentService;

public class MarkController implements CrudController {
    private final MarkService service;
    private final EnrollmentService enrollmentService;
    private final StudentService studentService;
    private final CourseService courseService;
    private final ConsoleIO io;

    public MarkController(MarkService service, EnrollmentService enrollmentService,
                          StudentService studentService, CourseService courseService,
                          ConsoleIO io) {
        this.service = service;
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
        this.courseService = courseService;
        this.io = io;
    }

    @Override
    public void showAll() {
        io.printList("Marks", service.getAll().stream().map(this::describe).toList());
    }

    @Override
    public void showOne() {
        io.print(describe(service.getById(io.readId("Mark"))));
    }

    @Override
    public void create() {
        Enrollment enrollment = enrollmentService.getById(io.readId("Enrollment"));
        Mark mark = service.create(enrollment.getId(), readType(), readScore());
        io.print("Mark created: " + describe(mark));
    }

    @Override
    public void update() {
        Mark mark = service.getById(io.readId("Mark"));
        io.print("Editing " + describe(mark));
        mark = service.update(mark.getId(), readType(), readScore());
        io.print("Mark updated: " + describe(mark));
    }

    @Override
    public void delete() {
        service.delete(io.readId("Mark"));
        io.print("Mark deleted.");
    }

    private AssessmentType readType() {
        AssessmentType[] types = AssessmentType.values();
        for (int i = 0; i < types.length; i++) {
            io.print((i + 1) + ". " + types[i].getLabel() + " (weight " + types[i].getWeight() + ")");
        }
        return types[io.readInt("Type", 1, types.length) - 1];
    }

    private int readScore() {
        return io.readInt("Score", MarkService.MIN_SCORE, MarkService.MAX_SCORE);
    }

    private String describe(Mark mark) {
        Enrollment enrollment = enrollmentService.getById(mark.getEnrollmentId());
        return String.format("#%d %s, %s, %s: %d", mark.getId(),
                studentService.getById(enrollment.getStudentId()).getFullName(),
                courseService.getById(enrollment.getCourseId()).getTitle(),
                mark.getType().getLabel(), mark.getScore());
    }
}
