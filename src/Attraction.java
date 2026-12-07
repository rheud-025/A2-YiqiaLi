import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;

/**
 * Everything every attraction in the park shares: an identity, a waiting line, the
 * history of who has been served, the operator running it, and the machinery for
 * running one cycle.
 *
 * <p>The class is abstract on purpose. An attraction without a kind is meaningless, and
 * making the class abstract means {@code new Attraction(...)} is rejected by the compiler
 * instead of failing later at run time (Part 2).</p>
 *
 * <p><b>Template method.</b> {@link #runCycle()} is final and contains the whole shared
 * routine: check the operator, check whether the facility is closed, ask the subclass
 * whether a cycle may start, take visitors from the front of the line, archive them,
 * count the cycle and log what happened. The only thing a subclass supplies is the rule
 * ({@link #canRun()}) and the wording used when that rule says no. Ride and Show therefore
 * share one implementation of the machine but decide for themselves when it runs.</p>
 *
 * <p><b>Collections.</b> The waiting line is a {@link Queue} backed by an
 * {@link ArrayDeque} because visitors are served strictly in arrival order and the line
 * has no fixed size. The visit history is an {@link ArrayList} because it only ever grows
 * and the same visitor may legitimately appear in it several times (Part 3, Part 4).</p>
 */
public abstract class Attraction {

    private final String id;
    private final String name;
    private final int seatsPerCycle;
    private final ParkLedger ledger;

    private final Queue<Visitor> waitingLine = new ArrayDeque<>();
    private final List<Visitor> servedHistory = new ArrayList<>();

    private Staff operator;
    private int cyclesRun;

    /**
     * @param id            unique identifier used to look the attraction up in the park
     * @param name          display name, for example "Thunder Coaster"
     * @param seatsPerCycle how many visitors one cycle can serve, at least 1
     * @param ledger        the shared park tally that every service is reported to
     */
    protected Attraction(String id, String name, int seatsPerCycle, ParkLedger ledger) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction identifier is required.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction name is required.");
        }
        if (seatsPerCycle < 1) {
            throw new IllegalArgumentException("An attraction must serve at least one visitor per cycle.");
        }
        if (ledger == null) {
            throw new IllegalArgumentException("An attraction must report to the park ledger.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.seatsPerCycle = seatsPerCycle;
        this.ledger = ledger;
    }

    // ------------------------------------------------------------------ identity

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getSeatsPerCycle() {
        return seatsPerCycle;
    }

    public int getCyclesRun() {
        return cyclesRun;
    }

    public Staff getOperator() {
        return operator;
    }

    /** The kind of attraction, used in logs and in the backup file. */
    public abstract String getKind();

    // ------------------------------------------------------- rules of a cycle

    /**
     * Whether a cycle may start. A ride needs somebody waiting; a show runs whether or
     * not the house is full. This is the only behaviour the subclasses disagree about.
     */
    protected abstract boolean canRun();

    /** The reason shown in the console when {@link #canRun()} is false. */
    protected abstract String getRefusalReason();

    /**
     * Hook for facilities that can be taken out of service temporarily, such as a ride
     * closed for a safety inspection. Ordinary attractions are always available.
     */
    protected boolean isTemporarilyClosed() {
        return false;
    }

    // ------------------------------------------------------------ the operator

    /** Links a staff member to this attraction. Without one, no cycle can run. */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            System.out.println("[" + id + "] operator assignment refused: no staff member given.");
            return;
        }
        this.operator = staff;
        System.out.println("[" + id + "] operator assigned: " + staff.getId() + " " + staff.getName()
                + " (" + staff.getRole() + ").");
    }

    /** Removes the operator, after which the attraction refuses to run. */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("[" + id + "] no operator to remove.");
            return;
        }
        System.out.println("[" + id + "] operator removed: " + operator.getId() + " " + operator.getName() + ".");
        this.operator = null;
    }

    // -------------------------------------------------------- Part 3: the line

    /**
     * Adds a visitor to the back of the line. The line has no fixed capacity: visitors
     * decide for themselves whether to join, so the structure has to grow on demand.
     */
    public void joinLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[" + id + "] join refused: no visitor given.");
            return;
        }
        waitingLine.add(visitor);
        System.out.println("[" + id + "] " + visitor.getId() + " " + visitor.getName()
                + " joined the line (waiting: " + waitingLine.size() + ").");
    }

    /**
     * Removes and returns the visitor at the front of the line, which is the visitor who
     * arrived first. Returns {@code null} when the line is empty so the caller can react
     * instead of the program failing.
     */
    public Visitor serveNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("[" + id + "] cannot serve the next visitor: the line is empty.");
            return null;
        }
        System.out.println("[" + id + "] serving next in line: " + next.getId() + " " + next.getName()
                + " (waiting: " + waitingLine.size() + ").");
        return next;
    }

    /** Prints the whole line in the order the visitors joined it. */
    public void displayWaitingLine() {
        System.out.println("[" + id + "] waiting line (" + waitingLine.size() + " visitor(s), arrival order):");
        if (waitingLine.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("    " + position + ". " + visitor);
            position++;
        }
    }

    public int getWaitingCount() {
        return waitingLine.size();
    }

    /** A defensive copy of the line, in arrival order, for saving and for reporting. */
    public List<Visitor> getWaitingLineSnapshot() {
        return new ArrayList<>(waitingLine);
    }

    // --------------------------------------------------- Part 4: visit history

    /**
     * Adds one record to the history. The history is append-only and may contain the same
     * visitor more than once, because a visitor can ride the same attraction several
     * times in a day.
     */
    public void recordVisit(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[" + id + "] history record refused: no visitor given.");
            return;
        }
        servedHistory.add(visitor);
        System.out.println("[" + id + "] recorded in history: " + visitor.getId() + " " + visitor.getName()
                + " (records: " + servedHistory.size() + ").");
    }

    /**
     * Whether this person already appears in the history. The comparison goes through
     * {@link Visitor#equals(Object)}, so it matches by identity, not by name and age.
     */
    public boolean hasVisited(Visitor visitor) {
        return visitor != null && servedHistory.contains(visitor);
    }

    public int getServedCount() {
        return servedHistory.size();
    }

    /** Prints the history in the order the visitors were served. */
    public void displayServedHistory() {
        System.out.println("[" + id + "] visit history (" + servedHistory.size() + " record(s), service order):");
        if (servedHistory.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        for (Visitor visitor : servedHistory) {
            System.out.println("    " + visitor);
        }
    }

    /**
     * Prints the history ordered by age. The sort works on a copy: sorting the live list
     * would destroy the service order that the history exists to record.
     */
    public void displayHistoryByAge() {
        List<Visitor> ordered = new ArrayList<>(servedHistory);
        Collections.sort(ordered);
        System.out.println("[" + id + "] history ordered by age (" + ordered.size() + " record(s)):");
        for (Visitor visitor : ordered) {
            System.out.println("    " + visitor);
        }
    }

    /**
     * Prints the history ordered by name, with age as the tie-breaker, which is a second,
     * completely independent ordering from the one above.
     */
    public void displayHistoryByNameThenAge() {
        List<Visitor> ordered = new ArrayList<>(servedHistory);
        Collections.sort(ordered, BY_NAME_THEN_AGE);
        System.out.println("[" + id + "] history ordered by name, then age (" + ordered.size() + " record(s)):");
        for (Visitor visitor : ordered) {
            System.out.println("    " + visitor);
        }
    }

    /**
     * An explicit comparator rather than a lambda, because the second sort key has to be
     * visible and explained: same name means the younger visitor comes first.
     */
    private static final Comparator<Visitor> BY_NAME_THEN_AGE = new Comparator<Visitor>() {
        @Override
        public int compare(Visitor first, Visitor second) {
            int byName = first.getName().compareToIgnoreCase(second.getName());
            if (byName != 0) {
                return byName;
            }
            return Integer.compare(first.getAge(), second.getAge());
        }
    };

    /** A defensive copy of the history, in service order. */
    public List<Visitor> getServedHistorySnapshot() {
        return new ArrayList<>(servedHistory);
    }

    // ------------------------------------------------- Part 5: running a cycle

    /**
     * Runs exactly one cycle, if this attraction is allowed to.
     *
     * <p>The order of the checks matters and is reported honestly: no operator is a
     * staffing problem, being closed is a safety problem, and an empty line is simply a
     * quiet moment. Each refusal has its own message so the console shows the real cause.</p>
     */
    public final void runCycle() {
        if (operator == null) {
            log("cycle refused: no operator is assigned.");
            return;
        }
        if (isTemporarilyClosed()) {
            log("cycle refused: the attraction is closed for inspection.");
            return;
        }
        if (!canRun()) {
            log("cycle refused: " + getRefusalReason());
            return;
        }

        int seats = Math.min(seatsPerCycle, waitingLine.size());
        List<Visitor> taken = new ArrayList<>(seats);
        for (int i = 0; i < seats; i++) {
            Visitor visitor = waitingLine.poll();
            servedHistory.add(visitor);
            ledger.recordService(visitor);
            taken.add(visitor);
        }
        cyclesRun++;

        if (taken.isEmpty()) {
            log("cycle " + cyclesRun + " completed: served 0 visitor(s) - ran to an empty house, "
                    + "which still counts as a cycle.");
        } else {
            log("cycle " + cyclesRun + " completed: served " + taken.size() + " visitor(s) -> " + taken);
        }
    }

    // ------------------------------------------------------------- Part 7: load

    /**
     * Restores a saved state in one step, so loading code cannot leave an attraction half
     * rebuilt and no public setter has to exist for everyday use.
     *
     * @param operator  the staff member who was operating the attraction, may be null
     * @param waiting   visitors who were still waiting, in arrival order
     * @param served    visitors already served, in service order
     * @param cyclesRun how many cycles the attraction had already run
     */
    public void restoreState(Staff operator, List<Visitor> waiting, List<Visitor> served, int cyclesRun) {
        if (waiting == null || served == null) {
            throw new IllegalArgumentException("A restored attraction needs both lists.");
        }
        if (cyclesRun < 0) {
            throw new IllegalArgumentException("A restored cycle count cannot be negative.");
        }
        this.operator = operator;
        waitingLine.clear();
        waitingLine.addAll(waiting);
        servedHistory.clear();
        servedHistory.addAll(served);
        this.cyclesRun = cyclesRun;
    }

    // ------------------------------------------------------------------- output

    /** Every message from an attraction is prefixed with its identifier, so interleaved
     *  output from concurrently running attractions can still be attributed (Part 8). */
    protected void log(String message) {
        System.out.println("[" + id + "] " + message);
    }

    @Override
    public String toString() {
        String operatorText = (operator == null) ? "none" : operator.getId() + " " + operator.getName();
        return getKind() + "[" + id + " | " + name + " | seats/cycle=" + seatsPerCycle
                + " | operator=" + operatorText + " | waiting=" + waitingLine.size()
                + " | served=" + servedHistory.size() + " | cycles=" + cyclesRun + "]";
    }
}