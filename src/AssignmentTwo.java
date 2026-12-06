import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;

/** Runs the scripted one-day theme park demonstration. */
public final class AssignmentTwo {
    private AssignmentTwo() {
    }

    /** Runs each part with its own example data. */
    public static void main(String[] args) {
        // Part 1: Model the park's people.
        section(1, "Park people and age ordering");
        demonstratePeople();

        // Part 2: Model attractions and inspectable facilities.
        section(2, "Attractions and safety inspections");
        demonstrateAttractions();

        // Part 3: Serve the waiting line in arrival order.
        section(3, "First-in, first-out waiting line");
        demonstrateQueue();

        // Part 4: Record visits and show two sorted views.
        section(4, "Visit history and ordering");
        demonstrateHistory();

        // Part 5: Run ride and show cycles.
        section(5, "Cycle capacity and operating rules");
        demonstrateCycles();

        // Part 6: Register attractions and report seats and unique visitors.
        section(6, "Park registry and attendance");
        demonstratePark();

        // Part 7: Back up and restore the park, including recoverable file errors.
        section(7, "Backup, restore and recovery");
        demonstrateBackup();

        // Part 8: Operate attractions together and verify the shared count.
        section(8, "Concurrent attraction cycles");
        demonstrateConcurrency();
    }

    private static void demonstratePeople() {
        Staff operator = new Staff(10, "Morgan Lee", 34, "Ride operator");
        List<Visitor> visitors = new ArrayList<>();
        visitors.add(new Visitor(103, "Alex Chen", 27, "Annual pass"));
        visitors.add(new Visitor(101, "Jamie Park", 12));
        visitors.add(new Visitor(102, "Sam Taylor", 27));
        System.out.println(operator);
        System.out.println("Visitors as created: " + visitors);
        Collections.sort(visitors);
        System.out.println("Visitors by age, then ID: " + visitors);
        try {
            new Visitor(104, "Invalid example", -1);
        } catch (IllegalArgumentException error) {
            System.out.println("Rejected visitor: " + error.getMessage());
        }
    }

    private static void demonstrateAttractions() {
        Staff inspector = new Staff(20, "Avery Singh", 41, "Safety inspector");
        Ride ride = new Ride("R20", "River Rapids", 4);
        Show show = new Show("S20", "Lantern Stage", 12);
        Toilet toilet = new Toilet("East Gate Toilets");
        System.out.println(ride);
        System.out.println(show);
        System.out.println(toilet.getName() + " open = " + toilet.isOpen());
        ride.assignOperator(inspector);
        ride.removeOperator();
        inspector.performInspection(ride, InspectionOutcome.PASSED);
        inspector.performInspection(toilet, InspectionOutcome.FOLLOW_UP_REQUIRED);
        System.out.println(ride.getName() + " last inspection = " + ride.getLastInspection());
        System.out.println(toilet.getName() + " last inspection = " + toilet.getLastInspection());
        toilet.beginInspection();
        toilet.use();
        toilet.finishInspection(InspectionOutcome.PASSED);
        toilet.use();
    }

    private static void demonstrateQueue() {
        Attraction ride = new Ride("R30", "Cedar Coaster", 2);
        Visitor first = new Visitor(303, "Nina Lee", 22);
        ride.joinLine(first);
        ride.joinLine(new Visitor(301, "Reese Hall", 30));
        ride.joinLine(new Visitor(302, "Kai Wu", 19));
        ride.joinLine(first);
        ride.displayWaitingLine();
        ride.takeNextVisitor();
        ride.displayWaitingLine();
        ride.takeNextVisitor();
        ride.takeNextVisitor();
        ride.takeNextVisitor();
    }

    private static void demonstrateHistory() {
        Attraction show = new Show("S40", "Cloud Theatre", 8);
        Visitor annual = new Visitor(403, "Alex Chen", 31, "Annual pass");
        Visitor day = new Visitor(401, "Alex Chen", 19);
        show.recordVisit(day);
        show.recordVisit(new Visitor(402, "Jamie Park", 24));
        show.recordVisit(annual);
        show.recordVisit(annual);
        show.hasServed(new Visitor(403, "Alex Chen", 31));
        show.hasServed(new Visitor(499, "Morgan Lee", 34));
        show.reportVisitCount();
        show.displayHistory();
        show.displayHistoryByAge();
        show.displayHistoryByNameThenPass();
    }

    private static void demonstrateCycles() {
        Staff operator = new Staff(50, "Jordan Bell", 33, "Attraction operator");
        Ride ride = new Ride("R50", "Sky Wheel", 2);
        Show show = new Show("S50", "Harbour Lights", 3);
        ride.joinLine(new Visitor(501, "Robin Ma", 28));
        ride.joinLine(new Visitor(502, "Billie Chan", 21));
        ride.joinLine(new Visitor(503, "Harper Ray", 35));

        reportCycleState(ride, "before");
        ride.runCycle();
        ride.assignOperator(operator);
        ride.beginInspection();
        ride.runCycle();
        ride.finishInspection(InspectionOutcome.PASSED);
        ride.runCycle();
        reportCycleState(ride, "after first dispatch");
        ride.runCycle();
        ride.runCycle();
        reportCycleState(ride, "after final dispatch");

        show.runCycle();
        show.assignOperator(operator);
        show.joinLine(new Visitor(504, "Casey Lin", 30));
        reportCycleState(show, "before");
        show.runCycle();
        show.runCycle();
        reportCycleState(show, "after the empty performance");
    }

    private static void demonstratePark() {
        ThemePark park = new ThemePark();
        Staff operator = new Staff(60, "Taylor James", 36, "Attraction operator");
        Attraction ride = new Ride("R60", "Summit Tram", 2);
        Attraction show = new Show("S60", "Forest Stage", 4);
        Attraction quietRide = new Ride("R61", "Garden Carousel", 3);

        park.register(ride);
        park.register(show);
        park.register(quietRide);
        park.register(new Show("R60", "Duplicate ID example", 3));
        park.findAttraction("R60");
        park.findAttraction("R99");

        Visitor casey = new Visitor(601, "Casey Lin", 25);
        ride.assignOperator(operator);
        ride.joinLine(casey);
        ride.runCycle();
        ride.joinLine(casey);
        ride.runCycle();

        show.assignOperator(operator);
        show.joinLine(new Visitor(601, "Casey Lin", 25));
        show.joinLine(new Visitor(602, "Ren Lopez", 29, "Annual pass"));
        show.runCycle();

        park.reportAttendance();
    }

    private static void demonstrateBackup() {
        ThemePark park = new ThemePark();
        Staff rideOperator = new Staff(70, "Jordan Bell", 33, "Ride operator");
        Staff showOperator = new Staff(71, "Maya Chen", 27, "Show operator");
        Ride ride = new Ride("R70", "Coast Flyer", 1);
        Show show = new Show("S70", "Festival Theatre", 2);
        park.register(ride);
        park.register(show);
        ride.assignOperator(rideOperator);
        show.assignOperator(showOperator);
        ride.joinLine(new Visitor(701, "Ana García", 22));
        ride.joinLine(new Visitor(702, "Ari, Junior", 14));
        ride.joinLine(new Visitor(703, "Kai Wu", 26, "Annual pass"));
        ride.runCycle();
        rideOperator.performInspection(ride, InspectionOutcome.PASSED);
        show.joinLine(new Visitor(701, "Ana García", 22));
        show.joinLine(new Visitor(704, "Harper Ray", 31));
        show.runCycle();
        show.joinLine(new Visitor(705, "Luca Reed", 17));

        try {
            Path root = Files.createDirectories(Path.of("park-data"));
            Path demoFiles = Files.createTempDirectory(root, "demo-");
            Path backup = demoFiles.resolve("park.tsv");
            if (!ParkBackup.save(park, backup)) {
                return;
            }
            ThemePark restored = ParkBackup.load(backup);
            compareRestoredPark(park, restored, "Clean restore");

            List<String> rows = Files.readAllLines(backup);
            rows.add(2, "WAITING\tR70\tbad-id\tDamaged row\t12\tDay pass");
            rows.add("VISIT\tUNKNOWN\t799\tOrphan record\t35\tDay pass");
            Path damaged = demoFiles.resolve("damaged.tsv");
            Files.write(damaged, rows);
            compareRestoredPark(park, ParkBackup.load(damaged), "Restore with damaged rows");

            ParkBackup.load(demoFiles.resolve("missing.tsv"));
            ParkBackup.load(demoFiles);
            Attraction restoredRide = restored.findAttraction("R70");
            if (restoredRide != null) {
                restoredRide.runCycle();
                reportCycleState(restoredRide, "after restart and one cycle");
            }
        } catch (IOException error) {
            System.out.println("Backup demonstration: " + error.getMessage());
        }
    }

    private static void compareRestoredPark(ThemePark original, ThemePark restored, String scenario) {
        boolean allMatch = original.getAttractions().size() == restored.getAttractions().size();
        for (Attraction expected : original.getAttractions()) {
            Attraction actual = restored.findAttraction(expected.getId());
            if (actual == null) {
                allMatch = false;
                continue;
            }
            boolean attractionMatches = expected.toString().equals(actual.toString());
            if (expected instanceof Ride && actual instanceof Ride) {
                Ride expectedRide = (Ride) expected;
                Ride actualRide = (Ride) actual;
                attractionMatches = attractionMatches && expectedRide.isOpen() == actualRide.isOpen()
                        && expectedRide.getLastInspection() == actualRide.getLastInspection();
            }
            boolean operatorMatches = String.valueOf(expected.getOperator())
                    .equals(String.valueOf(actual.getOperator()));
            // Visitor.equals checks ID only. Compare full descriptions for this demonstration.
            boolean lineMatches = expected.getWaitingVisitors().toString()
                    .equals(actual.getWaitingVisitors().toString());
            boolean historyMatches = expected.getVisitHistory().toString()
                    .equals(actual.getVisitHistory().toString());
            allMatch &= attractionMatches && operatorMatches && lineMatches && historyMatches;
            System.out.println(scenario + " " + actual.getId() + ": attraction=" + attractionMatches
                    + ", operator=" + operatorMatches + ", queue=" + lineMatches + ", history=" + historyMatches);
            System.out.println("  Restored operator: " + actual.getOperator());
            actual.displayWaitingLine();
            actual.displayHistory();
        }
        System.out.println(scenario + ": full state match = " + allMatch);
    }

    private static void demonstrateConcurrency() {
        ThemePark park = new ThemePark();
        Attraction ride = new Ride("R80", "Dune Runner", 2);
        Attraction show = new Show("S80", "Night Garden", 3);
        park.register(ride);
        park.register(show);
        ride.assignOperator(new Staff(80, "Priya Shah", 38, "Ride operator"));
        show.assignOperator(new Staff(81, "Maya Chen", 27, "Show operator"));

        ride.joinLine(new Visitor(801, "Ana García", 22));
        ride.joinLine(new Visitor(802, "Casey Lin", 25));
        ride.joinLine(new Visitor(803, "Kai Wu", 26));
        ride.joinLine(new Visitor(804, "Harper Ray", 31));
        ride.joinLine(new Visitor(805, "Ari Chen", 14));
        show.joinLine(new Visitor(801, "Ana García", 22));
        show.joinLine(new Visitor(806, "Luca Reed", 17));
        show.joinLine(new Visitor(807, "Mina Yang", 33));
        show.joinLine(new Visitor(808, "Noah Kim", 28));

        try {
            long sharedTotal = park.runConcurrently(3);
            long historyTotal = park.getTotalSeatCount();
            System.out.println("Concurrent tally: " + sharedTotal + " seats, expected 9, history sum "
                    + historyTotal + ", match = " + (sharedTotal == 9 && sharedTotal == historyTotal));
            park.reportAttendance();
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            System.out.println("Concurrent run interrupted.");
        } catch (ExecutionException error) {
            System.out.println("Concurrent run failed: " + error.getCause());
        }
    }

    private static void reportCycleState(Attraction attraction, String phase) {
        System.out.println(attraction.getName() + " " + phase + ": cycles=" + attraction.getCycleCount());
        attraction.displayWaitingLine();
        attraction.displayHistory();
    }

    private static void section(int number, String title) {
        System.out.printf("%n=== PART %d: %s ===%n", number, title);
    }
}
