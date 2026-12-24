package school.models;

/** A student's overall average, used to build the ranking. */
public record StudentRanking(Student student, double average) {
}
