package library.model;

public class Member {

    public static final int MAX_ITEMS = 2;    // static final: a constant rule of the library

    private static int nextId = 1000;

    private final int id;
    private final String name;

    public Member(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.id = nextId++;
        this.name = name;
    }

    public int getId() { return id; }

    public String getName() { return name; }

    @Override
    public String toString() {
        return "Member{id=" + id + ", name='" + name + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((Member) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
