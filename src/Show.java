/**
 * A show: a performance that goes ahead whether or not anybody is in the audience.
 *
 * <p>The shared machinery is identical to a ride's - one queue, one history, one cycle at
 * a time - but the rule that decides whether a cycle may start is different, and that
 * rule is the only thing this class has to supply (Part 2).</p>
 *
 * <p>A show is <b>not</b> {@link Inspectable}: performers are not machinery and there is
 * nothing to examine between performances, which is exactly the distinction the brief
 * draws in its capability table.</p>
 */
public class Show extends Attraction {

    /**
     * @param id            unique identifier, for example "S1"
     * @param name          display name, for example "Dolphin Show"
     * @param seatsPerCycle visitors admitted per performance
     * @param ledger        the shared park tally
     */
    public Show(String id, String name, int seatsPerCycle, ParkLedger ledger) {
        super(id, name, seatsPerCycle, ledger);
    }

    @Override
    public String getKind() {
        return "Show";
    }

    /** A performance always goes ahead: an empty house still counts as a cycle. */
    @Override
    protected boolean canRun() {
        return true;
    }

    @Override
    protected String getRefusalReason() {
        return "a show always runs.";
    }
}