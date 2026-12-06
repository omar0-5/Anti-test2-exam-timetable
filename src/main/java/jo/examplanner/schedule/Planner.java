package jo.examplanner.schedule;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import jo.examplanner.PlannerConfig;
import jo.examplanner.graph.ConflictGraph;
import jo.examplanner.graph.PlanningOrder;
import jo.examplanner.io.PlannerData;
import jo.examplanner.model.Course;
import jo.examplanner.model.RoomUse;

/**
 * Runs all the steps in order:
 * conflict graph -> planning order -> slots -> rooms -> invigilators -> student load.
 */
public class Planner {

    private final PlannerConfig config;

    public Planner(PlannerConfig config) {
        this.config = config;
    }

    /** Throws CycleException when the precedence rules go in a circle. */
    public Timetable plan(PlannerData data) {
        ConflictGraph graph = ConflictGraph.build(data.courses().keySet(), data.students().values());
        List<String> order = PlanningOrder.of(data.courses().keySet(), data.rules(), graph);
        SlotAssigner.Result slots = new SlotAssigner(config.slotCount(), config.slotsPerDay()).assign(order, graph, data.rules());
        Timetable timetable = new Timetable(slots.slotOf(), slots.unscheduled());

        Map<String, Integer> sizes = data.courseSizes();
        RoomAssigner roomAssigner = new RoomAssigner();
        for (int slot = 0; slot < config.slotCount(); slot++) {
            List<String> courses = timetable.coursesIn(slot);
            if (!courses.isEmpty()) {
                timetable.getRoomUses().addAll(
                        roomAssigner.assign(courses, sizes, data.rooms(), timetable.getWarnings()));
            }
        }

        planInvigilators(timetable, data.courses());
        timetable.getWarnings().addAll(
                new LoadChecker().check(data.students().values(), timetable.getSlotOf(), config));
        return timetable;
    }

    private void planInvigilators(Timetable timetable, Map<String, Course> courses) {
        Map<Integer, List<Shift>> shiftsPerDay = new TreeMap<>();
        for (RoomUse use : timetable.getRoomUses()) {
            int slot = timetable.getSlotOf().get(use.courseCode());
            LocalTime start = config.startOf(slot);
            LocalTime end = InvigilatorPlanner.endOf(start, courses.get(use.courseCode()).getDurationMinutes());
            Shift shift = new Shift(use.courseCode(), use.room().getName(), start, end);
            shiftsPerDay.computeIfAbsent(config.dayOf(slot), day -> new ArrayList<>()).add(shift);
            timetable.getShifts().add(shift);
        }
        InvigilatorPlanner invigilators = new InvigilatorPlanner();
        for (Map.Entry<Integer, List<Shift>> day : shiftsPerDay.entrySet()) {
            timetable.getInvigilatorsPerDay().put(day.getKey(), invigilators.plan(day.getValue()));
        }
    }
}
