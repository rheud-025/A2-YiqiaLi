/**
 * The inspection bookkeeping shared by every {@link Inspectable} object.
 *
 * <p>A ride and a toilet have nothing else in common, and because {@code Ride} already
 * extends {@link Attraction} they cannot share inspection behaviour through a second
 * superclass. They therefore <b>contain</b> one of these objects and delegate to it:
 * the state machine (open -&gt; inspected -&gt; reopened) is written once, and each facility
 * only forwards the five interface methods. This is composition used where inheritance
 * is not available (Part 2).</p>
 */
public class InspectionState {

    private final String label;

    private boolean underInspection;
    private String lastResult = "never inspected";
    private String lastInspector = "-";

    /**
     * @param label how this facility is named in the console, for example "R1 Thunder Coaster"
     */
    public InspectionState(String label) {
        if (label == null || label.trim().isEmpty()) {
            throw new IllegalArgumentException("An inspection label is required.");
        }
        this.label = label.trim();
    }

    /**
     * Closes the facility. Guarded so a second inspector cannot silently take over an
     * inspection that is already running.
     */
    public void start(Staff inspector) {
        if (inspector == null) {
            throw new IllegalArgumentException("An inspection needs a staff member.");
        }
        if (underInspection) {
            System.out.println("[Inspection] " + label + " is already under inspection by "
                    + lastInspector + "; request ignored.");
            return;
        }
        underInspection = true;
        lastInspector = inspector.getId() + " " + inspector.getName();
        System.out.println("[Inspection] " + label + " is now CLOSED for inspection (inspector: "
                + lastInspector + ").");
    }

    /** Records the outcome and reopens the facility so it can be used again. */
    public void complete(String result) {
        if (!underInspection) {
            System.out.println("[Inspection] " + label
                    + " is not under inspection, so there is nothing to record.");
            return;
        }
        underInspection = false;
        lastResult = (result == null || result.trim().isEmpty()) ? "UNKNOWN" : result.trim().toUpperCase();
        System.out.println("[Inspection] " + label + " inspection recorded as " + lastResult
                + "; the object is REOPENED.");
    }

    public boolean isUnderInspection() {
        return underInspection;
    }

    public String summary() {
        if ("never inspected".equals(lastResult)) {
            return label + ": never inspected";
        }
        return label + ": last inspection " + lastResult + " by " + lastInspector;
    }
}