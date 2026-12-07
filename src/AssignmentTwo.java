import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * PROG2004 Object Oriented Programming - Assessment 2.
 *
 * <p>The backbone of a theme park attraction and visitor management system: the classes,
 * the relationships between them and the collections that hold the data. There is no user
 * interface and no real staff or visitors; {@link #main(String[])} is a scripted simulation
 * of one day of operation that exercises each of the eight parts of the brief in turn and
 * prints every state change, because the console is the only window into the system.</p>
 *
 * <p>Each part is demonstrated independently in its own method, so a reader can follow one
 * part of the assignment without having to read the whole day.</p>
 */
public class AssignmentTwo {

    private static final String BACKUP_FILE = "park-data.txt";
    private static final String DAMAGED_FILE = "park-data-damaged.txt";

    public static void main(String[] args) {
        partOne();
        partTwo();
        partThree();
        partFour();
        partFive();
        partSix();
        partSeven();
        partEight();
        System.out.println();
        System.out.println("================ END OF THE SIMULATED DAY ================");
    }

    // ======================================================================
    // PART 1 - Modelling the park's people
    // ======================================================================

    private static void partOne() {
        section(1, "Modelling the park's people");

        Staff attendant = new Staff("9001", "Mia Chen");
        Staff inspector = new Staff("9002", "Noah Patel", "Safety Inspector");
        System.out.println("Two staff members (the second uses the defaulted role constructor):");
        System.out.println("  " + attendant);
        System.out.println("  " + inspector);

        List<Visitor> visitors = new ArrayList<>(Arrays.asList(
                visitor("1001", "Ann Lee", 34),
                visitor("1002", "Ben Carter", 12),
                visitor("1003", "Chloe Ng", 67),
                visitor("1004", "Dev Shah", 25),
                visitor("1005", "Ella Brooks", 8)));
        System.out.println("\nFive visitors, printed with all of their details:");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }

        // Visitors are Comparable, so a plain sort orders them by age with no comparator.
        Collections.sort(visitors);
        System.out.println("\nThe same visitors ordered by age:");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }

        // Identity, not name and age, decides whether two objects are the same person.
        Visitor samePerson = visitor("1001", "Ann Lee", 34);
        System.out.println("\nA second object with ID 1001 is the same person: "
                + visitors.contains(samePerson) + " (equals matches on ID).");
        Visitor sameAgeDifferentPerson = visitor("1006", "Finn Ward", 34);
        System.out.println("A different person of the same age is not the same visitor: equals returns "
                + sameAgeDifferentPerson.equals(samePerson) + " (same age, different ID).");

        // An object can never be constructed in an invalid state.
        try {
            visitor("10A", "Broken ID", 20);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid visitor rejected at construction: " + e.getMessage());
        }
    }

    // ======================================================================
    // PART 2 - Modelling the park's attractions and their capabilities
    // ======================================================================

    private static void partTwo() {
        section(2, "Modelling the park's attractions and their capabilities");

        ParkLedger ledger = new ParkLedger();
        Ride coaster = new Ride("R1", "Thunder Coaster", 4, ledger);
        Show dolphinShow = new Show("S1", "Dolphin Show", 6, ledger);
        Toilet toilet = new Toilet("T1", "Main Plaza Toilet");

        System.out.println("A ride, a show and a toilet:");
        System.out.println("  " + coaster);
        System.out.println("  " + dolphinShow);
        System.out.println("  " + toilet);

        Staff attendant = new Staff("9001", "Mia Chen");
        Staff inspector = new Staff("9002", "Noah Patel", "Safety Inspector");

        System.out.println("\nAssigning, removing and re-assigning an operator:");
        coaster.assignOperator(attendant);
        coaster.removeOperator();
        coaster.assignOperator(attendant);

        System.out.println("\nA ride inspected in one call, recording the outcome:");
        inspector.performInspection(coaster, "PASSED - restraints and brakes checked");

        System.out.println("\nThe same ride during an inspection that is still running:");
        coaster.startInspection(inspector);
        System.out.println("  is the ride closed for inspection? " + coaster.isUnderInspection());
        coaster.runCycle();
        coaster.completeInspection("PASSED after re-check");

        System.out.println("\nA toilet inspected through exactly the same staff method:");
        inspector.performInspection(toilet, "PASSED - cleaned and signed off");

        System.out.println("\nLast inspection summaries:");
        System.out.println("  " + coaster.getLastInspectionSummary());
        System.out.println("  " + toilet.getLastInspectionSummary());

        // A show has no technical machinery to examine, so it is not Inspectable at all:
        // inspector.performInspection(dolphinShow, "PASSED") does not compile. That is the
        // capability model doing its job rather than a missing feature.
        System.out.println("\nA show is not Inspectable, so the compiler rejects inspecting one:");
        System.out.println("  " + dolphinShow.getKind() + " " + dolphinShow.getId()
                + " has no inspection contract, by design.");
    }

    // ======================================================================
    // PART 3 - The waiting line
    // ======================================================================

    private static void partThree() {
        section(3, "The waiting line");

        Ride coaster = new Ride("R1", "Thunder Coaster", 4, new ParkLedger());
        System.out.println("Four visitors join the line in this order:");
        coaster.joinLine(visitor("1001", "Ann Lee", 34));
        coaster.joinLine(visitor("1002", "Ben Carter", 12));
        coaster.joinLine(visitor("1003", "Chloe Ng", 67));
        coaster.joinLine(visitor("1004", "Dev Shah", 25));

        System.out.println();
        coaster.displayWaitingLine();

        System.out.println("\nThe visitor who arrived first is served first:");
        Visitor next = coaster.serveNextVisitor();
        System.out.println("  returned by serveNextVisitor(): " + next);

        System.out.println();
        coaster.displayWaitingLine();

        System.out.println("\nServing the rest, then one more time on an empty line:");
        coaster.serveNextVisitor();
        coaster.serveNextVisitor();
        coaster.serveNextVisitor();
        coaster.serveNextVisitor();

        System.out.println();
        coaster.displayWaitingLine();
    }

    // ======================================================================
    // PART 4 - The visit history
    // ======================================================================

    private static void partFour() {
        section(4, "The visit history");

        Ride coaster = new Ride("R1", "Thunder Coaster", 4, new ParkLedger());
        Visitor ann = visitor("1001", "Ann Lee", 34);
        Visitor ben = visitor("1002", "Ben Carter", 12);
        Visitor chloe = visitor("1003", "Chloe Ng", 67);
        Visitor dev = visitor("1004", "Dev Shah", 25);
        Visitor annSecondRide = visitor("1001", "Ann Lee", 34);

        System.out.println("Recording five visits, where 1001 rode twice:");
        coaster.recordVisit(ann);
        coaster.recordVisit(ben);
        coaster.recordVisit(chloe);
        coaster.recordVisit(dev);
        coaster.recordVisit(annSecondRide);

        System.out.println();
        coaster.displayServedHistory();

        System.out.println("\nMembership is decided by identity, so a freshly built object works:");
        System.out.println("  has 1003 visited? " + coaster.hasVisited(visitor("1003", "Chloe Ng", 67)));
        System.out.println("  has 1005 visited? " + coaster.hasVisited(visitor("1005", "Ella Brooks", 8)));
        System.out.println("  records in the history: " + coaster.getServedCount()
                + " (Ann appears twice because she rode twice)");

        System.out.println();
        coaster.displayHistoryByAge();

        System.out.println();
        coaster.displayHistoryByNameThenAge();

        System.out.println("\nThe history itself is still in service order after both sorts:");
        coaster.displayServedHistory();
    }

    // ======================================================================
    // PART 5 - Operating an attraction
    // ======================================================================

    private static void partFive() {
        section(5, "Operating an attraction");

        ParkLedger ledger = new ParkLedger();
        Ride coaster = new Ride("R1", "Thunder Coaster", 3, ledger);
        Show dolphinShow = new Show("S1", "Dolphin Show", 6, ledger);
        Staff attendant = new Staff("9001", "Mia Chen");
        Staff inspector = new Staff("9002", "Noah Patel", "Safety Inspector");

        System.out.println("Five visitors join the ride's line, but nobody is operating it yet:");
        for (int i = 1; i <= 5; i++) {
            coaster.joinLine(visitor("20" + i, "Guest " + i, 20 + i));
        }
        coaster.runCycle();

        System.out.println("\nOperator assigned, so the first cycle can run (3 seats per cycle):");
        coaster.assignOperator(attendant);
        System.out.println("  waiting before: " + coaster.getWaitingCount()
                + ", cycles before: " + coaster.getCyclesRun());
        coaster.runCycle();
        System.out.println("  waiting after: " + coaster.getWaitingCount()
                + ", cycles after: " + coaster.getCyclesRun()
                + ", served so far: " + coaster.getServedCount());

        System.out.println("\nThe next cycle takes the remaining two visitors:");
        coaster.runCycle();
        System.out.println();

        System.out.println("Now the line is empty, so the ride refuses:");
        coaster.runCycle();

        System.out.println("\nWhile the ride is closed for inspection it refuses as well:");
        coaster.startInspection(inspector);
        coaster.joinLine(visitor("206", "Guest 6", 26));
        coaster.runCycle();
        coaster.completeInspection("PASSED");

        System.out.println();
        coaster.displayWaitingLine();
        System.out.println();
        coaster.displayServedHistory();

        System.out.println("\nA show runs whether or not anybody is waiting:");
        dolphinShow.assignOperator(attendant);
        dolphinShow.runCycle();
        dolphinShow.runCycle();
        System.out.println("  show cycles: " + dolphinShow.getCyclesRun()
                + ", seats served: " + dolphinShow.getServedCount());

        System.out.println("\nBoth attractions report to the shared ledger: "
                + ledger.getTotalServices() + " seat(s) served today.");
    }

    // ======================================================================
    // PART 6 - Managing the park
    // ======================================================================

    private static void partSix() {
        section(6, "Managing the park");

        Park park = new Park("Sunnyvale Adventure Park");
        ParkLedger ledger = park.getLedger();
        Ride coaster = new Ride("R1", "Thunder Coaster", 3, ledger);
        Ride wheel = new Ride("R2", "Ferris Wheel", 5, ledger);
        Show dolphinShow = new Show("S1", "Dolphin Show", 8, ledger);

        System.out.println("Registering attractions, including one identifier already in use:");
        park.registerAttraction(coaster);
        park.registerAttraction(wheel);
        park.registerAttraction(dolphinShow);
        park.registerAttraction(new Show("S1", "Second Dolphin Show", 4, ledger));

        Staff attendant = new Staff("9001", "Mia Chen");
        coaster.assignOperator(attendant);
        wheel.assignOperator(attendant);
        dolphinShow.assignOperator(attendant);

        Visitor ann = visitor("1001", "Ann Lee", 34);
        Visitor ben = visitor("1002", "Ben Carter", 12);
        Visitor chloe = visitor("1003", "Chloe Ng", 67);
        Visitor dev = visitor("1004", "Dev Shah", 25);

        System.out.println("\nVisitors join lines; Ann goes to two different attractions:");
        coaster.joinLine(ann);
        coaster.joinLine(ben);
        coaster.joinLine(chloe);
        wheel.joinLine(ann);
        wheel.joinLine(dev);
        dolphinShow.joinLine(chloe);

        System.out.println();
        coaster.runCycle();
        wheel.runCycle();
        dolphinShow.runCycle();

        System.out.println("\nAnn rides the coaster a second time, which is a second seat "
                + "but not a second person:");
        coaster.joinLine(visitor("1001", "Ann Lee", 34));
        coaster.runCycle();

        System.out.println("\nLooking attractions up by identifier:");
        park.findAttraction("S1");
        park.findAttraction("X9");

        System.out.println("\nSeats served by each attraction:");
        park.reportSeatsServed("R1");
        park.reportSeatsServed("R2");
        park.reportSeatsServed("S1");

        System.out.println("\nAcross the whole park:");
        park.reportDistinctVisitors();
        System.out.println("  four different people were served, one of them twice.");
    }

    // ======================================================================
    // PART 7 - Backing up and restoring the park
    // ======================================================================

    private static void partSeven() {
        section(7, "Backing up and restoring the park");

        Park original = buildSamplePark();
        System.out.println("The park to be saved has " + original.getAttractionCount() + " attractions:");
        for (Attraction attraction : original.getAttractions()) {
            System.out.println("  " + attraction);
        }

        ParkRepository repository = new ParkRepository(BACKUP_FILE);
        System.out.println("\nSaving:");
        boolean saved = repository.save(original);
        System.out.println("  save returned " + saved);

        System.out.println("\nRestoring into a brand new park object:");
        Park restored = repository.load("Sunnyvale Adventure Park (restored)");
        compareParks(original, restored);

        System.out.println("\nLoading when the backup file is simply not there:");
        Park empty = new ParkRepository("no-such-backup.txt").load("Empty Park");
        System.out.println("  park built anyway, with " + empty.getAttractionCount() + " attraction(s).");

        System.out.println("\nLoading a hand-damaged file, one good record after another:");
        ParkRepository damaged = new ParkRepository(DAMAGED_FILE);
        writeDamagedFile(damaged.getFile());
        Park partial = damaged.load("Partly Corrupted Park");
        System.out.println("  the good records survived:");
        for (Attraction attraction : partial.getAttractions()) {
            System.out.println("    " + attraction.getId() + " " + attraction.getName()
                    + " -> waiting=" + attraction.getWaitingCount()
                    + ", served=" + attraction.getServedCount()
                    + ", cycles=" + attraction.getCyclesRun());
        }
    }

    /** Builds a park with operators, waiting visitors and served visitors, for the backup. */
    private static Park buildSamplePark() {
        Park park = new Park("Sunnyvale Adventure Park");
        ParkLedger ledger = park.getLedger();
        Ride coaster = new Ride("R1", "Thunder Coaster", 3, ledger);
        Show dolphinShow = new Show("S1", "Dolphin Show", 8, ledger);
        park.registerAttraction(coaster);
        park.registerAttraction(dolphinShow);

        Staff attendant = new Staff("9001", "Mia Chen");
        coaster.assignOperator(attendant);
        dolphinShow.assignOperator(attendant);

        coaster.joinLine(visitor("1001", "Ann Lee", 34));
        coaster.joinLine(visitor("1002", "Ben Carter", 12));
        coaster.joinLine(visitor("1003", "Chloe Ng", 67));
        coaster.joinLine(visitor("1004", "Dev Shah", 25));
        coaster.runCycle();

        dolphinShow.joinLine(visitor("1005", "Ella Brooks", 8));
        dolphinShow.runCycle();

        return park;
    }

    /**
     * Writes a small file by hand in which three of the lines are broken in three different
     * ways: a non-numeric age, a reference to an attraction that does not exist, and a
     * record with too few fields.
     */
    private static void writeDamagedFile(Path file) {
        List<String> lines = Arrays.asList(
                "# a deliberately damaged backup, written by AssignmentTwo",
                "PARK|Damaged Park",
                "ATTRACTION|RIDE|R1|Thunder Coaster|4|2",
                "OPERATOR|R1|9001|Mia Chen|Attendant",
                "QUEUE|R1|1001|Ann Lee|34",
                "QUEUE|R1|1002|Ben Carter|not-a-number",
                "SERVED|R1|1003|Chloe Ng|67",
                "SERVED|R9|1004|Dev Shah|25",
                "QUEUE|R1|1005");
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
            System.out.println("  wrote a damaged file with 3 bad lines to " + file.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("  could not write the damaged file: " + e.getMessage());
        }
    }

    /** Compares a saved park with the restored one, attraction by attraction. */
    private static void compareParks(Park original, Park restored) {
        System.out.println("  comparing the original with the restored park:");
        if (original.getAttractionCount() != restored.getAttractionCount()) {
            System.out.println("  MISMATCH: " + original.getAttractionCount() + " attraction(s) saved but "
                    + restored.getAttractionCount() + " restored.");
        }
        for (Attraction before : original.getAttractions()) {
            Attraction after = restored.getAttraction(before.getId());
            if (after == null) {
                System.out.println("  MISMATCH: " + before.getId() + " is missing after the restore.");
                continue;
            }
            boolean same = before.getSeatsPerCycle() == after.getSeatsPerCycle()
                    && before.getWaitingCount() == after.getWaitingCount()
                    && before.getServedCount() == after.getServedCount()
                    && before.getCyclesRun() == after.getCyclesRun()
                    && operatorText(before.getOperator()).equals(operatorText(after.getOperator()))
                    && sameVisitors(before.getWaitingLineSnapshot(), after.getWaitingLineSnapshot())
                    && sameVisitors(before.getServedHistorySnapshot(), after.getServedHistorySnapshot());
            System.out.println("  " + (same ? "OK   " : "DIFF ") + before.getId() + " " + before.getName()
                    + ": waiting " + after.getWaitingCount() + "/" + before.getWaitingCount()
                    + ", served " + after.getServedCount() + "/" + before.getServedCount()
                    + ", cycles " + after.getCyclesRun() + "/" + before.getCyclesRun()
                    + ", operator " + operatorText(after.getOperator()));
        }
    }

    private static String operatorText(Staff staff) {
        return staff == null ? "none" : staff.getId() + " " + staff.getName();
    }

    /** Compares two lists of visitors position by position, by identifier. */
    private static boolean sameVisitors(List<Visitor> first, List<Visitor> second) {
        if (first.size() != second.size()) {
            return false;
        }
        for (int i = 0; i < first.size(); i++) {
            if (!first.get(i).getId().equals(second.get(i).getId())) {
                return false;
            }
        }
        return true;
    }

    // ======================================================================
    // PART 8 - Running the park concurrently
    // ======================================================================

    private static void partEight() {
        section(8, "Running the park concurrently");

        Park park = new Park("Sunnyvale Adventure Park (concurrent)");
        ParkLedger ledger = park.getLedger();
        Ride coaster = new Ride("R1", "Thunder Coaster", 3, ledger);
        Ride wheel = new Ride("R2", "Ferris Wheel", 5, ledger);
        Show dolphinShow = new Show("S1", "Dolphin Show", 6, ledger);
        park.registerAttraction(coaster);
        park.registerAttraction(wheel);
        park.registerAttraction(dolphinShow);

        Staff attendant = new Staff("9001", "Mia Chen");
        coaster.assignOperator(attendant);
        wheel.assignOperator(attendant);
        dolphinShow.assignOperator(attendant);

        for (int i = 1; i <= 12; i++) {
            coaster.joinLine(visitor("30" + i, "Coaster Guest " + i, 18 + i));
        }
        for (int i = 1; i <= 9; i++) {
            wheel.joinLine(visitor("40" + i, "Wheel Guest " + i, 20 + i));
        }
        // The show has nobody waiting, and still runs.

        System.out.println("Three attractions start their cycles at the same time:");
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<Integer>> results = new ArrayList<>();
        results.add(pool.submit(new CycleTask(coaster, 5)));
        results.add(pool.submit(new CycleTask(wheel, 3)));
        results.add(pool.submit(new CycleTask(dolphinShow, 2)));

        int seatsFromTasks = 0;
        try {
            for (Future<Integer> result : results) {
                seatsFromTasks += result.get();   // blocks until every task has finished
            }
            System.out.println("\nAll tasks finished. Seats reported by the tasks themselves: " + seatsFromTasks);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("The main thread was interrupted while waiting: " + e.getMessage());
        } catch (ExecutionException e) {
            System.out.println("A task failed: " + e.getCause());
        } finally {
            pool.shutdown();
        }

        int seatsFromHistories = 0;
        for (Attraction attraction : park.getAttractions()) {
            seatsFromHistories += attraction.getServedCount();
        }
        System.out.println("Seats counted in the attractions' own histories: " + seatsFromHistories);
        System.out.println("Seats counted by the shared ledger: " + ledger.getTotalServices());
        System.out.println("Different visitors served: " + ledger.getDistinctVisitorCount());
        System.out.println("The three numbers agree, because every service went through "
                + "the one synchronised method in ParkLedger.");
    }

    // ======================================================================
    // Shared helpers
    // ======================================================================

    private static Visitor visitor(String id, String name, int age) {
        return new Visitor(id, name, age);
    }

    private static void section(int part, String title) {
        System.out.println();
        System.out.println("======================================================================");
        System.out.println("PART " + part + " - " + title);
        System.out.println("======================================================================");
    }
}