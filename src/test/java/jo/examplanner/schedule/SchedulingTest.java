package jo.examplanner.schedule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import jo.examplanner.graph.ConflictGraph;
import jo.examplanner.graph.PrecedenceRules;
import jo.examplanner.model.Room;
import jo.examplanner.model.RoomUse;

class SchedulingTest {

    @Test
    void triangleNeedsThreeSlots() {
        ConflictGraph graph = new ConflictGraph();
        for (String course : List.of("A", "B", "C")) {
            graph.addCourse(course);
        }
        graph.addSharedStudent("A", "B");
        graph.addSharedStudent("B", "C");
        graph.addSharedStudent("A", "C");
        SlotAssigner.Result result = new SlotAssigner(2, 1).assign(List.of("A", "B", "C"), graph, new PrecedenceRules());
        assertEquals(Map.of("A", 0, "B", 1), result.slotOf());
        assertEquals(List.of("C"), result.unscheduled());
    }

    @Test
    void conflictingExamGoesToAnotherDayWhenPossible() {
        ConflictGraph graph = new ConflictGraph();
        graph.addCourse("A");
        graph.addCourse("B");
        graph.addSharedStudent("A", "B");
        // 2 days with 2 slots: B skips slot 1 (same day as A) and takes slot 2 (day 2).
        assertEquals(Map.of("A", 0, "B", 2),
                new SlotAssigner(4, 2).assign(List.of("A", "B"), graph, new PrecedenceRules()).slotOf());
        // Only 1 day: B must share the day with A.
        assertEquals(Map.of("A", 0, "B", 1),
                new SlotAssigner(2, 2).assign(List.of("A", "B"), graph, new PrecedenceRules()).slotOf());
    }

    @Test
    void bestFitThenSplit() {
        List<Room> rooms = List.of(new Room("Big", 50), new Room("Mid", 30), new Room("Small", 20));
        List<String> warnings = new ArrayList<>();
        List<RoomUse> uses = new RoomAssigner().assign(List.of("X", "Y"), Map.of("X", 25, "Y", 60), rooms, warnings);
        // Y (60) goes first. No room fits it, so it is split: Big (50 students), then Mid (10).
        // X (25) then has only Small (20) left, so 5 students have no seat.
        assertEquals("Big", uses.get(0).room().getName());
        assertEquals(10, uses.get(1).students());
        assertEquals(List.of("X: no room for 5 students"), warnings);
    }

    @Test
    void invigilatorIsReusedWhenFree() {
        List<Shift> shifts = List.of(
                new Shift("A", "R1", LocalTime.of(9, 0), LocalTime.of(11, 15)),
                new Shift("B", "R2", LocalTime.of(9, 0), LocalTime.of(12, 15)),
                new Shift("C", "R1", LocalTime.of(12, 0), LocalTime.of(13, 15)));
        assertEquals(2, new InvigilatorPlanner().plan(shifts));
        assertEquals(1, shifts.get(2).getInvigilator());
    }
}
