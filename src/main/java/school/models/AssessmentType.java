package school.models;

/** Kinds of graded work. The weight shows how much a mark affects the average. */
public enum AssessmentType {
    HOMEWORK("Homework", 1),
    TEST("Test", 2),
    EXAM("Exam", 3);

    private final String label;
    private final int weight;

    AssessmentType(String label, int weight) {
        this.label = label;
        this.weight = weight;
    }

    public String getLabel() {
        return label;
    }

    public int getWeight() {
        return weight;
    }
}
