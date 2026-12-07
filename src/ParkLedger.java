import java.util.HashSet;
import java.util.Set;

/**
 * The park-wide tally of visitors served.
 *
 * <p>Two very different questions are answered here, and they need two different data
 * structures: how many <i>seats</i> have been used (a plain counter, where the same
 * visitor attending three times counts three), and how many <i>distinct people</i> the
 * park has admitted (a {@link HashSet}, where the same visitor counts once) (Part 6).</p>
 *
 * <p>Part 8 runs several attractions at the same time and every one of them reports into
 * this single object, so both updates happen inside one {@code synchronized} method. That
 * makes the counter and the set change together: no thread can observe a total that has
 * already counted a visitor the set has not seen yet. A plain {@code int} incremented
 * from several threads would lose updates, because {@code total++} is read-modify-write,
 * not one indivisible step.</p>
 */
public class ParkLedger {

    private int totalServices;
    private final Set<Visitor> distinctVisitors = new HashSet<>();

    /**
     * Records one served seat. Called by every attraction at the moment a visitor is
     * taken out of a waiting line, which is why it is the only place that needs locking.
     */
    public synchronized void recordService(Visitor visitor) {
        if (visitor == null) {
            return;
        }
        totalServices++;
        distinctVisitors.add(visitor);
    }

    /** @return total seats used across the park, counting repeat visits separately */
    public synchronized int getTotalServices() {
        return totalServices;
    }

    /** @return how many different people the park has served today */
    public synchronized int getDistinctVisitorCount() {
        return distinctVisitors.size();
    }

    /** A defensive copy, so callers cannot modify the ledger's internal set. */
    public synchronized Set<Visitor> snapshotDistinctVisitors() {
        return new HashSet<>(distinctVisitors);
    }

    /** A defensive copy of the counter, for callers that want to iterate over it. */
    public synchronized int snapshotTotalServices() {
        return totalServices;
    }
}