package jo.examplanner.schedule;

import java.time.LocalTime;

/** One room during one exam. It needs one invigilator from start to end. */
public class Shift {

    private final String courseCode;
    private final String roomName;
    private final LocalTime start;
    private final LocalTime end;
    private int invigilator;

    public Shift(String courseCode, String roomName, LocalTime start, LocalTime end) {
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("A shift must end after it starts");
        }
        this.courseCode = courseCode;
        this.roomName = roomName;
        this.start = start;
        this.end = end;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getRoomName() {
        return roomName;
    }

    public LocalTime getStart() {
        return start;
    }

    public LocalTime getEnd() {
        return end;
    }

    /** The invigilator number, from 1. 0 before the planner has run. */
    public int getInvigilator() {
        return invigilator;
    }

    void setInvigilator(int invigilator) {
        this.invigilator = invigilator;
    }
}
