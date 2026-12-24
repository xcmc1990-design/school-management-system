package school;

import java.util.List;

import school.console.ConsoleIO;
import school.console.Menu;
import school.console.MenuItem;
import school.controllers.CourseController;
import school.controllers.CrudController;
import school.controllers.EnrollmentController;
import school.controllers.MarkController;
import school.controllers.ReportController;
import school.controllers.StudentController;
import school.controllers.TeacherController;
import school.data.DemoDataGenerator;
import school.repositories.Storage;
import school.services.CourseService;
import school.services.EnrollmentService;
import school.services.MarkService;
import school.services.ReportService;
import school.services.StudentService;
import school.services.TeacherService;

/** Creates the layers, connects them and builds the menus. */
public class SchoolApplication {
    private final ConsoleIO io;
    private final Menu mainMenu;

    public SchoolApplication(ConsoleIO io, Storage storage) {
        this.io = io;

        EnrollmentService enrollmentService =
                new EnrollmentService(storage.enrollments(), storage.students(),
                        storage.courses(), storage.marks());
        StudentService studentService = new StudentService(storage.students(), enrollmentService);
        TeacherService teacherService =
                new TeacherService(storage.teachers(), storage.courses());
        CourseService courseService =
                new CourseService(storage.courses(), teacherService, enrollmentService);
        MarkService markService = new MarkService(storage.marks(), enrollmentService);
        ReportService reportService = new ReportService(
                studentService, courseService, enrollmentService, markService);

        // A database keeps its data between runs, so sample data is added only once.
        if (teacherService.getAll().isEmpty() && studentService.getAll().isEmpty()) {
            new DemoDataGenerator(teacherService, studentService, courseService,
                    enrollmentService, markService).generateDataBase();
        }

        EnrollmentController enrollmentController = new EnrollmentController(
                enrollmentService, studentService, courseService, io);
        ReportController reportController =
                new ReportController(reportService, studentService, io);

        Menu enrollmentMenu = subMenu("Enrollments", List.of(
                new MenuItem("Show all", enrollmentController::showAll),
                new MenuItem("Enroll a student", enrollmentController::enroll),
                new MenuItem("Remove an enrollment", enrollmentController::remove)));
        Menu reportMenu = subMenu("Reports", List.of(
                new MenuItem("Student report card", reportController::showReportCard),
                new MenuItem("Student ranking", reportController::showRanking)));

        mainMenu = new Menu("School Management System", "Exit", List.of(
                new MenuItem("Students",
                        crudMenu("Students", new StudentController(studentService, io))::run),
                new MenuItem("Teachers",
                        crudMenu("Teachers", new TeacherController(teacherService, io))::run),
                new MenuItem("Courses",
                        crudMenu("Courses", new CourseController(
                                courseService, teacherService, enrollmentService, io))::run),
                new MenuItem("Enrollments", enrollmentMenu::run),
                new MenuItem("Marks",
                        crudMenu("Marks", new MarkController(markService, enrollmentService,
                                studentService, courseService, io))::run),
                new MenuItem("Reports", reportMenu::run)), io);
    }

    public void run() {
        mainMenu.run();
        io.print("Goodbye!");
    }

    private Menu crudMenu(String title, CrudController controller) {
        return subMenu(title, List.of(
                new MenuItem("Show all", controller::showAll),
                new MenuItem("Find by id", controller::showOne),
                new MenuItem("Create", controller::create),
                new MenuItem("Update", controller::update),
                new MenuItem("Delete", controller::delete)));
    }

    private Menu subMenu(String title, List<MenuItem> items) {
        return new Menu(title, "Back", items, io);
    }
}
