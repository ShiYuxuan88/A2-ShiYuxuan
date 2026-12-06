import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Writes and restores a versioned, UTF-8 park backup with one tab-delimited record per line. */
public final class ParkBackup {
    private static final String HEADER = "PROG2004-PARK\t1";

    private ParkBackup() {
    }

    /**
     * Saves the park while its simulation is paused. The destination is replaced
     * only after the temporary backup has been fully written and closed.
     */
    public static boolean save(ThemePark park, Path destination) {
        Path temporary = null;
        try {
            Path absolute = destination.toAbsolutePath();
            temporary = Files.createTempFile(absolute.getParent(), "park-", ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temporary)) {
                writer.write(HEADER);
                writer.newLine();
                for (Attraction attraction : park.getAttractions()) {
                    writeAttraction(writer, attraction);
                }
            }
            Files.move(temporary, absolute, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Backup: saved " + destination);
            return true;
        } catch (IOException | SecurityException error) {
            System.out.println("Backup: could not save " + destination + " (" + error.getMessage() + ").");
            return false;
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException | SecurityException error) {
                    System.out.println("Backup: could not clean up " + temporary + " (" + error.getMessage() + ").");
                }
            }
        }
    }

    private static void writeAttraction(BufferedWriter writer, Attraction attraction) throws IOException {
        synchronized (attraction) {
            String kind;
            String status = "OPEN";
            String outcome = "";
            if (attraction instanceof Ride) {
                kind = "RIDE";
                Ride ride = (Ride) attraction;
                status = ride.isOpen() ? "OPEN" : "CLOSED";
                if (ride.getLastInspection() != null) {
                    outcome = ride.getLastInspection().name();
                }
            } else if (attraction instanceof Show) {
                kind = "SHOW";
            } else {
                throw new IOException("Unsupported attraction type: " + attraction.getClass().getSimpleName());
            }

            Staff staff = attraction.getOperator();
            String fields = String.join("\t", "ATTRACTION", kind, attraction.getId(), attraction.getName(),
                    Integer.toString(attraction.getCapacity()), Integer.toString(attraction.getCycleCount()),
                    status, outcome);
            if (staff != null) {
                fields += "\t" + String.join("\t", Integer.toString(staff.getId()), staff.getName(),
                        Integer.toString(staff.getAge()), staff.getRole());
            }
            writer.write(fields);
            writer.newLine();

            for (Visitor visitor : attraction.getWaitingVisitors()) {
                writeVisitor(writer, "WAITING", attraction.getId(), visitor);
            }
            for (Visitor visitor : attraction.getVisitHistory()) {
                writeVisitor(writer, "VISIT", attraction.getId(), visitor);
            }
        }
    }

    private static void writeVisitor(BufferedWriter writer, String tag, String id, Visitor visitor)
            throws IOException {
        writer.write(String.join("\t", tag, id, Integer.toString(visitor.getId()), visitor.getName(),
                Integer.toString(visitor.getAge()), visitor.getPassType()));
        writer.newLine();
    }

    /** Restores into a fresh park, logging malformed records and continuing with the next row. */
    public static ThemePark load(Path source) {
        ThemePark restored = new ThemePark();
        int ignored = 0;
        try (BufferedReader reader = Files.newBufferedReader(source)) {
            if (!HEADER.equals(reader.readLine())) {
                System.out.println("Backup: invalid or unsupported header in " + source + ".");
                return restored;
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    restoreRow(restored, line.split("\t", -1));
                } catch (IllegalArgumentException error) {
                    ignored++;
                    System.out.println("Backup: skipped line " + lineNumber + " (" + error.getMessage() + ").");
                }
            }
        } catch (NoSuchFileException error) {
            System.out.println("Backup: file missing " + source + "; starting with an empty park.");
            return restored;
        } catch (IOException | SecurityException error) {
            System.out.println("Backup: could not read " + source + " (" + error.getMessage()
                    + "); kept " + restored.getAttractions().size() + " attraction(s) already read.");
            return restored;
        }
        System.out.println("Backup: restored " + restored.getAttractions().size() + " attraction(s) from "
                + source + "; skipped " + ignored + " record(s).");
        return restored;
    }

    private static void restoreRow(ThemePark restored, String[] fields) {
        switch (fields[0]) {
            case "ATTRACTION":
                restoreAttraction(restored, fields);
                break;
            case "WAITING":
            case "VISIT":
                restoreVisitor(restored, fields);
                break;
            default:
                throw new IllegalArgumentException("unknown record type: " + fields[0]);
        }
    }

    private static void restoreAttraction(ThemePark restored, String[] fields) {
        if (fields.length != 8 && fields.length != 12) {
            throw new IllegalArgumentException("expected 8 attraction fields or 12 with an operator");
        }

        String id = fields[2];
        String name = fields[3];
        int capacity = Integer.parseInt(fields[4]);
        int cycles = Integer.parseInt(fields[5]);
        String status = fields[6];
        if (!status.equals("OPEN") && !status.equals("CLOSED")) {
            throw new IllegalArgumentException("unknown inspection status: " + status);
        }
        InspectionOutcome outcome = fields[7].isEmpty() ? null : InspectionOutcome.valueOf(fields[7]);

        Staff operator = null;
        if (fields.length == 12) {
            operator = new Staff(Integer.parseInt(fields[8]), fields[9], Integer.parseInt(fields[10]), fields[11]);
        }

        Attraction attraction;
        if (fields[1].equals("RIDE")) {
            Ride ride = new Ride(id, name, capacity, cycles, outcome);
            if (status.equals("CLOSED")) {
                ride.beginInspection();
            }
            attraction = ride;
        } else if (fields[1].equals("SHOW") && status.equals("OPEN") && outcome == null) {
            attraction = new Show(id, name, capacity, cycles);
        } else {
            throw new IllegalArgumentException("invalid type or inspection state for attraction " + id);
        }

        if (!restored.register(attraction)) {
            throw new IllegalArgumentException("duplicate attraction ID: " + id);
        }
        if (operator != null) {
            attraction.assignOperator(operator);
        }
    }

    private static void restoreVisitor(ThemePark restored, String[] fields) {
        if (fields.length != 6) {
            throw new IllegalArgumentException("expected 6 visitor fields");
        }
        Visitor visitor = new Visitor(Integer.parseInt(fields[2]), fields[3], Integer.parseInt(fields[4]), fields[5]);
        Attraction attraction = restored.findAttraction(fields[1]);
        if (attraction == null) {
            throw new IllegalArgumentException("unknown attraction ID: " + fields[1]);
        }
        if (fields[0].equals("VISIT")) {
            attraction.recordVisit(visitor);
        } else if (!attraction.joinLine(visitor)) {
            throw new IllegalArgumentException("visitor already waiting for attraction " + fields[1]);
        }
    }
}
