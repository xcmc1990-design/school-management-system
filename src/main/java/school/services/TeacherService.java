package school.services;

import java.util.List;

import school.exceptions.BusinessRuleException;
import school.exceptions.NotFoundException;
import school.models.Course;
import school.models.Teacher;
import school.repositories.Repository;

public class TeacherService {
    private final Repository<Teacher> teachers;
    private final Repository<Course> courses;

    public TeacherService(Repository<Teacher> teachers, Repository<Course> courses) {
        this.teachers = teachers;
        this.courses = courses;
    }

    public Teacher create(String firstName, String lastName, String subject) {
        return teachers.add(new Teacher(firstName, lastName, subject));
    }

    public List<Teacher> getAll() {
        return teachers.findAll();
    }

    public Teacher getById(int id) {
        return teachers.findById(id).orElseThrow(() -> new NotFoundException("Teacher", id));
    }

    public Teacher update(int id, String firstName, String lastName, String subject) {
        Teacher teacher = getById(id);
        teacher.setFirstName(firstName);
        teacher.setLastName(lastName);
        teacher.setSubject(subject);
        teachers.update(teacher);
        return teacher;
    }

    public void delete(int id) {
        Teacher teacher = getById(id);
        boolean hasCourses = courses.findAll().stream()
                .anyMatch(course -> course.getTeacherId() == id);
        if (hasCourses) {
            throw new BusinessRuleException(
                    teacher.getFullName() + " still teaches a course. Assign another teacher first.");
        }
        teachers.deleteById(id);
    }
}
