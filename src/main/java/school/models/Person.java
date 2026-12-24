package school.models;

/** Common data of everyone at the school. Subclasses describe their own role. */
public abstract class Person implements Identifiable {
    private int id;
    private String firstName;
    private String lastName;

    protected Person(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    /** Role-specific details, for example a grade level or a subject. */
    public abstract String getDetails();

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    @Override
    public String toString() {
        return String.format("#%d %s (%s)", id, getFullName(), getDetails());
    }
}
