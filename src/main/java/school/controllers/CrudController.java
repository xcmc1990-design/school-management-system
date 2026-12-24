package school.controllers;

/** Console actions that every entity supports. */
public interface CrudController {
    void showAll();

    void showOne();

    void create();

    void update();

    void delete();
}
