package jo.examplanner.io;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import jo.examplanner.graph.PrecedenceRules;
import jo.examplanner.model.Course;
import jo.examplanner.model.Room;
import jo.examplanner.model.Student;

/** Everything that was read from the data folder. Maps are sorted by code or ID. */
public record PlannerData(Map<String, Course> courses, Map<String, Student> students, List<Room> rooms,
                          PrecedenceRules rules, List<String> problems) {

    /** Course code -> number of registered students. Courses without students have 0. */
    public Map<String, Integer> courseSizes() {
        Map<String, Integer> sizes = new TreeMap<>();
        for (String code : courses.keySet()) {
            sizes.put(code, 0);
        }
        for (Student student : students.values()) {
            for (String code : student.getCourses()) {
                sizes.merge(code, 1, Integer::sum);
            }
        }
        return sizes;
    }
}
