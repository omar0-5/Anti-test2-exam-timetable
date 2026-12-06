package jo.examplanner.schedule;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jo.examplanner.graph.ConflictGraph;
import jo.examplanner.graph.PrecedenceRules;

/**
 * Greedy graph colouring: a slot is a colour, and two connected courses must get
 * different slots. Each course, in the planning order, gets the first slot that
 * (1) is after the slots of all the courses that must come before it, and
 * (2) no conflicting course already has.
 *
 * To spread the exams over the days, it first looks for such a slot on a day
 * where no conflicting course has an exam at all. Only when there is none, it
 * takes the first slot that is free.
 */
public class SlotAssigner {

    /** slotOf: course -> slot (from 0), in the order of assignment. */
    public record Result(Map<String, Integer> slotOf, List<String> unscheduled) {
    }

    private final int slotCount;
    private final int slotsPerDay;

    public SlotAssigner(int slotCount, int slotsPerDay) {
        this.slotCount = slotCount;
        this.slotsPerDay = slotsPerDay;
    }

    public Result assign(List<String> order, ConflictGraph graph, PrecedenceRules rules) {
        Map<String, Integer> slotOf = new LinkedHashMap<>();
        List<String> unscheduled = new ArrayList<>();
        for (String course : order) {
            int earliest = earliestSlot(course, rules, slotOf);
            int slot = -1;
            if (earliest >= 0) {
                slot = firstFreeSlot(course, earliest, graph, slotOf, true);
                if (slot < 0) {
                    slot = firstFreeSlot(course, earliest, graph, slotOf, false);
                }
            }
            if (slot < 0) {
                unscheduled.add(course);
            } else {
                slotOf.put(course, slot);
            }
        }
        return new Result(slotOf, unscheduled);
    }

    /**
     * The slot after the latest course that must come before this one, or 0.
     * -1 when such a course has no slot, so this course cannot get one either.
     */
    int earliestSlot(String course, PrecedenceRules rules, Map<String, Integer> slotOf) {
        int earliest = 0;
        for (String first : rules.coursesBefore(course)) {
            Integer slot = slotOf.get(first);
            if (slot == null) {
                return -1;
            }
            earliest = Math.max(earliest, slot + 1);
        }
        return earliest;
    }

    /**
     * The first slot from "earliest" that no neighbour uses, or -1 when there is none.
     * With quietDay, a slot also counts as used when a neighbour has an exam on the same day.
     */
    int firstFreeSlot(String course, int earliest, ConflictGraph graph, Map<String, Integer> slotOf,
                      boolean quietDay) {
        for (int slot = earliest; slot < slotCount; slot++) {
            boolean free = true;
            for (String other : graph.neighbours(course)) {
                Integer otherSlot = slotOf.get(other);
                if (otherSlot == null) {
                    continue;
                }
                boolean sameSlot = otherSlot == slot;
                boolean sameDay = otherSlot / slotsPerDay == slot / slotsPerDay;
                if (sameSlot || (quietDay && sameDay)) {
                    free = false;
                    break;
                }
            }
            if (free) {
                return slot;
            }
        }
        return -1;
    }
}
