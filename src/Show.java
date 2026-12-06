/** A staffed show can run even if nobody is waiting. */
public final class Show extends Attraction {
    public Show(String id, String name, int capacity) {
        this(id, name, capacity, 0);
    }

    Show(String id, String name, int capacity, int cycleCount) {
        super(id, name, capacity, cycleCount);
    }

    @Override
    protected String cycleRefusalReason() {
        return null;
    }
}
