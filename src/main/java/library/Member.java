package library;

/** A person who can borrow books. */
public class Member {
    private final String id;
    private final String name;

    public Member(String id, String name) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Member id is required");
        this.id = id.trim();
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
}
