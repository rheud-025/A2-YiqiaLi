import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * The park itself: one object that holds every attraction, answers questions about them,
 * and owns the park-wide visitor tally.
 *
 * <p><b>Why a {@link HashMap}.</b> The park is asked for one specific attraction by its
 * identifier, over and over. A map turns that into a single hash lookup, whereas a list
 * would mean walking every attraction and comparing identifiers - the "searching through
 * every one" that Part 6 explicitly asks us to avoid. The identifier is the key, so the
 * map also enforces uniqueness for free: registering the same identifier twice is
 * detected before anything is overwritten.</p>
 */
public class Park {

    private final String name;
    private final Map<String, Attraction> attractions = new HashMap<>();
    private final ParkLedger ledger = new ParkLedger();

    /**
     * @param name the park's display name
     */
    public Park(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Park name is required.");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    /** The tally every attraction in this park reports into. */
    public ParkLedger getLedger() {
        return ledger;
    }

    public int getAttractionCount() {
        return attractions.size();
    }

    /** A copy of the registered attractions, so callers cannot add or remove them here. */
    public Collection<Attraction> getAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /**
     * Adds an attraction to the park. Duplicate identifiers are refused rather than
     * silently replacing the existing attraction, because every later lookup depends on
     * the identifier pointing at exactly one object.
     *
     * @return true if the attraction is now part of the park
     */
    public boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("[Park] registration refused: no attraction given.");
            return false;
        }
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("[Park] registration refused: identifier " + attraction.getId()
                    + " is already used by " + attractions.get(attraction.getId()).getName() + ".");
            return false;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("[Park] registered " + attraction.getKind().toLowerCase() + ": "
                + attraction.getId() + " " + attraction.getName() + ".");
        return true;
    }

    /**
     * Looks an attraction up without printing anything. Loading code and report code use
     * this so that rebuilding a park from a file does not fill the console with lookups.
     *
     * @return the attraction, or null when the identifier is not registered
     */
    public Attraction getAttraction(String id) {
        return id == null ? null : attractions.get(id.trim());
    }

    /**
     * Looks an attraction up by identifier in one step and reports the result, which is
     * what a person at the park office would want to see.
     *
     * @return the attraction, or null when the identifier is not registered
     */
    public Attraction findAttraction(String id) {
        if (id == null) {
            System.out.println("[Park] lookup refused: no identifier given.");
            return null;
        }
        Attraction attraction = attractions.get(id.trim());
        if (attraction == null) {
            System.out.println("[Park] lookup: no attraction with identifier " + id + ".");
            return null;
        }
        System.out.println("[Park] lookup " + id + " -> " + attraction);
        return attraction;
    }

    /**
     * Reports how many seats one attraction has served today. A visitor who rode three
     * times is counted three times, because these are seats, not people.
     */
    public int reportSeatsServed(String id) {
        Attraction attraction = attractions.get(id == null ? null : id.trim());
        if (attraction == null) {
            System.out.println("[Park] seat report: no attraction with identifier " + id + ".");
            return 0;
        }
        System.out.println("[Park] seats served by " + id + " (" + attraction.getName() + "): "
                + attraction.getServedCount() + " seat(s) across " + attraction.getCyclesRun() + " cycle(s).");
        return attraction.getServedCount();
    }

    /**
     * Reports how many different people the park has admitted today. The same visitor
     * attending several attractions is counted once, which is why this number comes from
     * the ledger's set instead of adding up the individual histories.
     */
    public void reportDistinctVisitors() {
        System.out.println("[Park] distinct visitors served today: " + ledger.getDistinctVisitorCount()
                + " (total seats served: " + ledger.getTotalServices() + ").");
    }
}