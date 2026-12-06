package jo.examplanner;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import jo.examplanner.graph.CycleException;
import jo.examplanner.io.DataLoader;
import jo.examplanner.io.PlannerData;
import jo.examplanner.io.TimetablePrinter;
import jo.examplanner.schedule.Planner;
import jo.examplanner.schedule.Timetable;

/**
 * Makes the final exam timetable.
 * Usage: java jo.examplanner.Main [data folder] [number of days]
 */
public class Main {

    public static void main(String[] args) throws IOException {
        Path folder = Path.of(args.length > 0 ? args[0] : "data");
        if (!Files.isDirectory(folder)) {
            System.err.println("Folder not found: " + folder);
            System.exit(1);
        }
        PlannerConfig config = PlannerConfig.standard();
        if (args.length > 1) {
            config = new PlannerConfig(Integer.parseInt(args[1]), java.time.LocalTime.of(9, 0),
                    java.time.LocalTime.of(12, 0), java.time.LocalTime.of(15, 0));
        }

        PlannerData data = new DataLoader().load(folder);
        for (String problem : data.problems()) {
            System.out.println("Skipped: " + problem);
        }
        System.out.println(data.courses().size() + " courses, " + data.students().size() + " students, "
                + data.rooms().size() + " rooms, " + data.rules().size() + " rules\n");

        try {
            Timetable timetable = new Planner(config).plan(data);
            System.out.print(new TimetablePrinter().print(timetable, data.courses(), data.courseSizes(), config));
        } catch (CycleException e) {
            System.out.println("No timetable: " + e.getMessage());
            System.exit(2);
        }
    }
}
