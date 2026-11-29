# Six Implementation Milestones

Each milestone should produce a runnable improvement, be checked, and receive its own commit and push after it is complete.

| Milestone | Change | Check before committing |
| --- | --- | --- |
| 1. Runnable foundation | Add a Java entry point, terminal menu, exit option, and build instructions. | Compile; try a valid option, an invalid option, and exit. |
| 2. Assignments and exams | Define a task class, collect task information, and list stored tasks. | Add one assignment and one exam; verify the list and reject invalid input. |
| 3. Availability | Collect a start date and available hours for each day of a seven-day planning window. | Accept zero available hours; reject negative hours and values above 24. |
| 4. Time estimates | Choose and document simple estimation rules for assignment workload and exam topics/confidence. | Work through estimates by hand; compare them with program output. |
| 5. Schedule and capacity | Order work by deadline, split it across available days before the deadline, and report unscheduled hours. | Check one week that fits and one that does not; never exceed daily availability. |
| 6. Persistence and review | Save/load tasks and availability, handle a missing data file, and update usage documentation. | Restart and verify saved data; then try the entire input-to-schedule workflow. |

## Keep the code understandable

- Use descriptive names and small methods that each do one job.
- Separate user input from estimation and scheduling as those features are introduced.
- Use Java's standard library and a local text file.
- Explain assumptions and scheduling rules in the README.
- Keep commits tied to real completed milestones.

## Next design exercise

Before milestone 2, decide which fields an assignment and an exam share, which fields differ, and what input values are valid. Sketch a task class before implementing it.
