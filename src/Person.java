/** Shared validated details for the people taking part in the simulation. */
abstract class Person {
    private final int id;
    private final String name;
    private final int age;

    /** Creates a person with a positive numeric ID and a nonnegative age. */
    protected Person(int id, String name, int age) {
        if (id <= 0 || age < 0) {
            throw new IllegalArgumentException("ID must be positive and age nonnegative.");
        }
        this.id = id;
        this.name = requireText(name, "Name");
        this.age = age;
    }

    /** Validates single-line fields used by the text backup format. */
    static String requireText(String value, String field) {
        if (value == null || value.strip().isEmpty()
                || value.indexOf('\t') >= 0 || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0) {
            throw new IllegalArgumentException(field + " must be nonblank single-line text without tabs.");
        }
        return value.strip();
    }

    public final int getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final int getAge() {
        return age;
    }

    protected final String describePerson() {
        return "id=" + id + ", name=" + name + ", age=" + age;
    }
}
