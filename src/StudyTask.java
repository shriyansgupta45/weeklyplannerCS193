import java.time.LocalDate;

public class StudyTask {
    public enum Type {
        ASSIGNMENT,
        EXAM
    }

    private final String name;
    private final Type type;
    private final LocalDate deadline;
    private final double estimatedHours;

    public StudyTask(
        String name,
        Type type,
        LocalDate deadline,
        double estimatedHours
    ) {
        this.name = name;
        this.type = type;
        this.deadline = deadline;
        this.estimatedHours = estimatedHours;
    }

    public String getName() {
        return name;
    }

    public Type getType() {
        return type;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public double getEstimatedHours() {
        return estimatedHours;
    }

    @Override
    public String toString() {
        return type + ": " + name
            + " | Deadline: " + deadline
            + " | Estimated hours: " + estimatedHours;
    }
}
