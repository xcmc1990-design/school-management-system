package school.models;

public class Student extends Person {
    private int gradeLevel;

    public Student(String firstName, String lastName, int gradeLevel) {
        super(firstName, lastName);
        this.gradeLevel = gradeLevel;
    }

    @Override
    public String getDetails() {
        return "grade " + gradeLevel;
    }

    public int getGradeLevel() {
        return gradeLevel;
    }

    public void setGradeLevel(int gradeLevel) {
        this.gradeLevel = gradeLevel;
    }
}
