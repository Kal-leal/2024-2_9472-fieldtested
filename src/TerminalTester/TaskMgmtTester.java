package TerminalTester;

import java.time.LocalDate;

public class TaskMgmtTester {
    // Private attributes
    private String taskTitle;
    private String taskDescription;
    private LocalDate taskDeadline;
    private int taskPriority;
    private boolean taskCompleted;

    /**
     * Constructors
     *
     * @param tTitle    The title of the task.
     * @param tDesc     The description of the task.
     * @param tDate     The date when will the task be done.
     * @param tPriority The level of task is given.
     */
    public TaskMgmtTester(String tTitle, String tDesc, LocalDate tDate, int tPriority) {
        taskTitle = tTitle;
        taskDescription = tDesc;
        taskDeadline = tDate;
        taskPriority = tPriority;
        taskCompleted = false;
    }

    // Mutators and Accessors of the TaskMgmtTester class
    public void setTaskTitle(String createTitle) {
        taskTitle = createTitle;
    }

    public void setTaskDescription(String createDescription) {
        taskDescription = createDescription;
    }

    public void setTaskDeadline(LocalDate dueDate) {
        taskDeadline = dueDate;
    }

    public void setTaskPriority(int taskPriority) {
        this.taskPriority = taskPriority;
    }

    public void setTaskCompleted(boolean taskCompleted) {
        this.taskCompleted = taskCompleted;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public String getTaskDescription() {
        return taskDescription;
    }

    public LocalDate getTaskDeadline() {
        return taskDeadline;
    }

    public int getTaskPriority() {
        return taskPriority;
    }

    public boolean isTaskCompleted() {
        return taskCompleted;
    }

    /**
     * This method prompts the user if the days is over the deadline
     *
     * @param daysBefore The gap between days before the deadline.
     * @return True if the days near the deadline, otherwise false.
     */
    public boolean taskNotification(int daysBefore) {
        LocalDate current = LocalDate.now();
        LocalDate deadlineApproach = taskDeadline.minusDays(daysBefore);
        return current.isAfter(deadlineApproach) && current.isBefore(taskDeadline);
    }
}
