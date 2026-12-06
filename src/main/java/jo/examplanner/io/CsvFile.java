package jo.examplanner.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads a simple CSV file: the first line is a header, values are separated by
 * commas and have no quotation marks. Empty lines and lines that start with #
 * are skipped. Every value is trimmed.
 */
public final class CsvFile {

    /** One data line. lineNumber counts from 1, like a text editor. */
    public record Line(int lineNumber, List<String> values) {
    }

    private CsvFile() {
    }

    public static List<Line> read(Path file, int expectedColumns, List<String> problems) throws IOException {
        List<Line> lines = new ArrayList<>();
        List<String> text = Files.readAllLines(file);
        for (int i = 1; i < text.size(); i++) {
            String line = text.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            List<String> values = new ArrayList<>();
            for (String value : line.split(",", -1)) {
                values.add(value.trim());
            }
            if (values.size() != expectedColumns) {
                problems.add(file.getFileName() + " line " + (i + 1) + ": expected " + expectedColumns
                        + " values, found " + values.size());
                continue;
            }
            lines.add(new Line(i + 1, values));
        }
        return lines;
    }
}
