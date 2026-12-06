package jo.examplanner.model;

/** A course that needs one final exam. The code is unique, for example CS201. */
public class Course {

    public static final int MIN_DURATION = 30;
    public static final int MAX_DURATION = 180;

    private final String code;
    private final String name;
    private final int durationMinutes;

    public Course(String code, String name, int durationMinutes) {
        if (durationMinutes < MIN_DURATION || durationMinutes > MAX_DURATION) {
            throw new IllegalArgumentException("The exam of " + code + " must take " + MIN_DURATION
                    + " to " + MAX_DURATION + " minutes, not " + durationMinutes);
        }
        this.code = code;
        this.name = name;
        this.durationMinutes = durationMinutes;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }
}
