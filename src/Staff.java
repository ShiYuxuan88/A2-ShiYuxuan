import java.util.Objects;

/** A park employee who can operate attractions. */
public final class Staff extends Person {
    private final String role;

    /** Creates a staff member with their job role. */
    public Staff(int id, String name, int age, String role) {
        super(id, name, age);
        this.role = requireText(role, "Role");
    }

    public String getRole() {
        return role;
    }

    /** Closes an inspectable item, records the planned result and reopens it. */
    public boolean performInspection(Inspectable item, InspectionOutcome outcome) {
        Objects.requireNonNull(item, "Inspectable item");
        Objects.requireNonNull(outcome, "Inspection outcome");
        if (!item.beginInspection()) {
            return false;
        }
        try {
            System.out.println(getName() + " inspecting " + item.getName()
                    + " (open during inspection = " + item.isOpen() + ")");
        } finally {
            item.finishInspection(outcome);
        }
        return true;
    }

    @Override
    public String toString() {
        return "Staff[" + describePerson() + ", role=" + role + "]";
    }
}
