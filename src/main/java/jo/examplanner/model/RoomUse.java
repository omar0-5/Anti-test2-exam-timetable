package jo.examplanner.model;

/** Part of an exam in one room: "students" students of the course sit in this room. */
public record RoomUse(String courseCode, Room room, int students) {
}
