/**
 * A ride: machinery that only runs when there is somebody to ride it, and that must be
 * inspected for technical safety from time to time.
 *
 * <p>A ride is the clearest example of the two capabilities being separate: it is an
 * {@link Attraction} (it has a queue, a history and cycles) and it is also
 * {@link Inspectable} (it can be closed and examined). A show has the first capability
 * and not the second, and a toilet has the second and not the first.</p>
 */
public class Ride extends Attraction implements Inspectable {

    /**
     * Inspection bookkeeping lives in a component because Ride already extends Attraction
     * and Java allows a single superclass; the ride forwards the Inspectable methods to it.
     */
    private final InspectionState inspection;

    /**
     * @param id            unique identifier, for example "R1"
     * @param name          display name, for example "Thunder Coaster"
     * @param seatsPerCycle visitors served per cycle
     * @param ledger        the shared park tally
     */
    public Ride(String id, String name, int seatsPerCycle, ParkLedger ledger) {
        super(id, name, seatsPerCycle, ledger);
        this.inspection = new InspectionState(getId() + " " + getName());
    }

    @Override
    public String getKind() {
        return "Ride";
    }

    /** A ride does nothing when nobody is waiting: there is no show to perform. */
    @Override
    protected boolean canRun() {
        return getWaitingCount() > 0;
    }

    @Override
    protected String getRefusalReason() {
        return "nobody is waiting in the line.";
    }

    /** While the safety inspection is running, the ride is closed and may not run. */
    @Override
    protected boolean isTemporarilyClosed() {
        return inspection.isUnderInspection();
    }

    // ------------------------------------------------------- Inspectable methods

    @Override
    public String getInspectionLabel() {
        return getId() + " " + getName();
    }

    @Override
    public void startInspection(Staff inspector) {
        inspection.start(inspector);
    }

    @Override
    public void completeInspection(String result) {
        inspection.complete(result);
    }

    @Override
    public boolean isUnderInspection() {
        return inspection.isUnderInspection();
    }

    @Override
    public String getLastInspectionSummary() {
        return inspection.summary();
    }
}