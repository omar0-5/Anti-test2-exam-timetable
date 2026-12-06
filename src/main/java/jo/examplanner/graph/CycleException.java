package jo.examplanner.graph;

import java.util.List;

/** The precedence rules go in a circle, for example A before B, B before C, C before A. */
public class CycleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final List<String> courses;

    public CycleException(List<String> courses) {
        super("These courses have rules that go in a circle: " + String.join(", ", courses));
        this.courses = List.copyOf(courses);
    }

    /** The courses that could not be ordered, in alphabetical order. */
    public List<String> getCourses() {
        return courses;
    }
}
