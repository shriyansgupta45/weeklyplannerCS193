import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class WeeklyPlanner {
    private static final double ASSIGNMENT_BASE_HOURS = 0.5;
    private static final double EXAM_HOURS_PER_TOPIC = 0.5;

    public static void main(String[] args) {
        ArrayList<StudyTask> tasks = new ArrayList<>();

        LocalDate weekStart = LocalDate.now();
        double[] dailyHours = new double[7];

        System.out.println("Welcome to the Weekly Study Planner!");

        boolean availabilityEntered;

        try {
            availabilityEntered = PlannerStorage.load(
                tasks, dailyHours, weekStart
            );
        } catch (IOException exception) {
            System.out.println(
                "Could not load saved data: "
                    + exception.getMessage()
            );

            System.out.println(
                "Startup stopped so your saved file is not overwritten."
            );
            return;
        }

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;

            while (running) {
                printMenu();

                if (!scanner.hasNextLine()) {
                    break;
                }

                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1":
                        addTask(
                            scanner,
                            tasks,
                            StudyTask.Type.ASSIGNMENT
                        );

                        saveChanges(
                            tasks,
                            dailyHours,
                            weekStart,
                            availabilityEntered
                        );
                        break;

                    case "2":
                        addTask(
                            scanner,
                            tasks,
                            StudyTask.Type.EXAM
                        );

                        saveChanges(
                            tasks,
                            dailyHours,
                            weekStart,
                            availabilityEntered
                        );
                        break;

                    case "3":
                        displayTasks(tasks);
                        break;

                    case "4":
                        setAvailability(
                            scanner, dailyHours, weekStart
                        );

                        availabilityEntered = true;

                        saveChanges(
                            tasks,
                            dailyHours,
                            weekStart,
                            availabilityEntered
                        );
                        break;

                    case "5":
                        if (!availabilityEntered) {
                            System.out.println(
                                "Set your daily availability first."
                            );
                        } else {
                            generateWeeklyPlan(
                                tasks, dailyHours, weekStart
                            );
                        }
                        break;

                    case "0":
                        running = false;
                        break;

                    default:
                        System.out.println(
                            "Invalid option. Enter a number from 0 to 5."
                        );
                }
            }
        } catch (NoSuchElementException exception) {
            System.out.println("\nInput ended.");
        }

        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Add assignment");
        System.out.println("2. Add exam");
        System.out.println("3. View tasks");
        System.out.println("4. Set daily availability");
        System.out.println("5. Generate weekly plan");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void addTask(
        Scanner scanner,
        ArrayList<StudyTask> tasks,
        StudyTask.Type type
    ) {
        String name = readRequiredText(scanner, "Task name: ");
        LocalDate deadline = readDeadline(scanner);
        double estimatedHours = estimateHours(scanner, type);

        StudyTask task = new StudyTask(
            name, type, deadline, estimatedHours
        );

        tasks.add(task);
        System.out.println("Added: " + task);
    }

    private static String readRequiredText(
        Scanner scanner,
        String prompt
    ) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();

            if (!text.isEmpty()) {
                return text;
            }

            System.out.println("Please enter a value.");
        }
    }

    private static LocalDate readDeadline(Scanner scanner) {
        while (true) {
            String text = readRequiredText(
                scanner,
                "Deadline or exam date (YYYY-MM-DD): "
            );

            try {
                LocalDate deadline = LocalDate.parse(text);

                if (!deadline.isBefore(LocalDate.now())) {
                    return deadline;
                }

                System.out.println(
                    "Enter today's date or a future date."
                );
            } catch (DateTimeParseException exception) {
                System.out.println(
                    "Enter a valid date using YYYY-MM-DD."
                );
            }
        }
    }

    private static double estimateHours(
        Scanner scanner,
        StudyTask.Type type
    ) {
        if (type == StudyTask.Type.ASSIGNMENT) {
            int size = readIntInRange(
                scanner,
                "Size (1 = small, 2 = medium, 3 = large): ",
                1, 3
            );

            int difficulty = readIntInRange(
                scanner,
                "Difficulty (1 = easy, 2 = medium, 3 = hard): ",
                1, 3
            );

            return ASSIGNMENT_BASE_HOURS * size * difficulty;
        }

        int topics = readIntInRange(
            scanner,
            "Number of exam topics (1-100): ",
            1, 100
        );

        int confidence = readIntInRange(
            scanner,
            "Confidence (1 = low, 2 = medium, 3 = high): ",
            1, 3
        );

        int confidenceAdjustment = 4 - confidence;

        return EXAM_HOURS_PER_TOPIC
            * topics
            * confidenceAdjustment;
    }

    private static int readIntInRange(
        Scanner scanner,
        String prompt,
        int minimum,
        int maximum
    ) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();

            try {
                int value = Integer.parseInt(text);

                if (value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException exception) {
                // Invalid entries use the message below.
            }

            System.out.println(
                "Enter a whole number from "
                    + minimum + " to " + maximum + "."
            );
        }
    }

    private static void displayTasks(
        ArrayList<StudyTask> tasks
    ) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks have been added.");
            return;
        }

        System.out.println("Your tasks:");

        for (int i = 0; i < tasks.size(); i++) {
            System.out.println((i + 1) + ". " + tasks.get(i));
        }
    }

    private static void setAvailability(
        Scanner scanner,
        double[] dailyHours,
        LocalDate weekStart
    ) {
        for (int day = 0; day < dailyHours.length; day++) {
            System.out.println();
            System.out.println(
                "Availability for " + weekStart.plusDays(day)
            );

            dailyHours[day] = readDailyHours(scanner);
        }

        System.out.println("Weekly availability updated.");
    }

    private static double readDailyHours(Scanner scanner) {
        while (true) {
            System.out.print("Available study hours (0-24): ");
            String text = scanner.nextLine().trim();

            try {
                double hours = Double.parseDouble(text);

                if (Double.isFinite(hours)
                    && hours >= 0
                    && hours <= 24) {
                    return hours;
                }
            } catch (NumberFormatException exception) {
                // Invalid entries use the message below.
            }

            System.out.println(
                "Enter a number between 0 and 24."
            );
        }
    }

    private static void generateWeeklyPlan(
        ArrayList<StudyTask> tasks,
        double[] dailyHours,
        LocalDate weekStart
    ) {
        if (tasks.isEmpty()) {
            System.out.println("Add at least one task first.");
            return;
        }

        final double tolerance = 0.000001;

        ArrayList<StudyTask> orderedTasks =
            new ArrayList<>(tasks);

        orderedTasks.sort(
            Comparator.comparing(StudyTask::getDeadline)
        );

        double[] remainingHours = dailyHours.clone();

        ArrayList<ArrayList<String>> dailySessions =
            new ArrayList<>();

        for (int day = 0; day < dailyHours.length; day++) {
            dailySessions.add(new ArrayList<>());
        }

        ArrayList<String> warnings = new ArrayList<>();

        for (StudyTask task : orderedTasks) {
            double hoursLeft = task.getEstimatedHours();

            for (int day = 0; day < remainingHours.length; day++) {
                LocalDate date = weekStart.plusDays(day);

                if (!date.isBefore(task.getDeadline())) {
                    break;
                }

                if (hoursLeft <= tolerance) {
                    break;
                }

                double allocated = Math.min(
                    hoursLeft, remainingHours[day]
                );

                if (allocated <= tolerance) {
                    continue;
                }

                String session = String.format(
                    "%s: %s - %.2f hours",
                    task.getType(),
                    task.getName(),
                    allocated
                );

                dailySessions.get(day).add(session);

                remainingHours[day] -= allocated;
                hoursLeft -= allocated;
            }

            if (hoursLeft > tolerance) {
                warnings.add(
                    String.format(
                        "%s: %.2f hours could not fit before "
                            + "the deadline within this planning window.",
                        task.getName(),
                        hoursLeft
                    )
                );
            }
        }

        System.out.println();
        System.out.println("WEEKLY STUDY PLAN");
        System.out.println(
            weekStart + " through " + weekStart.plusDays(6)
        );

        for (int day = 0; day < dailyHours.length; day++) {
            System.out.println();
            System.out.println(weekStart.plusDays(day));

            ArrayList<String> sessions = dailySessions.get(day);

            if (sessions.isEmpty()) {
                System.out.println(
                    "  No study sessions scheduled."
                );
            } else {
                for (String session : sessions) {
                    System.out.println("  " + session);
                }
            }

            double scheduledHours =
                dailyHours[day] - remainingHours[day];

            System.out.printf(
                "  Scheduled: %.2f / %.2f available hours%n",
                scheduledHours,
                dailyHours[day]
            );
        }

        System.out.println();

        if (warnings.isEmpty()) {
            System.out.println(
                "All tasks fit before their deadlines."
            );
        } else {
            System.out.println("UNSCHEDULED WORK");

            for (String warning : warnings) {
                System.out.println("- " + warning);
            }
        }
    }

    private static void saveChanges(
        ArrayList<StudyTask> tasks,
        double[] dailyHours,
        LocalDate weekStart,
        boolean availabilityEntered
    ) {
        try {
            PlannerStorage.save(
                tasks,
                dailyHours,
                weekStart,
                availabilityEntered
            );
        } catch (IOException exception) {
            System.out.println(
                "Changes remain in memory, but could not be saved: "
                    + exception.getMessage()
            );
        }
    }
}
