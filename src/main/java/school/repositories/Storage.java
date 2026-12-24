package school.repositories;

import school.models.Course;
import school.models.Enrollment;
import school.models.Mark;
import school.models.Student;
import school.models.Teacher;

/** All repositories of the application. The rest of the code does not know where data is kept. */
public record Storage(Repository<Student> students, Repository<Teacher> teachers,
                      Repository<Course> courses, Repository<Enrollment> enrollments,
                      Repository<Mark> marks) {

    public static Storage inMemory() {
        return new Storage(new InMemoryRepository<>(), new InMemoryRepository<>(),
                new InMemoryRepository<>(), new InMemoryRepository<>(),
                new InMemoryRepository<>());
    }
}
