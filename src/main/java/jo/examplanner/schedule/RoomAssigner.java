package jo.examplanner.schedule;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import jo.examplanner.model.Room;
import jo.examplanner.model.RoomUse;

/**
 * Puts the exams of one slot into rooms.
 * Big courses choose first. A course gets the smallest free room that is big
 * enough (best fit), so big rooms stay free for big courses. When no free room
 * is big enough, the course is split over the biggest free rooms.
 */
public class RoomAssigner {

    public List<RoomUse> assign(List<String> coursesInSlot, Map<String, Integer> sizes, List<Room> rooms,
                                List<String> warnings) {
        List<Room> free = new ArrayList<>(rooms);
        free.sort(Comparator.comparingInt(Room::getCapacity).thenComparing(Room::getName));

        List<String> biggestFirst = new ArrayList<>(coursesInSlot);
        biggestFirst.sort(Comparator.comparingInt((String code) -> -sizes.get(code))
                .thenComparing(Comparator.naturalOrder()));

        List<RoomUse> uses = new ArrayList<>();
        for (String course : biggestFirst) {
            int size = sizes.get(course);
            Room best = smallestThatFits(free, size);
            if (best != null) {
                free.remove(best);
                uses.add(new RoomUse(course, best, size));
                continue;
            }
            int left = size;
            while (left > 0 && !free.isEmpty()) {
                Room biggest = free.remove(free.size() - 1);
                int seated = Math.min(left, biggest.getCapacity());
                uses.add(new RoomUse(course, biggest, seated));
                left -= seated;
            }
            if (left > 0) {
                warnings.add(course + ": no room for " + left + " students");
            }
        }
        return uses;
    }

    /** "free" is sorted from small to big, so the first room that fits is the smallest. */
    private Room smallestThatFits(List<Room> free, int size) {
        for (Room room : free) {
            if (room.getCapacity() >= size) {
                return room;
            }
        }
        return null;
    }
}
