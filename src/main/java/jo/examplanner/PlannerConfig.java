package jo.examplanner;

import java.time.LocalTime;

/**
 * The exam period: a number of days with the same slots on each day.
 * Slots are numbered from 0. With 3 slots a day, slot 4 is day 2 at the second start time.
 */
public class PlannerConfig {

    private final int days;
    private final LocalTime[] startTimes;

    public PlannerConfig(int days, LocalTime... startTimes) {
        if (days < 1 || startTimes.length == 0) {
            throw new IllegalArgumentException("The exam period needs at least 1 day and 1 slot");
        }
        this.days = days;
        this.startTimes = startTimes.clone();
    }

    /** The default exam period: 5 days (Sunday to Thursday), exams at 09:00, 12:00 and 15:00. */
    public static PlannerConfig standard() {
        return new PlannerConfig(5, LocalTime.of(9, 0), LocalTime.of(12, 0), LocalTime.of(15, 0));
    }

    public int slotCount() {
        return days * startTimes.length;
    }

    public int slotsPerDay() {
        return startTimes.length;
    }

    /** Day of a slot, from 1. */
    public int dayOf(int slot) {
        return slot / startTimes.length + 1;
    }

    public LocalTime startOf(int slot) {
        return startTimes[slot % startTimes.length];
    }

    public String label(int slot) {
        return "Day " + dayOf(slot) + " " + startOf(slot);
    }
}
