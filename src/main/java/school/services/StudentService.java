package school.services;

import java.util.List;

import school.exceptions.NotFoundException;
import school.models.Student;
import school.repositories.Repository;

public class StudentService {
    private final Repository<Student> students;
    private final EnrollmentService enrollmentService;

    public StudentService(Repository<Student> students, EnrollmentService enrollmentService) {
        this.students = students;
        this.enrollmentService = enrollmentService;
    }

    public Student create(String firstName, String lastName, int gradeLevel) {
        return students.add(new Student(firstName, lastName, gradeLevel));
    }

    public List<Student> getAll() {
        return students.findAll();
    }

    public Student getById(int id) {
        return students.findById(id).orElseThrow(() -> new NotFoundException("Student", id));
    }

    public Student update(int id, String firstName, String lastName, int gradeLevel) {
        Student student = getById(id);
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setGradeLevel(gradeLevel);
        students.update(student);
        return student;
    }

    /** Deletes the student together with their enrollments and marks. */
    public void delete(int id) {
        getById(id);
        enrollmentService.getByStudent(id)
                .forEach(enrollment -> enrollmentService.delete(enrollment.getId()));
        students.deleteById(id);
    }
}
