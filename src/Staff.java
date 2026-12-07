/**
 * A member of park staff: a person plus the role they perform.
 *
 * <p>Staff are the only objects allowed to run an attraction or inspect a facility, so
 * this class owns the inspection workflow and is handed to attractions as their
 * operator (Part 2).</p>
 */
public class Staff extends Person {

    private final String role;

    /**
     * @param id   identifier consisting of digits only
     * @param name the staff member's name
     * @param role what the person does, for example "Attendant" or "Safety Inspector"
     * @throws IllegalArgumentException if the role is blank
     */
    public Staff(String id, String name, String role) {
        super(id, name);
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff role is required.");
        }
        this.role = role.trim();
    }

    /**
     * Convenience constructor for the common case where the caller does not know or care
     * about a role. A role is optional background information, unlike a visitor's age
     * (which the park sorts by), so defaulting it is sensible here and only here (Part 1).
     */
    public Staff(String id, String name) {
        this(id, name, "Attendant");
    }

    public String getRole() {
        return role;
    }

    /**
     * Inspects anything that honours the {@link Inspectable} contract: a ride, a toilet,
     * and later a car park or a first-aid station, without this method changing at all.
     * The object closes itself while the inspection runs and reopens when the outcome is
     * recorded.
     *
     * @param target the facility to inspect
     * @param result the outcome to record, for example "PASSED" or "FAILED - brake pads"
     * @return true if the inspection was carried out
     */
    public boolean performInspection(Inspectable target, String result) {
        if (target == null) {
            System.out.println("[Inspection] " + getName() + " cannot inspect nothing.");
            return false;
        }
        if (target.isUnderInspection()) {
            System.out.println("[Inspection] " + getName() + " skipped "
                    + target.getInspectionLabel() + ": it is already under inspection.");
            return false;
        }
        System.out.println("[Inspection] Staff " + getId() + " " + getName() + " (" + role
                + ") starts inspecting " + target.getInspectionLabel() + ".");
        target.startInspection(this);
        target.completeInspection(result);
        System.out.println("[Inspection] outcome recorded: " + target.getLastInspectionSummary() + ".");
        return true;
    }

    /** Convenience overload: the usual outcome is a pass. */
    public boolean performInspection(Inspectable target) {
        return performInspection(target, "PASSED");
    }

    @Override
    public String toString() {
        return "Staff[" + commonDetails() + " | role=" + role + "]";
    }
}