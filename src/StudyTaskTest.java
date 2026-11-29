import java.time.LocalDate;

public class StudyTaskTest {
    public static void main(String[] args) {
        LocalDate deadline = LocalDate.of(2030, 12, 5);

        StudyTask assignment = new StudyTask(
            "Java Homework",
            StudyTask.Type.ASSIGNMENT,
            deadline,
            2.0
        );

        check(
            assignment.getName().equals("Java Homework"),
            "Assignment name"
        );

        check(
            assignment.getType() == StudyTask.Type.ASSIGNMENT,
            "Assignment type"
        );

        check(
            assignment.getDeadline().equals(deadline),
            "Assignment deadline"
        );

        check(
            assignment.getEstimatedHours() == 2.0,
            "Assignment estimated hours"
        );

        StudyTask exam = new StudyTask(
            "Math Exam",
            StudyTask.Type.EXAM,
            deadline,
            3.0
        );

        check(
            exam.getType() == StudyTask.Type.EXAM,
            "Exam type"
        );

        check(
            exam.getEstimatedHours() == 3.0,
            "Exam estimated hours"
        );

        checkInvalidHours(0);
        checkInvalidHours(-1);
        checkInvalidHours(Double.NaN);
        checkInvalidHours(Double.POSITIVE_INFINITY);

        System.out.println("All StudyTask checks passed.");
    }

    private static void check(
        boolean condition,
        String description
    ) {
        if (!condition) {
            throw new AssertionError(
                "Failed: " + description
            );
        }
    }

    private static void checkInvalidHours(double hours) {
        boolean rejected = false;

        try {
            new StudyTask(
                "Invalid Task",
                StudyTask.Type.ASSIGNMENT,
                LocalDate.of(2030, 12, 5),
                hours
            );
        } catch (IllegalArgumentException exception) {
            rejected = true;
        }

        check(rejected, "Invalid estimated hours rejected");
    }
}
