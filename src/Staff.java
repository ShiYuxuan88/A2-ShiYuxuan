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

    @Override
    public String toString() {
        return "Staff[" + describePerson() + ", role=" + role + "]";
    }
}
