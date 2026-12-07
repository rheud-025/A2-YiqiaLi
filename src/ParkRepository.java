import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves the whole park to a text file and loads it back, surviving the three things that
 * storage does in the real world: the file is missing, the file cannot be read or written,
 * and a line in the file is not what we expected (Part 7).
 *
 * <p><b>File format.</b> One record per line, fields separated by a pipe, the first field
 * naming the record type. Attractions are written before the operators and visitors that
 * belong to them, so a single ordered file describes the whole hierarchy:</p>
 *
 * <pre>
 * PARK|Sunnyvale Adventure Park
 * ATTRACTION|RIDE|R1|Thunder Coaster|4|3
 * OPERATOR|R1|9001|Mia Chen|Attendant
 * QUEUE|R1|1001|Ann Lee|25
 * SERVED|R1|1001|Ann Lee|25
 * </pre>
 *
 * <p><b>Why one file rather than one per attraction.</b> A single file is written and read
 * with a single stream, so "the park" is one atomic thing to back up; splitting it would
 * mean a partly restored park whenever one of the files was missing, which is precisely the
 * failure the brief asks us to handle gracefully.</p>
 *
 * <p><b>Why every failure is local.</b> A bad line is reported with its line number and
 * skipped, and reading continues, so one corrupted record costs one visitor rather than the
 * whole park. The only failures that abort are the ones where there is nothing left to read.</p>
 */
public class ParkRepository {

    private static final String DELIMITER = "|";
    private static final String TYPE_PARK = "PARK";
    private static final String TYPE_ATTRACTION = "ATTRACTION";
    private static final String TYPE_OPERATOR = "OPERATOR";
    private static final String TYPE_QUEUE = "QUEUE";
    private static final String TYPE_SERVED = "SERVED";

    private final Path file;

    /**
     * @param filePath where the backup lives, for example "park-data.txt"
     */
    public ParkRepository(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("A backup file path is required.");
        }
        this.file = Paths.get(filePath.trim());
    }

    public Path getFile() {
        return file;
    }

    // ------------------------------------------------------------------ saving

    /**
     * Writes the park's whole state: every attraction, its operator, the visitors still
     * waiting in its line and the visitors already in its history.
     *
     * @return true when the file was written completely
     */
    public boolean save(Park park) {
        if (park == null) {
            System.out.println("[Backup] saving failed: no park given.");
            return false;
        }
        // try-with-resources closes the writer on every path, including exceptions.
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("# PROG2004 Assessment 2 park backup. One record per line.");
            writer.newLine();
            writeRecord(writer, TYPE_PARK, park.getName());

            for (Attraction attraction : park.getAttractions()) {
                writeRecord(writer, TYPE_ATTRACTION, attraction.getKind().toUpperCase(),
                        attraction.getId(), safe(attraction.getName()),
                        String.valueOf(attraction.getSeatsPerCycle()),
                        String.valueOf(attraction.getCyclesRun()));

                Staff operator = attraction.getOperator();
                if (operator != null) {
                    writeRecord(writer, TYPE_OPERATOR, attraction.getId(), operator.getId(),
                            safe(operator.getName()), safe(operator.getRole()));
                }
                for (Visitor visitor : attraction.getWaitingLineSnapshot()) {
                    writeRecord(writer, TYPE_QUEUE, attraction.getId(), visitor.getId(),
                            safe(visitor.getName()), String.valueOf(visitor.getAge()));
                }
                for (Visitor visitor : attraction.getServedHistorySnapshot()) {
                    writeRecord(writer, TYPE_SERVED, attraction.getId(), visitor.getId(),
                            safe(visitor.getName()), String.valueOf(visitor.getAge()));
                }
            }
            System.out.println("[Backup] saved " + park.getAttractionCount() + " attraction(s) to "
                    + file.toAbsolutePath() + ".");
            return true;
        } catch (IOException e) {
            System.out.println("[Backup] saving to " + file.toAbsolutePath() + " failed: " + e.getMessage());
            return false;
        }
    }

    /** The delimiter is not allowed inside a field, so it is replaced when a name contains one. */
    private String safe(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(DELIMITER, "/");
    }

    private void writeRecord(BufferedWriter writer, String... fields) throws IOException {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                line.append(DELIMITER);
            }
            line.append(fields[i]);
        }
        writer.write(line.toString());
        writer.newLine();
    }

    // ----------------------------------------------------------------- loading

    /**
     * Rebuilds a park from the backup file.
     *
     * @param parkName the name to give the restored park
     * @return a working park; empty when the file is missing, unreadable, or empty
     */
    public Park load(String parkName) {
        Park park = new Park(parkName);

        if (!Files.exists(file)) {
            System.out.println("[Restore] no backup file at " + file.toAbsolutePath()
                    + "; starting with an empty park instead of failing.");
            return park;
        }

        List<String> lines = new ArrayList<>();
        List<Integer> lineNumbers = new ArrayList<>();
        int skipped = 0;

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int number = 0;
            while ((line = reader.readLine()) != null) {
                number++;
                if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                    continue;
                }
                lines.add(line.trim());
                lineNumbers.add(number);
            }
        } catch (IOException e) {
            System.out.println("[Restore] could not read " + file.toAbsolutePath() + ": " + e.getMessage()
                    + "; starting with an empty park.");
            return park;
        }

        // Pass 1: create the attractions, so later records have something to attach to.
        Map<String, Integer> savedCycles = new HashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (!line.startsWith(TYPE_ATTRACTION + DELIMITER)) {
                continue;
            }
            try {
                String[] parts = split(line);
                requireFields(parts, 6, TYPE_ATTRACTION);
                String kind = parts[1].trim().toUpperCase();
                String id = parts[2].trim();
                String name = parts[3].trim();
                int seats = Integer.parseInt(parts[4].trim());
                int cycles = Integer.parseInt(parts[5].trim());

                Attraction attraction;
                if ("RIDE".equals(kind)) {
                    attraction = new Ride(id, name, seats, park.getLedger());
                } else if ("SHOW".equals(kind)) {
                    attraction = new Show(id, name, seats, park.getLedger());
                } else {
                    throw new IllegalArgumentException("unknown attraction kind \"" + kind + "\"");
                }
                if (!park.registerAttraction(attraction)) {
                    throw new IllegalArgumentException("duplicate identifier " + id);
                }
                savedCycles.put(id, cycles);
            } catch (RuntimeException e) {
                skipped++;
                System.out.println("[Restore] line " + lineNumbers.get(i) + " skipped: " + e.getMessage());
            }
        }

        // Pass 2: collect the operator, the waiting line and the history of each attraction.
        Map<String, Staff> operators = new HashMap<>();
        Map<String, List<Visitor>> waiting = new HashMap<>();
        Map<String, List<Visitor>> served = new HashMap<>();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String type = line.split("\\" + DELIMITER, 2)[0];
            if (TYPE_PARK.equals(type) || TYPE_ATTRACTION.equals(type)) {
                continue;
            }
            try {
                String[] parts = split(line);
                if (TYPE_OPERATOR.equals(type)) {
                    requireFields(parts, 5, TYPE_OPERATOR);
                    String attractionId = knownAttraction(park, parts[1]);
                    operators.put(attractionId, new Staff(parts[2].trim(), parts[3].trim(), parts[4].trim()));
                } else if (TYPE_QUEUE.equals(type)) {
                    requireFields(parts, 5, TYPE_QUEUE);
                    String attractionId = knownAttraction(park, parts[1]);
                    addTo(waiting, attractionId,
                            new Visitor(parts[2].trim(), parts[3].trim(), Integer.parseInt(parts[4].trim())));
                } else if (TYPE_SERVED.equals(type)) {
                    requireFields(parts, 5, TYPE_SERVED);
                    String attractionId = knownAttraction(park, parts[1]);
                    addTo(served, attractionId,
                            new Visitor(parts[2].trim(), parts[3].trim(), Integer.parseInt(parts[4].trim())));
                } else {
                    throw new IllegalArgumentException("unknown record type \"" + type + "\"");
                }
            } catch (RuntimeException e) {
                skipped++;
                System.out.println("[Restore] line " + lineNumbers.get(i) + " skipped: " + e.getMessage());
            }
        }

        // Pass 3: apply everything in one go, so an attraction is never half restored.
        for (Attraction attraction : park.getAttractions()) {
            String id = attraction.getId();
            List<Visitor> queue = waiting.get(id);
            List<Visitor> history = served.get(id);
            attraction.restoreState(operators.get(id),
                    queue == null ? new ArrayList<Visitor>() : queue,
                    history == null ? new ArrayList<Visitor>() : history,
                    savedCycles.containsKey(id) ? savedCycles.get(id) : 0);
        }

        System.out.println("[Restore] finished reading " + file.toAbsolutePath() + ": "
                + park.getAttractionCount() + " attraction(s) restored, " + skipped + " line(s) skipped.");
        return park;
    }

    private String[] split(String line) {
        return line.split("\\" + DELIMITER, -1);
    }

    private void requireFields(String[] parts, int expected, String type) {
        if (parts.length != expected) {
            throw new IllegalArgumentException(type + " record needs " + expected + " fields but has "
                    + parts.length);
        }
    }

    /** Confirms a record refers to an attraction that has already been created. */
    private String knownAttraction(Park park, String attractionId) {
        String id = attractionId.trim();
        if (park.getAttraction(id) == null) {
            throw new IllegalArgumentException("record refers to unknown attraction " + id);
        }
        return id;
    }

    private void addTo(Map<String, List<Visitor>> map, String key, Visitor visitor) {
        List<Visitor> list = map.get(key);
        if (list == null) {
            list = new ArrayList<>();
            map.put(key, list);
        }
        list.add(visitor);
    }
}