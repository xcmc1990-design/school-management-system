package school.models;

/** An entity that can be stored in a repository. */
public interface Identifiable {
    int getId();

    void setId(int id);
}
