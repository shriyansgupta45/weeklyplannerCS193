# Weekly Study Planner

## Project Goal

Build a Java command-line planner that helps students balance assignments and exam preparation. The program will estimate study time and suggest a weekly schedule based on deadlines and available study hours.

## MVP Scope

- Accept assignments, exams, deadlines, workload details, and daily study availability.
- Estimate assignment completion time using workload and difficulty.
- Estimate exam preparation time using the number of topics and the student's confidence.
- Generate a weekly schedule that prioritizes earlier deadlines and respects daily study limits.
- Display a partial schedule and flag unscheduled work when there is insufficient time.
- Save and load tasks and availability using a local text file.

Time estimates will use simple rules rather than machine learning.

## Future Plans

- Improve time estimates by comparing previous estimates with actual completion times.
- Export planned study sessions to a calendar.
- Add reminders for upcoming study sessions and deadlines.

## Tech Stack

- Language: Java
- Interface: Terminal menu
- User input: Scanner
- In-memory task storage: ArrayList
- Date handling: LocalDate
- Deadline sorting: List.sort and Comparator
- File handling: Files and Path
- Persistent storage: Local plain text file
- Version control: Git and GitHub

The MVP will use Java's standard library without external dependencies. All assignment, exam, and availability information will come from user input; no external APIs are required.

## Project Status

Milestone 1: the terminal menu runs, handles invalid selections, and exits. Task entry, availability, estimates, scheduling, and saving/loading are planned and are not implemented yet.

## Run the Program

Install a Java Development Kit (JDK) and run these commands from the repository folder:

```sh
mkdir -p out
javac -d out src/WeeklyPlanner.java
java -cp out WeeklyPlanner
```

The starter has been checked with JDK 21. Options 1 through 5 currently display a message explaining that the feature is not implemented yet. Enter 0 to exit.

## Build Plan

See [the six implementation milestones](docs/build-plan.md). Each completed milestone will have its own commit and push.

## Testing

### StudyTask compilation check

Command:

```bash
javac -d out src/StudyTask.java
```

Result: Compilation completed without errors.

Behavior tests for the constructor, getters, and toString method are the next step.
