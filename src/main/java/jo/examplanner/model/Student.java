package jo.examplanner.model;

import java.util.Collections;
import java.util.SortedSet;
import java.util.TreeSet;

/** A student and the course codes that the student is registered in (sorted, no duplicates). */
public class Student {

    private final String id;
    private final SortedSet<String> courses = new TreeSet<>();

    public Student(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    /** Returns false when the student was already registered in this course. */
    public boolean register(String courseCode) {
        return courses.add(courseCode);
    }

    public SortedSet<String> getCourses() {
        return Collections.unmodifiableSortedSet(courses);
    }
}
