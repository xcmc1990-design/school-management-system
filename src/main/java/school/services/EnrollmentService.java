package school.services;

import java.util.List;

import school.exceptions.BusinessRuleException;
import school.exceptions.NotFoundException;
import school.models.Course;
import school.models.Enrollment;
import school.models.Mark;
import school.models.Student;
import school.repositories.Repository;

public class EnrollmentService {
    private final Repository<Enrollment> enrollments;
    private final Repository<Student> students;
    private final Repository<Course> courses;
    private final Repository<Mark> marks;

    public EnrollmentService(Repository<Enrollment> enrollments, Repository<Student> students,
                             Repository<Course> courses, Repository<Mark> marks) {
        this.enrollments = enrollments;
        this.students = students;
        this.courses = courses;
        this.marks = marks;
    }

    /** Enrolls a student if the course has a free place and they are not in it yet. */
    public Enrollment enroll(int studentId, int courseId) {
        Student student = students.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student", studentId));
        Course course = courses.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course", courseId));

        boolean alreadyEnrolled = getByStudent(studentId).stream()
                .anyMatch(enrollment -> enrollment.getCourseId() == courseId);
        if (alreadyEnrolled) {
            throw new BusinessRuleException(
                    student.getFullName() + " is already enrolled in \"" + course.getTitle() + "\".");
        }
        if (countByCourse(courseId) >= course.getCapacity()) {
            throw new BusinessRuleException("\"" + course.getTitle() + "\" is full ("
                    + course.getCapacity() + " places).");
        }
        return enrollments.add(new Enrollment(studentId, courseId));
    }

    public List<Enrollment> getAll() {
        return enrollments.findAll();
    }

    public Enrollment getById(int id) {
        return enrollments.findById(id)
                .orElseThrow(() -> new NotFoundException("Enrollment", id));
    }

    public List<Enrollment> getByStudent(int studentId) {
        return enrollments.findAll().stream()
                .filter(enrollment -> enrollment.getStudentId() == studentId)
                .toList();
    }

    public int countByCourse(int courseId) {
        return (int) enrollments.findAll().stream()
                .filter(enrollment -> enrollment.getCourseId() == courseId)
                .count();
    }

    /** Removes the enrollment and every mark that belongs to it. */
    public void delete(int id) {
        getById(id);
        marks.findAll().stream()
                .filter(mark -> mark.getEnrollmentId() == id)
                .forEach(mark -> marks.deleteById(mark.getId()));
        enrollments.deleteById(id);
    }
}
