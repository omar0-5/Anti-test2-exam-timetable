package jo.examplanner.schedule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import jo.examplanner.model.RoomUse;

/** The result of the planner: slots, rooms, invigilators and warnings. */
public class Timetable {

    private final Map<String, Integer> slotOf;
    private final List<String> unscheduled;
    private final List<RoomUse> roomUses = new ArrayList<>();
    private final List<Shift> shifts = new ArrayList<>();
    private final Map<Integer, Integer> invigilatorsPerDay = new TreeMap<>();
    private final List<String> warnings = new ArrayList<>();

    public Timetable(Map<String, Integer> slotOf, List<String> unscheduled) {
        this.slotOf = slotOf;
        this.unscheduled = unscheduled;
    }

    public Map<String, Integer> getSlotOf() {
        return slotOf;
    }

    public List<String> getUnscheduled() {
        return unscheduled;
    }

    public List<RoomUse> getRoomUses() {
        return roomUses;
    }

    public List<Shift> getShifts() {
        return shifts;
    }

    public Map<Integer, Integer> getInvigilatorsPerDay() {
        return invigilatorsPerDay;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    /** The courses in one slot, in alphabetical order. */
    public List<String> coursesIn(int slot) {
        List<String> courses = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : new TreeMap<>(slotOf).entrySet()) {
            if (entry.getValue() == slot) {
                courses.add(entry.getKey());
            }
        }
        return courses;
    }
}
