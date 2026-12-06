/** A facility that closes for inspection and can reopen afterwards. */
public final class Toilet implements Inspectable {
    private final String name;
    private final InspectionState inspection = new InspectionState(null);

    public Toilet(String name) {
        this.name = Person.requireText(name, "Facility name");
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public synchronized boolean beginInspection() {
        return inspection.begin(name);
    }

    @Override
    public synchronized void finishInspection(InspectionOutcome outcome) {
        inspection.finish(name, outcome);
    }

    @Override
    public synchronized boolean isOpen() {
        return inspection.isOpen();
    }

    @Override
    public synchronized InspectionOutcome getLastInspection() {
        return inspection.getLastOutcome();
    }

    /** Demonstrates how callers observe the facility being unavailable. */
    public synchronized boolean use() {
        boolean open = inspection.isOpen();
        System.out.println(name + (open ? ": facility in use." : ": unavailable during inspection."));
        return open;
    }
}
