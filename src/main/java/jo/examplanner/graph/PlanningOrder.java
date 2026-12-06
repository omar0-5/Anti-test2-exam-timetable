package jo.examplanner.graph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import jo.examplanner.ds.MinHeap;

/**
 * Decides the order in which courses get a slot. It is a topological sort
 * (Kahn's algorithm): a course is "ready" when all the courses that must come
 * before it are already in the order.
 *
 * Among the ready courses, the course with the most conflicts goes first (the
 * Welsh-Powell idea: hard courses first, while many slots are still free).
 * Ties are broken by the course code, A before Z.
 */
public final class PlanningOrder {

    private PlanningOrder() {
    }

    public static List<String> of(Set<String> courses, PrecedenceRules rules, ConflictGraph graph) {
        Map<String, Integer> waitingFor = new TreeMap<>();
        for (String course : courses) {
            waitingFor.put(course, rules.coursesBefore(course).size());
        }

        Comparator<String> mostConflictsFirst = Comparator
                .comparingInt((String course) -> -graph.degree(course))
                .thenComparing(Comparator.naturalOrder());
        MinHeap<String> ready = new MinHeap<>(mostConflictsFirst);
        for (Map.Entry<String, Integer> entry : waitingFor.entrySet()) {
            if (entry.getValue() == 0) {
                ready.add(entry.getKey());
            }
        }

        List<String> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            String course = ready.poll();
            order.add(course);
            for (String next : rules.coursesAfter(course)) {
                int left = waitingFor.get(next) - 1;
                waitingFor.put(next, left);
                if (left == 0) {
                    ready.add(next);
                }
            }
        }

        if (order.size() < courses.size()) {
            List<String> stuck = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : waitingFor.entrySet()) {
                if (entry.getValue() > 0) {
                    stuck.add(entry.getKey());
                }
            }
            throw new CycleException(stuck);
        }
        return order;
    }
}
