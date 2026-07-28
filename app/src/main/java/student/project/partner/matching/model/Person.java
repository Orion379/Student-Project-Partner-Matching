package student.project.partner.matching.model;

/**
 * Abstract base class for any person in the system.
 * Holds only identity fields shared by all person types.
 * Subclasses must implement displayInfo() -> demonstrates abstraction + polymorphism.
 */
public abstract class Person {

    private final String id;
    private String name;

    public Person(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name;
    }

    /** Each subclass defines how it describes itself. */
    public abstract String displayInfo();
}
