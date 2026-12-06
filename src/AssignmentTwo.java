import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

    private static void reportCycleState(Attraction attraction, String phase) {
        System.out.println(attraction.getName() + " " + phase + ": cycles=" + attraction.getCycleCount());
        attraction.displayWaitingLine();
        attraction.displayHistory();
    }

    private static void section(int number, String title) {
        System.out.printf("%n=== PART %d: %s ===%n", number, title);
    }
}
