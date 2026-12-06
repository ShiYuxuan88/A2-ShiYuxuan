import java.util.Objects;

/** Shared state transitions for inspectable items, guarded by each owner's lock. */
final class InspectionState {
    private boolean open = true;
    private InspectionOutcome lastOutcome;

    InspectionState(InspectionOutcome lastOutcome) {
        this.lastOutcome = lastOutcome;
    }

    boolean begin(String name) {
        if (!open) {
            System.out.println(name + ": inspection already underway.");
            return false;
        }
        open = false;
        System.out.println(name + ": closed for inspection.");
        return true;
    }

    void finish(String name, InspectionOutcome outcome) {
        Objects.requireNonNull(outcome, "Inspection outcome");
        if (open) {
            throw new IllegalStateException("No inspection underway for " + name);
        }
        lastOutcome = outcome;
        open = true;
        System.out.println(name + ": inspection " + outcome + ", reopened.");
    }

    boolean isOpen() {
        return open;
    }

    InspectionOutcome getLastOutcome() {
        return lastOutcome;
    }
}
