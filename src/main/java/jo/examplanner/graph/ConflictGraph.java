package jo.examplanner.graph;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

import jo.examplanner.model.Student;

/**
 * An undirected graph with one node for each course. Two courses are connected
 * when at least one student takes both, so their exams cannot be at the same time.
 * The weight of an edge is the number of students that the two courses share.
 *
 * TreeMap everywhere, so neighbours are always visited in alphabetical order
 * and the timetable is the same every time.
 */
public class ConflictGraph {

    private final TreeMap<String, TreeMap<String, Integer>> edges = new TreeMap<>();

    public static ConflictGraph build(Collection<String> courseCodes, Collection<Student> students) {
        ConflictGraph graph = new ConflictGraph();
        for (String code : courseCodes) {
            graph.addCourse(code);
        }
        for (Student student : students) {
            List<String> courses = new ArrayList<>(student.getCourses());
            for (int i = 0; i < courses.size(); i++) {
                for (int j = i + 1; j < courses.size(); j++) {
                    graph.addSharedStudent(courses.get(i), courses.get(j));
                }
            }
        }
        return graph;
    }

    public void addCourse(String code) {
        edges.putIfAbsent(code, new TreeMap<>());
    }

    /** Adds 1 to the weight of the edge a-b (and b-a). Both courses must exist. */
    public void addSharedStudent(String a, String b) {
        if (a.equals(b)) {
            throw new IllegalArgumentException("A course cannot conflict with itself: " + a);
        }
        edges.get(a).merge(b, 1, Integer::sum);
        edges.get(b).merge(a, 1, Integer::sum);
    }

    /** The number of other courses that this course conflicts with. */
    public int degree(String code) {
        return edges.get(code).size();
    }

    public Set<String> neighbours(String code) {
        return edges.get(code).keySet();
    }

    public int sharedStudents(String a, String b) {
        return edges.get(a).getOrDefault(b, 0);
    }

    public Set<String> courses() {
        return edges.keySet();
    }
}
