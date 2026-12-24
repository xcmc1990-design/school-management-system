package school.controllers;

import school.console.ConsoleIO;
import school.models.Student;
import school.services.StudentService;

public class StudentController implements CrudController {
    private static final int MIN_GRADE_LEVEL = 1;
    private static final int MAX_GRADE_LEVEL = 12;

    private final StudentService service;
    private final ConsoleIO io;

    public StudentController(StudentService service, ConsoleIO io) {
        this.service = service;
        this.io = io;
    }

    @Override
    public void showAll() {
        io.printList("Students", service.getAll());
    }

    @Override
    public void showOne() {
        io.print(service.getById(io.readId("Student")).toString());
    }

    @Override
    public void create() {
        Student student = service.create(io.readName("First name"), io.readName("Last name"),
                readGradeLevel());
        io.print("Student created: " + student);
    }

    @Override
    public void update() {
        Student student = service.getById(io.readId("Student"));
        io.print("Editing " + student);
        student = service.update(student.getId(), io.readName("First name"), io.readName("Last name"),
                readGradeLevel());
        io.print("Student updated: " + student);
    }

    @Override
    public void delete() {
        service.delete(io.readId("Student"));
        io.print("Student deleted.");
    }

    private int readGradeLevel() {
        return io.readInt("Grade level", MIN_GRADE_LEVEL, MAX_GRADE_LEVEL);
    }
}
