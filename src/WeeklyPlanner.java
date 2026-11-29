import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class WeeklyPlanner {
    public static void main(String[] args) {
        ArrayList<StudyTask> tasks = new ArrayList<>();
        System.out.println("Welcome to the Weekly Study Planner!");

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;

            while (running) {
                printMenu();

                if (!scanner.hasNextLine()) {
                    System.out.println("\nGoodbye!");
                    break;
                }

                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1":
                        addAssignment(scanner, tasks);
                        break;
                    case "2":
                    case "3":
                    case "4":
                    case "5":
                        // Later milestones will connect these options to planner features.
                        System.out.println("This feature is not implemented yet.");
                        break;
                    case "0":
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Enter a number from 0 to 5.");
                }
            }
        }
    }
private static void addAssignment(
    Scanner scanner,
    ArrayList<StudyTask> tasks
) {
    System.out.print("Assignment name: ");
    String name = scanner.nextLine().trim();

    if (name.isEmpty()) {
        System.out.println("The assignment needs a name.");
        return;
    }

    System.out.print("Due date (YYYY-MM-DD): ");
    String dateText = scanner.nextLine().trim();

    try {
        LocalDate deadline = LocalDate.parse(dateText);

        if (deadline.isBefore(LocalDate.now())) {
            System.out.println("The deadline cannot be in the past.");
            return;
        }

        StudyTask assignment = new StudyTask(
            name,
            StudyTask.Type.ASSIGNMENT,
            deadline
        );

        tasks.add(assignment);

        System.out.println("Added: " + assignment);
        System.out.println("Tasks stored: " + tasks.size());
    } catch (DateTimeParseException exception) {
        System.out.println("Invalid date. Use YYYY-MM-DD.");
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
}
