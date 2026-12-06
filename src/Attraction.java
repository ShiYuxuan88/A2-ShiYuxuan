import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

/** Owns an attraction's operator, waiting line, history and cycle count. */
public abstract class Attraction {
    private final String id;
    private final String name;
    private final int capacity;
    private final Queue<Visitor> waitingLine = new ArrayDeque<>();
    private final List<Visitor> visitHistory = new ArrayList<>();
    private Staff operator;
    private int cycleCount;

    protected Attraction(String id, String name, int capacity, int cycleCount) {
        this.id = Person.requireText(id, "Attraction ID");
        this.name = Person.requireText(name, "Attraction name");
        if (capacity <= 0 || cycleCount < 0) {
            throw new IllegalArgumentException("Capacity must be positive and cycle count nonnegative.");
        }
        this.capacity = capacity;
        this.cycleCount = cycleCount;
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final int getCapacity() {
        return capacity;
    }

    public final synchronized Staff getOperator() {
        return operator;
    }

    /** Assigns or replaces the operator who can run this attraction. */
    public final synchronized void assignOperator(Staff staff) {
        Objects.requireNonNull(staff, "Operator");
        String previous = operator == null ? "" : " (replaces " + operator.getName() + ")";
        operator = staff;
        System.out.println(label() + ": assigned " + staff.getName() + previous);
    }

    /** Removes the assigned operator if there is one. */
    public final synchronized void removeOperator() {
        if (operator == null) {
            System.out.println(label() + ": no operator to remove.");
            return;
        }
        System.out.println(label() + ": removed operator " + operator.getName());
        operator = null;
    }

    /** Adds a visitor to the back of the line unless the ID is already waiting. */
    public final synchronized boolean joinLine(Visitor visitor) {
        Objects.requireNonNull(visitor, "Waiting visitor");
        if (waitingLine.contains(visitor)) {
            System.out.println(label() + ": visitor " + visitor.getId() + " is already waiting.");
            return false;
        }
        waitingLine.offer(visitor);
        System.out.println(label() + ": joined line " + visitor);
        return true;
    }

    /** Removes the first waiting visitor, or returns null for an empty line. */
    public final synchronized Visitor takeNextVisitor() {
        Visitor visitor = waitingLine.poll();
        if (visitor == null) {
            System.out.println(label() + ": no next visitor, line is empty.");
        } else {
            System.out.println(label() + ": next from line " + visitor);
        }
        return visitor;
    }

    public final synchronized List<Visitor> getWaitingVisitors() {
        return new ArrayList<>(waitingLine);
    }

    public final synchronized void displayWaitingLine() {
        display("Waiting line (front first)", waitingLine.iterator(), waitingLine.size());
    }

    /** Records a seat used. Repeat visits by the same ID occupy separate seats. */
    public final synchronized void recordVisit(Visitor visitor) {
        Objects.requireNonNull(visitor, "Served visitor");
        visitHistory.add(visitor);
        System.out.println(label() + ": recorded visit " + visitor);
    }

    public final synchronized boolean hasServed(Visitor visitor) {
        Objects.requireNonNull(visitor, "Visitor to look up");
        boolean found = visitHistory.contains(visitor);
        System.out.println(label() + ": history contains ID " + visitor.getId() + " = " + found);
        return found;
    }

    /** Returns the count without printing, so park reports can format their own output. */
    public final synchronized int getSeatCount() {
        return visitHistory.size();
    }

    public final synchronized void reportVisitCount() {
        System.out.println(label() + ": recorded seats = " + getSeatCount());
    }

    public final synchronized List<Visitor> getVisitHistory() {
        return new ArrayList<>(visitHistory);
    }

    public final synchronized void displayHistory() {
        display("History (service order)", visitHistory.iterator(), visitHistory.size());
    }

    public final synchronized void displayHistoryByAge() {
        List<Visitor> sorted = getVisitHistory();
        Collections.sort(sorted);
        display("History by age, then ID", sorted.iterator(), sorted.size());
    }

    public final synchronized void displayHistoryByNameThenPass() {
        List<Visitor> sorted = getVisitHistory();
        sorted.sort(Comparator.comparing(Visitor::getName).thenComparing(Visitor::getPassType));
        display("History by name, then pass", sorted.iterator(), sorted.size());
    }

    public final synchronized int getCycleCount() {
        return cycleCount;
    }

    protected final synchronized boolean hasWaitingVisitors() {
        return !waitingLine.isEmpty();
    }

    /** Supplies the type-specific reason a staffed cycle is blocked, or null. */
    protected abstract String cycleRefusalReason();

    /** Runs a cycle when allowed and returns the number of seats used. */
    public final synchronized int runCycle() {
        String reason = operator == null ? "no operator" : cycleRefusalReason();
        if (reason != null) {
            System.out.println(label() + ": cycle refused (" + reason + ").");
            return 0;
        }

        int batchSize = Math.min(capacity, waitingLine.size());
        for (int index = 0; index < batchSize; index++) {
            recordVisit(takeNextVisitor());
        }
        cycleCount++;
        String attendance = batchSize == 0 ? "empty house" : batchSize + " seat(s)";
        System.out.println(label() + ": completed cycle " + cycleCount + " (" + attendance + ").");
        return batchSize;
    }

    private void display(String heading, Iterator<Visitor> visitors, int count) {
        System.out.println(label() + ": " + heading + " (" + count + ")");
        while (visitors.hasNext()) {
            System.out.println("  " + visitors.next());
        }
    }

    private String label() {
        return name + " [" + id + "]";
    }

    @Override
    public final synchronized String toString() {
        return getClass().getSimpleName() + "[" + label() + ", capacity=" + capacity
                + ", operator=" + (operator == null ? "unassigned" : operator.getName())
                + ", cycles=" + cycleCount + "]";
    }
}
