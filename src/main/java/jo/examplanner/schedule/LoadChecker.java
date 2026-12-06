package jo.examplanner.schedule;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import jo.examplanner.PlannerConfig;
import jo.examplanner.model.Student;

/**
 * Finds students with too many exams on one day. The timetable is still valid
 * (no student has two exams at the same time), but the student office wants to know.
 */
public class LoadChecker {

    public static final int MAX_EXAMS_PER_DAY = 2;

    /** One warning for each student and day with more than MAX_EXAMS_PER_DAY exams. */
    public List<String> check(Collection<Student> students, Map<String, Integer> slotOf, PlannerConfig config) {
        List<String> warnings = new ArrayList<>();
        for (Student student : students) {
            Map<Integer, Integer> examsPerDay = new TreeMap<>();
            for (String course : student.getCourses()) {
                Integer slot = slotOf.get(course);
                if (slot != null) {
                    examsPerDay.merge(config.dayOf(slot), 1, Integer::sum);
                }
            }
            for (Map.Entry<Integer, Integer> day : examsPerDay.entrySet()) {
                if (day.getValue() > MAX_EXAMS_PER_DAY) {
                    warnings.add("Student " + student.getId() + " has " + day.getValue()
                            + " exams on day " + day.getKey());
                }
            }
        }
        return warnings;
    }
}
