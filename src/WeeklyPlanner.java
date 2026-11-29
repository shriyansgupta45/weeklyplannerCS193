import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Scanner;

public class WeeklyPlanner {
    private static final double ASSIGNMENT_BASE_HOURS = 0.5;
    private static final double EXAM_HOURS_PER_TOPIC = 0.5;

    public static void main(String[] args) {
        ArrayList<StudyTask> tasks = new ArrayList<>();

        LocalDate weekStart = LocalDate.now();
        double[] dailyHours = new double[7];

        boolean availabilityEntered = false;

        System.out.println("Welcome to the Weekly Study Planner!");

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
                        break;

                    case "2":
                        addTask(
                            scanner,
                            tasks,
                            StudyTask.Type.EXAM
                        );
                        break;

                    case "3":
                        displayTasks(tasks);
                        break;

                    case "4":
                        setAvailability(
                            scanner,
                            dailyHours,
                            weekStart
                        );

                        availabilityEntered = true;
                        break;

                    case "5":
                        if (!availabilityEntered) {
                            System.out.println(
                                "Set your daily availability first."
                            );
                        } else {
                            generateWeeklyPlan(
                                tasks,
                                dailyHours,
                                weekStart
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

            System.out.println("Goodbye!");
        }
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
        System.out.print("Task name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("The task needs a name.");
            return;
        }

        System.out.print("Deadline or exam date (YYYY-MM-DD): ");
        String dateText = scanner.nextLine().trim();

        try {
            LocalDate deadline = LocalDate.parse(dateText);

            if (deadline.isBefore(LocalDate.now())) {
                System.out.println(
                    "The date cannot be in the past."
                );
                return;
            }

            double estimatedHours = estimateHours(scanner, type);

            StudyTask task = new StudyTask(
                name,
                type,
                deadline,
                estimatedHours
            );

            tasks.add(task);

            System.out.println("Added: " + task);
        } catch (DateTimeParseException exception) {
            System.out.println(
                "Invalid date. Use YYYY-MM-DD."
            );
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
                1,
                3
            );

            int difficulty = readIntInRange(
                scanner,
                "Difficulty (1 = easy, 2 = medium, 3 = hard): ",
                1,
                3
            );

            return ASSIGNMENT_BASE_HOURS * size * difficulty;
        }

        int topics = readIntInRange(
            scanner,
            "Number of exam topics (1-100): ",
            1,
            100
        );

        int confidence = readIntInRange(
            scanner,
            "Confidence (1 = low, 2 = medium, 3 = high): ",
            1,
            3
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
            System.out.println(
                (i + 1) + ". " + tasks.get(i)
            );
        }
    }

    private static void setAvailability(
        Scanner scanner,
        double[] dailyHours,
        LocalDate weekStart
    ) {
        for (int day = 0; day < dailyHours.length; day++) {
            LocalDate date = weekStart.plusDays(day);

            System.out.println();
            System.out.println("Availability for " + date);

            dailyHours[day] = readDailyHours(scanner);
        }

        System.out.println("Weekly availability updated.");
    }

    private static double readDailyHours(
        Scanner scanner
    ) {
        while (true) {
            System.out.print(
                "Available study hours (0-24): "
            );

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

        ArrayList<StudyTask> orderedTasks =
            new ArrayList<>(tasks);

        orderedTasks.sort(
            Comparator.comparing(StudyTask::getDeadline)
        );

        System.out.println();
        System.out.println("Tasks in deadline order:");

        for (StudyTask task : orderedTasks) {
            System.out.println(task);
        }

        System.out.println();
        System.out.println("Available hours:");

        for (int day = 0; day < dailyHours.length; day++) {
            System.out.println(
                weekStart.plusDays(day)
                    + ": " + dailyHours[day] + " hours"
            );
        }

        System.out.println();
        System.out.println(
            "Scheduling preparation complete."
        );
        System.out.println(
            "The allocation loop still needs implementation."
        );

    }
}
