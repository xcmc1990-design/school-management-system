package school.models;

import java.util.OptionalDouble;

/** One line of a report card. The average is empty while there are no marks. */
public record CourseResult(String courseTitle, int markCount, OptionalDouble average) {
}
