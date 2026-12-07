/**
 * A park visitor: a person plus the age the park uses when it orders visitors.
 *
 * <p>Visitors are the objects the park counts, queues and remembers, so this class also
 * defines what it means for two Visitor objects to be the same person, and how visitors
 * are ordered by default.</p>
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Ages outside this range are treated as data-entry errors rather than real people. */
    private static final int MIN_AGE = 0;
    private static final int MAX_AGE = 120;

    private final int age;

    /**
     * @param id   identifier consisting of digits only
     * @param name the visitor's name
     * @param age  the visitor's age in years, between 0 and 120
     * @throws IllegalArgumentException if any value is missing or out of range
     */
    public Visitor(String id, String name, int age) {
        super(id, name);
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException(
                    "Visitor age must be between " + MIN_AGE + " and " + MAX_AGE + " (was: " + age + ").");
        }
        this.age = age;
    }

    public int getAge() {
        return age;
    }

    /**
     * Natural ordering by age, which lets a plain {@code Collections.sort(list)} order
     * visitors without any extra comparator (Part 1).
     *
     * <p><b>Note:</b> this ordering is deliberately <i>inconsistent with equals</i>.
     * Two visitors of the same age compare as 0 even though they are different people.
     * The Comparable contract allows this, but it has to be documented because age-ordered
     * collections such as {@code TreeSet} would silently discard everybody who shares an
     * age with somebody already in the set.</p>
     */
    @Override
    public int compareTo(Visitor other) {
        if (other == null) {
            throw new NullPointerException("Cannot compare a visitor with null.");
        }
        return Integer.compare(age, other.age);
    }

    /**
     * Two Visitor objects refer to the same person when their unique identifiers match.
     * Identity, not name or age, is what makes a visitor unique: the park may hold two
     * different objects that describe the same ticket holder, and it must count that
     * person once (Part 1 and Part 6).
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Visitor)) {
            return false;
        }
        return getId().equals(((Visitor) other).getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    @Override
    public String toString() {
        return "Visitor[" + commonDetails() + " | age=" + age + "]";
    }
}