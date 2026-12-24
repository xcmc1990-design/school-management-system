package school.controllers;

import school.console.ConsoleIO;
import school.models.Teacher;
import school.services.TeacherService;

public class TeacherController implements CrudController {
    private final TeacherService service;
    private final ConsoleIO io;

    public TeacherController(TeacherService service, ConsoleIO io) {
        this.service = service;
        this.io = io;
    }

    @Override
    public void showAll() {
        io.printList("Teachers", service.getAll());
    }

    @Override
    public void showOne() {
        io.print(service.getById(io.readId("Teacher")).toString());
    }

    @Override
    public void create() {
        Teacher teacher = service.create(io.readName("First name"), io.readName("Last name"),
                io.readText("Subject"));
        io.print("Teacher created: " + teacher);
    }

    @Override
    public void update() {
        Teacher teacher = service.getById(io.readId("Teacher"));
        io.print("Editing " + teacher);
        teacher = service.update(teacher.getId(), io.readName("First name"), io.readName("Last name"),
                io.readText("Subject"));
        io.print("Teacher updated: " + teacher);
    }

    @Override
    public void delete() {
        service.delete(io.readId("Teacher"));
        io.print("Teacher deleted.");
    }
}
