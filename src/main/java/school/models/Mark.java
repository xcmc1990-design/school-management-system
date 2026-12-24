package school.models;

/** A score from 0 to 100 that a student received in a course. */
public class Mark implements Identifiable {
    private int id;
    private final int enrollmentId;
    private AssessmentType type;
    private int score;

    public Mark(int enrollmentId, AssessmentType type, int score) {
        this.enrollmentId = enrollmentId;
        this.type = type;
        this.score = score;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getEnrollmentId() {
        return enrollmentId;
    }

    public AssessmentType getType() {
        return type;
    }

    public void setType(AssessmentType type) {
        this.type = type;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
