package jo.examplanner.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class PlanningOrderTest {

    private ConflictGraph graph(String... edges) {
        ConflictGraph graph = new ConflictGraph();
        for (String course : List.of("A", "B", "C", "D")) {
            graph.addCourse(course);
        }
        for (String edge : edges) {
            graph.addSharedStudent(edge.substring(0, 1), edge.substring(1));
        }
        return graph;
    }

    @Test
    void mostConflictsFirstThenAlphabetical() {
        ConflictGraph graph = graph("AB", "AC", "CD", "BD", "CB");
        // degrees: A=2, B=3, C=3, D=2
        assertEquals(List.of("B", "C", "A", "D"),
                PlanningOrder.of(Set.of("A", "B", "C", "D"), new PrecedenceRules(), graph));
    }

    @Test
    void rulesComeFirst() {
        ConflictGraph graph = graph("AB", "AC", "CD", "BD", "CB");
        PrecedenceRules rules = new PrecedenceRules();
        rules.add("D", "B");
        assertEquals(List.of("C", "A", "D", "B"), PlanningOrder.of(Set.of("A", "B", "C", "D"), rules, graph));
    }

    @Test
    void circleIsFound() {
        PrecedenceRules rules = new PrecedenceRules();
        rules.add("A", "B");
        rules.add("B", "C");
        rules.add("C", "A");
        CycleException error = assertThrows(CycleException.class,
                () -> PlanningOrder.of(Set.of("A", "B", "C", "D"), rules, graph()));
        assertEquals(List.of("A", "B", "C"), error.getCourses());
    }
}
