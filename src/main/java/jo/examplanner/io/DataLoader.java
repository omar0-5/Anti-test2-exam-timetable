package jo.examplanner.io;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import jo.examplanner.graph.PrecedenceRules;
import jo.examplanner.model.Course;
import jo.examplanner.model.Room;
import jo.examplanner.model.Student;
import jo.examplanner.util.EditDistance;

/**
 * Reads the four files of the data folder:
 * courses.csv (code,name,minutes), rooms.csv (name,capacity),
 * registrations.csv (studentId,courseCode) and rules.csv (before,after).
 * A wrong line is skipped and described in "problems"; the other lines are still used.
 */
public class DataLoader {

    /** A course code with at most this many wrong letters gets a "did you mean" hint. */
    static final int HINT_DISTANCE = 2;

    public PlannerData load(Path folder) throws IOException {
        List<String> problems = new ArrayList<>();
        Map<String, Course> courses = loadCourses(folder.resolve("courses.csv"), problems);
        List<Room> rooms = loadRooms(folder.resolve("rooms.csv"), problems);
        Map<String, Student> students = loadRegistrations(folder.resolve("registrations.csv"), courses, problems);
        PrecedenceRules rules = loadRules(folder.resolve("rules.csv"), courses, problems);
        return new PlannerData(courses, students, rooms, rules, problems);
    }

    private Map<String, Course> loadCourses(Path file, List<String> problems) throws IOException {
        Map<String, Course> courses = new TreeMap<>();
        for (CsvFile.Line line : CsvFile.read(file, 3, problems)) {
            String code = line.values().get(0).toUpperCase();
            try {
                if (courses.containsKey(code)) {
                    throw new IllegalArgumentException("course " + code + " is listed twice");
                }
                int minutes = Integer.parseInt(line.values().get(2));
                courses.put(code, new Course(code, line.values().get(1), minutes));
            } catch (IllegalArgumentException e) {
                problems.add(where(file, line) + e.getMessage());
            }
        }
        return courses;
    }

    private List<Room> loadRooms(Path file, List<String> problems) throws IOException {
        List<Room> rooms = new ArrayList<>();
        for (CsvFile.Line line : CsvFile.read(file, 2, problems)) {
            try {
                rooms.add(new Room(line.values().get(0), Integer.parseInt(line.values().get(1))));
            } catch (IllegalArgumentException e) {
                problems.add(where(file, line) + e.getMessage());
            }
        }
        return rooms;
    }

    private Map<String, Student> loadRegistrations(Path file, Map<String, Course> courses, List<String> problems)
            throws IOException {
        Map<String, Student> students = new TreeMap<>();
        for (CsvFile.Line line : CsvFile.read(file, 2, problems)) {
            String studentId = line.values().get(0);
            String code = line.values().get(1).toUpperCase();
            if (!courses.containsKey(code)) {
                problems.add(where(file, line) + unknownCourse(code, courses));
                continue;
            }
            Student student = students.computeIfAbsent(studentId, Student::new);
            if (!student.register(code)) {
                problems.add(where(file, line) + "student " + studentId + " is already in " + code);
            }
        }
        return students;
    }

    private PrecedenceRules loadRules(Path file, Map<String, Course> courses, List<String> problems)
            throws IOException {
        PrecedenceRules rules = new PrecedenceRules();
        for (CsvFile.Line line : CsvFile.read(file, 2, problems)) {
            String first = line.values().get(0).toUpperCase();
            String second = line.values().get(1).toUpperCase();
            if (!courses.containsKey(first)) {
                problems.add(where(file, line) + unknownCourse(first, courses));
            } else if (!courses.containsKey(second)) {
                problems.add(where(file, line) + unknownCourse(second, courses));
            } else {
                try {
                    rules.add(first, second);
                } catch (IllegalArgumentException e) {
                    problems.add(where(file, line) + e.getMessage());
                }
            }
        }
        return rules;
    }

    private String unknownCourse(String code, Map<String, Course> courses) {
        String hint = EditDistance.closest(code, courses.keySet(), HINT_DISTANCE);
        return "unknown course " + code + (hint == null ? "" : ". Did you mean " + hint + "?");
    }

    private static String where(Path file, CsvFile.Line line) {
        return file.getFileName() + " line " + line.lineNumber() + ": ";
    }
}
