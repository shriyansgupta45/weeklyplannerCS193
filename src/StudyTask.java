import java.time.LocalDate;

public class StudyTask {
    public enum Type {
        ASSIGNMENT,
        EXAM
    }

    private final String name;
    private final Type type;
    private final LocalDate deadline;

    public StudyTask(String name, Type type, LocalDate deadline) {
        this.name = name;
        this.type = type;
        this.deadline = deadline;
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

    @Override
    public String toString() {
        return type + ": " + name + " | Deadline: " + deadline;
    }
}
