/**
 * The contract shared by everything park staff can inspect for safety: rides, toilets,
 * and in the future car parks or first-aid stations.
 *
 * <p>The contract deliberately holds <b>only</b> what every inspectable thing has in
 * common: it can be inspected, it records the outcome, it reports its status, and it
 * cannot be used while the inspection is under way. Nothing about waiting lines, visitor
 * capacity or running cycles belongs here, because a toilet must be able to honour
 * exactly the same contract as a roller coaster (Part 2).</p>
 *
 * <p>This is an interface rather than an abstract class because Java allows only one
 * superclass: {@code Ride} already extends {@link Attraction} and could not also extend
 * an "AbstractInspectable", while {@code Toilet} is not an attraction at all. The shared
 * implementation lives in {@link InspectionState}, which both classes hold as a
 * component and delegate to.</p>
 */
public interface Inspectable {

    /** A short label used in log messages, for example "R1 Thunder Coaster". */
    String getInspectionLabel();

    /**
     * Marks the object as closed for inspection. From this moment it must not be used.
     *
     * @param inspector the staff member carrying out the inspection
     */
    void startInspection(Staff inspector);

    /**
     * Records the outcome of the inspection and reopens the object.
     *
     * @param result the outcome, for example "PASSED"
     */
    void completeInspection(String result);

    /** @return true while an inspection is in progress */
    boolean isUnderInspection();

    /** @return a one-line summary of the most recent inspection */
    String getLastInspectionSummary();
}