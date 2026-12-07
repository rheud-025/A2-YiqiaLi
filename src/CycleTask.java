import java.util.concurrent.Callable;

/**
 * One attraction's share of a concurrent run.
 *
 * <p>Each task owns exactly one attraction for the whole run, which is the reason the
 * waiting line and the history do not need any locking: no two threads ever touch the same
 * attraction. The only state shared between tasks is the park ledger, and that is where the
 * synchronisation lives (Part 8).</p>
 *
 * <p>The task returns how many seats its own cycles served, so the caller can compare the
 * shared total against the sum of the individual results afterwards.</p>
 */
public class CycleTask implements Callable<Integer> {

    private final Attraction attraction;
    private final int cycles;

    /**
     * @param attraction the attraction this task will operate
     * @param cycles     how many cycles to attempt
     */
    public CycleTask(Attraction attraction, int cycles) {
        if (attraction == null) {
            throw new IllegalArgumentException("A cycle task needs an attraction.");
        }
        if (cycles < 0) {
            throw new IllegalArgumentException("A cycle task cannot run a negative number of cycles.");
        }
        this.attraction = attraction;
        this.cycles = cycles;
    }

    @Override
    public Integer call() {
        int seatsBefore = attraction.getServedCount();
        for (int i = 0; i < cycles; i++) {
            attraction.runCycle();
        }
        return attraction.getServedCount() - seatsBefore;
    }
}