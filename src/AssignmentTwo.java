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

    private static void section(int number, String title) {
        System.out.printf("%n=== PART %d: %s ===%n", number, title);
    }
}
