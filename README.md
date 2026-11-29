# Weekly Study Planner

## Project Goal

A Java command-line application that helps students balance assignments and exam preparation. Students enter tasks, deadlines, and available study hours. The program estimates the workload, creates a seven-day study plan, and reports work that cannot fit.

## MVP Scope

- Add assignments and exams with names and deadlines.
- Estimate assignment time using size and difficulty.
- Estimate exam preparation time using topic count and confidence.
- Enter daily study availability, including fractional hours.
- Prioritize earlier deadlines while respecting daily time limits.
- Split work across days and report unscheduled hours.
- Save and load tasks and availability automatically.
- Validate names, dates, ratings, and available hours.

## Requirements

- A Java Development Kit (JDK) version 11 or newer, including both `java` and `javac`.
- Git to clone the repository.
- A terminal. The commands below use macOS/Linux shell syntax.

The application uses Java's standard library. No external packages, database, API keys, or internet connection are required to run it after downloading the code.

Check that Java and the compiler are available:

```bash
java -version
javac -version
```

## Download, Compile, and Run

Clone the repository and enter its folder:

```bash
git clone https://github.com/shriyansgupta45/weeklyplannerCS193.git
cd weeklyplannerCS193
```

Compile all source files into the `out` folder:

```bash
mkdir -p out
javac -d out src/*.java
```

Successful compilation normally produces no output. If compilation reports errors, resolve them before running the program.

Start the planner:

```bash
java -cp out WeeklyPlanner
```

`-cp out` tells Java where to find the compiled classes. Run these commands from the repository folder so saved data is stored in a consistent location.

After editing or downloading updated Java files, compile again before restarting the program.

## Using the Menu

Enter an option and press Enter:

| Option | Action | Information requested |
| --- | --- | --- |
| `1` | Add an assignment | Name, deadline, size, and difficulty |
| `2` | Add an exam | Name, exam date, topic count, and confidence |
| `3` | View tasks | Displays stored tasks and their estimates |
| `4` | Set availability | Available hours for each of the next seven days |
| `5` | Generate a plan | Displays daily sessions and any unscheduled work |
| `0` | Exit | Ends the program |

Dates use `YYYY-MM-DD`. Input accepts today's date or a future date. Assignment size and difficulty range from 1 to 3; exam topic count ranges from 1 to 100; confidence ranges from 1 to 3. Daily availability accepts values from 0 to 24, including decimals such as `1.5`.

For a first run, add an assignment and an exam with future deadlines, enter availability using option `4`, and generate the plan using option `5`.

## How the Code Works

### Source Files

| File | Responsibility |
| --- | --- |
| [WeeklyPlanner.java](src/WeeklyPlanner.java) | Runs the menu, validates input, calculates estimates, collects availability, and generates the schedule |
| [StudyTask.java](src/StudyTask.java) | Represents an assignment or exam with a name, type, deadline, and estimated hours; validates those values and provides getters |
| [PlannerStorage.java](src/PlannerStorage.java) | Saves and loads task information and availability using a local text file |
| [StudyTaskTest.java](src/StudyTaskTest.java) | Runs checks for task fields and invalid estimated hours |

### Time Estimates

Assignments use:

```text
estimated hours = 0.5 × size × difficulty
```

Size is 1 for small, 2 for medium, or 3 for large. Difficulty is 1 for easy, 2 for medium, or 3 for hard. For example, size 2 and difficulty 2 produce an estimate of 2 hours.

Exam preparation uses:

```text
estimated hours = 0.5 × topic count × (4 − confidence)
```

Confidence is 1 for low, 2 for medium, or 3 for high. Higher confidence reduces the estimate. For example, 2 topics and confidence 1 produce an estimate of 3 hours.

These are fixed planning assumptions. They are rough estimates rather than predictions learned from a student's history.

### Scheduling

The planning window begins on the date the program starts and covers seven days.

1. Copy the task list and sort it by earliest deadline.
2. Copy daily availability so generating a plan preserves the user's original hours.
3. For each task, visit available days before its deadline.
4. Allocate the smaller of the task's remaining hours and the day's remaining hours.
5. Subtract that allocation from both remaining values and record the session.
6. Display the sessions grouped by day and report any task hours left over.

The deadline date itself is excluded. A task due today will therefore be reported as unscheduled. Tasks can span multiple days, but the algorithm fills the earliest available days rather than evenly spreading study sessions.

An unscheduled-work warning means the work cannot fit before its deadline within the current seven-day window. A task with a later deadline may still fit in a future planning window.

### Saving and Loading

The program saves automatically after adding a task or completing availability entry. On startup, it loads:

```text
data/planner.properties
```

The file stores each task's name, type, deadline, and estimated hours. Availability is stored against actual dates. On a later startup, matching dates are loaded and dates without saved hours start at zero.

The `data` folder is created when saving. A missing file starts a new planner. Invalid saved data stops startup and displays an error so it can be checked before further saving. Save failures display an error; the current changes remain in memory for that session.

Plans are recalculated when requested. The `data` and `out` folders are excluded from Git by `.gitignore`.

## Testing

Compile the source files, then run the task checks:

```bash
mkdir -p out
javac -d out src/*.java
java -cp out StudyTaskTest
```

Expected output:

```text
All StudyTask checks passed.
```

These automated checks cover task getters and rejection of zero, negative, `NaN`, and infinite estimated hours. They do not exercise the complete interactive planner.

### Manual Planner Checks

Run `java -cp out WeeklyPlanner` and check the following:

| Check | Expected behavior |
| --- | --- |
| Add an assignment and an exam, then select `3` | Both appear with their calculated estimates |
| Provide enough hours before the deadlines | All tasks fit and daily limits are respected |
| Generate the same plan twice | Both plans have the same allocations |
| Set all seven days to zero hours | Work is reported as unscheduled |
| Add a task due today | No work is allocated on its deadline date |
| Enter blank names, invalid dates, letters for ratings, or out-of-range hours | Input is rejected and correction is requested |
| Exit, restart from the same folder, and view tasks | Saved tasks and matching dates' availability reload |

## Troubleshooting

- **`javac` is not found:** Install a JDK and check that its commands are available in your terminal.
- **Source files are not found:** Run the compile command from the repository folder, where `src` is located.
- **Java cannot find `WeeklyPlanner`:** Compile successfully first, then use `java -cp out WeeklyPlanner` from the repository folder.
- **Old menu behavior appears:** Download any newer repository changes and compile again. Running `java` alone does not rebuild edited source files.
- **Saved information appears missing:** Start the program from the same repository folder used previously; its data path is relative to the current folder.

## Tech Stack

- Java for the application and terminal interface.
- `Scanner` for user input.
- `ArrayList` and arrays for tasks, sessions, and daily availability.
- `LocalDate` for dates and deadline comparisons.
- `Comparator` and `List.sort` for deadline ordering.
- `Files`, `Path`, and `Properties` for local persistence.
- Git and GitHub for version control.

All assignment, exam, and availability information comes from user input. No external data sources are used.

## Limitations and Future Plans

The MVP plans daily hour budgets rather than exact appointment times. It uses fixed estimates and does not currently track completed work or remove old tasks.

Future improvements:

- Improve estimates by comparing predicted and actual completion times.
- Export study sessions to a calendar.
- Add reminders for study sessions and deadlines.

## Design Documents

- [Eisenhower matrix](Eisenhower%20Matrix%20WeeklyPlanner.pdf)
- [System diagram](System%20diagram%20CS193.jpg)
