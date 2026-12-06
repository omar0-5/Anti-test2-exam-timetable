package jo.examplanner.io;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jo.examplanner.PlannerConfig;
import jo.examplanner.model.Course;
import jo.examplanner.model.RoomUse;
import jo.examplanner.schedule.Timetable;

/** Writes the timetable as plain text, one block for each slot. */
public class TimetablePrinter {

    public String print(Timetable timetable, Map<String, Course> courses, Map<String, Integer> sizes,
                        PlannerConfig config) {
        StringBuilder text = new StringBuilder();
        for (int slot = 0; slot < config.slotCount(); slot++) {
            List<String> inSlot = timetable.coursesIn(slot);
            if (inSlot.isEmpty()) {
                continue;
            }
            text.append(config.label(slot)).append('\n');
            for (String code : inSlot) {
                text.append(String.format("  %-8s %-28s %3d students  %s%n", code, courses.get(code).getName(),
                        sizes.get(code), roomsOf(code, timetable)));
            }
        }
        if (!timetable.getUnscheduled().isEmpty()) {
            text.append("No slot: ").append(String.join(", ", timetable.getUnscheduled())).append('\n');
        }
        for (Map.Entry<Integer, Integer> day : timetable.getInvigilatorsPerDay().entrySet()) {
            text.append("Day ").append(day.getKey()).append(": ").append(day.getValue())
                    .append(" invigilators\n");
        }
        for (String warning : timetable.getWarnings()) {
            text.append("Warning: ").append(warning).append('\n');
        }
        return text.toString();
    }

    private String roomsOf(String code, Timetable timetable) {
        List<String> rooms = new ArrayList<>();
        for (RoomUse use : timetable.getRoomUses()) {
            if (use.courseCode().equals(code)) {
                rooms.add(use.room().getName() + " (" + use.students() + ")");
            }
        }
        return String.join(", ", rooms);
    }
}
