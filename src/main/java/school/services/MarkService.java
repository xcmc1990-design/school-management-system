package school.services;

import java.util.List;

import school.exceptions.BusinessRuleException;
import school.exceptions.NotFoundException;
import school.models.AssessmentType;
import school.models.Mark;
import school.repositories.Repository;

public class MarkService {
    public static final int MIN_SCORE = 0;
    public static final int MAX_SCORE = 100;

    private final Repository<Mark> marks;
    private final EnrollmentService enrollmentService;

    public MarkService(Repository<Mark> marks, EnrollmentService enrollmentService) {
        this.marks = marks;
        this.enrollmentService = enrollmentService;
    }

    public Mark create(int enrollmentId, AssessmentType type, int score) {
        enrollmentService.getById(enrollmentId);
        checkScore(score);
        return marks.add(new Mark(enrollmentId, type, score));
    }

    public List<Mark> getAll() {
        return marks.findAll();
    }

    public Mark getById(int id) {
        return marks.findById(id).orElseThrow(() -> new NotFoundException("Mark", id));
    }

    public List<Mark> getByEnrollment(int enrollmentId) {
        return marks.findAll().stream()
                .filter(mark -> mark.getEnrollmentId() == enrollmentId)
                .toList();
    }

    public Mark update(int id, AssessmentType type, int score) {
        Mark mark = getById(id);
        checkScore(score);
        mark.setType(type);
        mark.setScore(score);
        marks.update(mark);
        return mark;
    }

    public void delete(int id) {
        getById(id);
        marks.deleteById(id);
    }

    private void checkScore(int score) {
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new BusinessRuleException(
                    "Score must be from " + MIN_SCORE + " to " + MAX_SCORE + ".");
        }
    }
}
