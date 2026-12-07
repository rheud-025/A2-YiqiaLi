/**
 * Abstract base class for every person the park knows about: the staff who operate
 * its attractions and the visitors who queue for them.
 *
 * <p>Both kinds of person share an identifier and a name, so that shared state and the
 * rules that keep it valid live in one place instead of being copied into two unrelated
 * classes (Module 3: inheritance and encapsulation).</p>
 *
 * <p><b>Encapsulation:</b> every field is private and final. Values are validated once,
 * in the constructor, and can afterwards only be read through getters. External code can
 * therefore never put a Person into an invalid state, because there is no setter to call
 * and no mutable collection to reach through.</p>
 */
public abstract class Person {

    private final String id;
    private final String name;

    /**
     * @param id   identifier consisting of digits only, for example "1001"
     * @param name the person's name, must not be blank
     * @throws IllegalArgumentException if the id is not all digits or the name is blank
     */
    protected Person(String id, String name) {
        if (id == null || !id.trim().matches("\\d+")) {
            throw new IllegalArgumentException("Person ID must contain digits only (was: " + id + ").");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Person name is required.");
        }
        this.id = id.trim();
        this.name = name.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Formats the fields that every person has. Subclasses reuse it so that all people
     * print consistently instead of each inventing its own layout.
     */
    protected String commonDetails() {
        return "ID=" + id + " | name=" + name;
    }
}