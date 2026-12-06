package jo.examplanner.model;

/** An exam room. The capacity is the number of seats with one free seat between students. */
public class Room {

    private final String name;
    private final int capacity;

    public Room(String name, int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Room " + name + " must have at least 1 seat");
        }
        this.name = name;
        this.capacity = capacity;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public String toString() {
        return name + " (" + capacity + ")";
    }
}
