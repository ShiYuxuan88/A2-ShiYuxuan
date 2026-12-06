/** A ride can dispatch only when open, staffed, and its line has a visitor. */
public final class Ride extends Attraction implements Inspectable {
    private final InspectionState inspection;

    public Ride(String id, String name, int capacity) {
        this(id, name, capacity, 0, null);
    }

    Ride(String id, String name, int capacity, int cycleCount, InspectionOutcome lastInspection) {
        super(id, name, capacity, cycleCount);
        inspection = new InspectionState(lastInspection);
    }

    @Override
    protected synchronized String cycleRefusalReason() {
        if (!inspection.isOpen()) {
            return "closed for inspection";
        }
        return hasWaitingVisitors() ? null : "line is empty";
    }

    @Override
    public synchronized boolean beginInspection() {
        return inspection.begin(getName());
    }

    @Override
    public synchronized void finishInspection(InspectionOutcome outcome) {
        inspection.finish(getName(), outcome);
    }

    @Override
    public synchronized boolean isOpen() {
        return inspection.isOpen();
    }

    @Override
    public synchronized InspectionOutcome getLastInspection() {
        return inspection.getLastOutcome();
    }
}
