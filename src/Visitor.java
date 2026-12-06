/** A park guest whose numeric ID identifies them across attractions. */
public final class Visitor extends Person implements Comparable<Visitor> {
    private final String passType;

    /** Creates a visitor with a day pass. */
    public Visitor(int id, String name, int age) {
        this(id, name, age, "Day pass");
    }

    /** Creates a visitor with the specified admission pass. */
    public Visitor(int id, String name, int age, String passType) {
        super(id, name, age);
        this.passType = requireText(passType, "Pass type");
    }

    public String getPassType() {
        return passType;
    }

    /**
     * Sorts by age and breaks ties by ID. This is for display; identity uses ID
     * alone, so two representations of one ID with conflicting ages compare differently.
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(getAge(), other.getAge());
        return byAge != 0 ? byAge : Integer.compare(getId(), other.getId());
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Visitor)) {
            return false;
        }
        Visitor visitor = (Visitor) other;
        return getId() == visitor.getId();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(getId());
    }

    @Override
    public String toString() {
        return "Visitor[" + describePerson() + ", pass=" + passType + "]";
    }
}
