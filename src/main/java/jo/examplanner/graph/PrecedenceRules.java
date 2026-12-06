package jo.examplanner.graph;

import java.util.Collections;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Department rules of the form "the exam of A must be before the exam of B",
 * for example a lab exam after the theory exam. This is a directed graph A -> B.
 */
public class PrecedenceRules {

    private final TreeMap<String, TreeSet<String>> after = new TreeMap<>();
    private final TreeMap<String, TreeSet<String>> before = new TreeMap<>();

    public void add(String first, String second) {
        if (first.equals(second)) {
            throw new IllegalArgumentException("A course cannot come after itself: " + first);
        }
        after.computeIfAbsent(first, key -> new TreeSet<>()).add(second);
        before.computeIfAbsent(second, key -> new TreeSet<>()).add(first);
    }

    /** The courses whose exams must come after the exam of this course. */
    public Set<String> coursesAfter(String code) {
        return after.containsKey(code) ? Collections.unmodifiableSet(after.get(code)) : Set.of();
    }

    /** The courses whose exams must come before the exam of this course. */
    public Set<String> coursesBefore(String code) {
        return before.containsKey(code) ? Collections.unmodifiableSet(before.get(code)) : Set.of();
    }

    public int size() {
        int count = 0;
        for (TreeSet<String> targets : after.values()) {
            count += targets.size();
        }
        return count;
    }
}
