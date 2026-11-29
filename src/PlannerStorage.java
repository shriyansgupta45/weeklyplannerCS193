import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Properties;

public class PlannerStorage {
    private static final Path DATA_DIRECTORY = Path.of("data");

    private static final Path DATA_FILE =
        DATA_DIRECTORY.resolve("planner.properties");

    public static void save(
        ArrayList<StudyTask> tasks,
        double[] dailyHours,
        LocalDate weekStart,
        boolean availabilityEntered
    ) throws IOException {
        Properties data = new Properties();

        data.setProperty(
            "task.count",
            Integer.toString(tasks.size())
        );

        for (int i = 0; i < tasks.size(); i++) {
            StudyTask task = tasks.get(i);
            String prefix = "task." + i + ".";

            data.setProperty(prefix + "name", task.getName());
            data.setProperty(prefix + "type", task.getType().name());

            data.setProperty(
                prefix + "deadline",
                task.getDeadline().toString()
            );

            data.setProperty(
                prefix + "hours",
                Double.toString(task.getEstimatedHours())
            );
        }

        if (availabilityEntered) {
            for (int day = 0; day < dailyHours.length; day++) {
                LocalDate date = weekStart.plusDays(day);

                data.setProperty(
                    "availability." + date,
                    Double.toString(dailyHours[day])
                );
            }
        }

        Files.createDirectories(DATA_DIRECTORY);

        try (Writer writer = Files.newBufferedWriter(DATA_FILE)) {
            data.store(writer, "Weekly Study Planner");
        }
    }

    public static boolean load(
        ArrayList<StudyTask> tasks,
        double[] dailyHours,
        LocalDate weekStart
    ) throws IOException {
        if (!Files.exists(DATA_FILE)) {
            return false;
        }

        try {
            Properties data = new Properties();

            try (Reader reader = Files.newBufferedReader(DATA_FILE)) {
                data.load(reader);
            }

            ArrayList<StudyTask> loadedTasks = new ArrayList<>();
            double[] loadedHours = new double[dailyHours.length];

            int taskCount = Integer.parseInt(
                data.getProperty("task.count", "0")
            );

            if (taskCount < 0) {
                throw new IllegalArgumentException(
                    "Task count cannot be negative."
                );
            }

            for (int i = 0; i < taskCount; i++) {
                String prefix = "task." + i + ".";

                String name = data.getProperty(
                    prefix + "name", ""
                );

                StudyTask.Type type = StudyTask.Type.valueOf(
                    data.getProperty(prefix + "type", "")
                );

                LocalDate deadline = LocalDate.parse(
                    data.getProperty(prefix + "deadline", "")
                );

                double hours = Double.parseDouble(
                    data.getProperty(prefix + "hours", "")
                );

                loadedTasks.add(
                    new StudyTask(name, type, deadline, hours)
                );
            }

            boolean availabilityLoaded = false;

            for (int day = 0; day < loadedHours.length; day++) {
                LocalDate date = weekStart.plusDays(day);

                String text = data.getProperty(
                    "availability." + date
                );

                if (text != null) {
                    double hours = Double.parseDouble(text);

                    if (!Double.isFinite(hours)
                        || hours < 0
                        || hours > 24) {
                        throw new IllegalArgumentException(
                            "Saved availability must be between 0 and 24."
                        );
                    }

                    loadedHours[day] = hours;
                    availabilityLoaded = true;
                }
            }

            tasks.clear();
            tasks.addAll(loadedTasks);

            System.arraycopy(
                loadedHours, 0,
                dailyHours, 0,
                loadedHours.length
            );

            System.out.println(
                "Loaded " + tasks.size() + " saved tasks."
            );

            if (availabilityLoaded) {
                System.out.println(
                    "Loaded availability for matching dates. "
                        + "Other dates start with zero hours."
                );
            }

            return availabilityLoaded;
        } catch (
            IllegalArgumentException
            | DateTimeParseException exception
        ) {
            throw new IOException(
                "The saved data contains an invalid value.",
                exception
            );
        }
    }
}
