import java.time.LocalDate;

public class StudyTaskTest {
    public static void main(String[] args) {
        StudyTask assignment = new StudyTask(
            "Java Homework",
            StudyTask.Type.ASSIGNMENT,
            LocalDate.of(2026, 12, 5),
            2.0
        );

        System.out.println("Assignment check:");
        System.out.println(assignment.getName());
        System.out.println(assignment.getType());
        System.out.println(assignment.getDeadline());
        System.out.println(assignment.getEstimatedHours());
        System.out.println(assignment);

        StudyTask exam = new StudyTask(
            "Math Exam",
            StudyTask.Type.EXAM,
            LocalDate.of(2026, 12, 8),
            3.0
        );

        System.out.println();
        System.out.println("Exam check:");
        System.out.println(exam);
    }
}
