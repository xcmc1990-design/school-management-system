package school.controllers;

import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;

import school.console.ConsoleIO;
import school.models.CourseResult;
import school.models.Student;
import school.models.StudentRanking;
import school.services.ReportService;
import school.services.StudentService;

public class ReportController {
    private final ReportService service;
    private final StudentService studentService;
    private final ConsoleIO io;

    public ReportController(ReportService service, StudentService studentService, ConsoleIO io) {
        this.service = service;
        this.studentService = studentService;
        this.io = io;
    }

    public void showReportCard() {
        Student student = studentService.getById(io.readId("Student"));
        List<CourseResult> results = service.getReportCard(student.getId());

        io.print("\nReport card: " + student);
        io.print(String.format("%-24s %5s %8s", "Course", "Marks", "Average"));
        for (CourseResult result : results) {
            io.print(String.format("%-24s %5d %8s",
                    result.courseTitle(), result.markCount(), format(result.average())));
        }
        io.print(String.format("%-24s %5s %8s", "Overall", "",
                format(service.getOverallAverage(student.getId()))));
    }

    public void showRanking() {
        List<StudentRanking> ranking = service.getRanking();
        io.print("\nStudent ranking");
        if (ranking.isEmpty()) {
            io.print("  (no marks yet)");
        }
        for (int i = 0; i < ranking.size(); i++) {
            StudentRanking place = ranking.get(i);
            io.print(String.format("%3d. %-24s %6s", i + 1, place.student().getFullName(),
                    format(OptionalDouble.of(place.average()))));
        }
    }

    private String format(OptionalDouble average) {
        return average.isPresent()
                ? String.format(Locale.US, "%.1f", average.getAsDouble())
                : "-";
    }
}
