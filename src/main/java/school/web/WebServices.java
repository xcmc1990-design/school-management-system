package school.web;

import javax.servlet.ServletContext;

import school.jdbc.JdbcStorage;
import school.repositories.Storage;
import school.services.CourseService;
import school.services.EnrollmentService;
import school.services.MarkService;
import school.services.ReportService;
import school.services.StudentService;
import school.services.TeacherService;

/** The services shared by all servlets. They are created once, when Tomcat starts the program. */
public record WebServices(RequestTransaction transaction, StudentService students,
                          TeacherService teachers, CourseService courses,
                          EnrollmentService enrollments, MarkService marks,
                          ReportService reports) {
    private static final String ATTRIBUTE = WebServices.class.getName();

    static WebServices create(RequestTransaction transaction) {
        Storage storage = JdbcStorage.create(transaction);
        EnrollmentService enrollments = new EnrollmentService(storage.enrollments(),
                storage.students(), storage.courses(), storage.marks());
        StudentService students = new StudentService(storage.students(), enrollments);
        TeacherService teachers = new TeacherService(storage.teachers(), storage.courses());
        CourseService courses = new CourseService(storage.courses(), teachers, enrollments);
        MarkService marks = new MarkService(storage.marks(), enrollments);
        ReportService reports = new ReportService(students, courses, enrollments, marks);
        return new WebServices(transaction, students, teachers, courses,
                enrollments, marks, reports);
    }

    void saveTo(ServletContext context) {
        context.setAttribute(ATTRIBUTE, this);
    }

    static WebServices from(ServletContext context) {
        return (WebServices) context.getAttribute(ATTRIBUTE);
    }
}
