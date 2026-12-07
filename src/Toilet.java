/**
 * A toilet: a park facility that can be inspected but is not an attraction.
 *
 * <p>It has no waiting line, no history and no cycles - and yet staff must be able to
 * inspect it through exactly the same method that inspects a ride. That is only possible
 * because the inspection contract ({@link Inspectable}) contains nothing that belongs
 * uniquely to an attraction. Car parks and first-aid stations would slot in here with no
 * change to {@link Staff#performInspection(Inspectable, String)} (Part 2).</p>
 */
public class Toilet implements Inspectable {

    private final String id;
    private final String name;
    private final InspectionState inspection;

    /**
     * @param id   unique identifier for the facility, for example "T1"
     * @param name display name, for example "Main Plaza Toilet"
     */
    public Toilet(String id, String name) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Facility identifier is required.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Facility name is required.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.inspection = new InspectionState(this.id + " " + this.name);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // ------------------------------------------------------- Inspectable methods

    @Override
    public String getInspectionLabel() {
        return id + " " + name;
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

    @Override
    public String toString() {
        return "Toilet[" + id + " | " + name + " | underInspection=" + inspection.isUnderInspection() + "]";
    }
}