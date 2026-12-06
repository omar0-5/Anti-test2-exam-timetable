package jo.examplanner.schedule;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import jo.examplanner.ds.MinHeap;

/**
 * Finds the smallest number of invigilators for one day (interval partitioning).
 * Shifts are handled by start time. The heap holds the busy invigilators,
 * ordered by the time they become free. When the invigilator who is free first
 * is already free at the start of a shift, that person takes the shift;
 * otherwise a new invigilator is needed.
 */
public class InvigilatorPlanner {

    /** Minutes after the exam to collect the papers. */
    public static final int COLLECTION_MINUTES = 15;

    private record Busy(LocalTime freeAt, int invigilator) {
    }

    /** Sets the invigilator of every shift and returns how many invigilators the day needs. */
    public int plan(List<Shift> shiftsOfOneDay) {
        List<Shift> shifts = new ArrayList<>(shiftsOfOneDay);
        shifts.sort(Comparator.comparing(Shift::getStart).thenComparing(Shift::getRoomName));

        MinHeap<Busy> busy = new MinHeap<>(
                Comparator.comparing(Busy::freeAt).thenComparingInt(Busy::invigilator));
        int needed = 0;
        for (Shift shift : shifts) {
            if (!busy.isEmpty() && !busy.peek().freeAt().isAfter(shift.getStart())) {
                shift.setInvigilator(busy.poll().invigilator());
            } else {
                needed++;
                shift.setInvigilator(needed);
            }
            busy.add(new Busy(shift.getEnd(), shift.getInvigilator()));
        }
        return needed;
    }

    /** The end of a shift: the exam time plus the time to collect the papers. */
    public static LocalTime endOf(LocalTime start, int examMinutes) {
        return start.plusMinutes(examMinutes + COLLECTION_MINUTES);
    }
}
