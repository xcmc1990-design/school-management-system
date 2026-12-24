package school.services;

import java.util.List;

import school.exceptions.BusinessRuleException;
import school.exceptions.NotFoundException;
import school.models.Course;
import school.repositories.Repository;

public class CourseService {
    private final Repository<Course> courses;
    private final TeacherService teacherService;
    private final EnrollmentService enrollmentService;

    public CourseService(Repository<Course> courses, TeacherService teacherService,
                         EnrollmentService enrollmentService) {
        this.courses = courses;
        this.teacherService = teacherService;
        this.enrollmentService = enrollmentService;
    }

    public Course create(String title, int teacherId, int capacity) {
        teacherService.getById(teacherId);
        return courses.add(new Course(title, teacherId, capacity));
    }

    public List<Course> getAll() {
        return courses.findAll();
    }

    public Course getById(int id) {
        return courses.findById(id).orElseThrow(() -> new NotFoundException("Course", id));
    }

    public Course update(int id, String title, int teacherId, int capacity) {
        Course course = getById(id);
        teacherService.getById(teacherId);
        int enrolled = enrollmentService.countByCourse(id);
        if (capacity < enrolled) {
            throw new BusinessRuleException("Capacity cannot be lower than " + enrolled
                    + ", the number of enrolled students.");
        }
        course.setTitle(title);
        course.setTeacherId(teacherId);
        course.setCapacity(capacity);
        courses.update(course);
        return course;
    }

    public void delete(int id) {
        Course course = getById(id);
        if (enrollmentService.countByCourse(id) > 0) {
            throw new BusinessRuleException(
                    "\"" + course.getTitle() + "\" has enrolled students and cannot be deleted.");
        }
        courses.deleteById(id);
    }
}
