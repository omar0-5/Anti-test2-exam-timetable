# Exam Timetable Planner

Course project for Data Structures and Algorithms, fall 2026.
Written by Lina Haddad (solo project).

The program makes the final exam timetable of a department. It reads the
courses, the rooms, the students' registrations and the department's rules, and
it prints which exam is in which slot and room, and how many invigilators each
day needs.

## Rules of a good timetable

1. A student never has two exams at the same time.
2. Some exams must come after others (for example a lab exam after its theory
   exam). These rules are in `data/rules.csv`.
3. Exams are spread over the days when possible.
4. Every student has a seat. Big rooms are kept for big courses.
5. As few invigilators as possible. Each room needs one invigilator from the
   start of the exam until 15 minutes after the end.

## How it works (algorithms)

| Step | Class | Algorithm |
|------|-------|-----------|
| 1. Conflicts | `ConflictGraph` | Graph with one node per course; an edge when two courses share a student (weight = number of shared students) |
| 2. Order | `PlanningOrder` | Topological sort (Kahn's algorithm) over the rules. Among the ready courses, the one with the most conflicts goes first (Welsh-Powell idea). Finds rules that go in a circle. |
| 3. Slots | `SlotAssigner` | Greedy graph colouring: the first slot that no conflicting course has, first trying days where no conflicting course has an exam |
| 4. Rooms | `RoomAssigner` | Biggest course first, best-fit room; split over the biggest rooms when no room is big enough |
| 5. Invigilators | `InvigilatorPlanner` | Interval partitioning with a min-heap of the times when invigilators become free |
| 6. Check | `LoadChecker` | Warns about students with more than 2 exams on one day |

The ready list of step 2 and the busy list of step 5 use my own binary heap
(`ds/MinHeap`), not `java.util.PriorityQueue`.

All maps are `TreeMap`s, so the program visits courses in alphabetical order and
always makes the same timetable for the same data.

`util/EditDistance` (Levenshtein distance) is copied from a tutorial website.
`DataLoader` uses it to suggest a course code when a registration has a typo
("Did you mean CS103?").

## Data files

| File | Columns |
|------|---------|
| `data/courses.csv` | code, name, exam minutes (30 to 180) |
| `data/rooms.csv` | name, capacity |
| `data/registrations.csv` | student ID, course code (exported from the registration system) |
| `data/rules.csv` | before, after |

A wrong line is skipped with a message; the other lines are still used.

## Run

```
mvn package
java -cp target/classes jo.examplanner.Main data      # 5 days, Sunday to Thursday
java -cp target/classes jo.examplanner.Main data 4    # 4 days
```

Run the tests with `mvn test`.
