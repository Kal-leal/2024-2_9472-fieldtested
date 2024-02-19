package Client;

import java.time.LocalDate;
import java.util.*;
import java.io.*;

/**
 * This class represents details of members
 */
class Member{
    private String memEmail;

    public Member(String mEmail) {memEmail = mEmail;}

    public void setMemEmail(String inputEmail) {memEmail = inputEmail;}

    public String getMemEmail() {return memEmail;}
}

/**
 * This class represents the model for assigning of task
 */
class TaskMgmt {
    private String taskTitle;
    private String taskDescription;
    private LocalDate taskDeadline;
    private int taskPriority;
    private boolean taskCompleted;

    public TaskMgmt(String tTitle, String tDesc, LocalDate tDate, int tPriority) {
        taskTitle = tTitle;
        taskDescription = tDesc;
        taskDeadline = tDate;
        taskPriority = tPriority;
        taskCompleted = false;
    }

    public void setTaskTitle(String createTitle) {taskTitle = createTitle;}
    public void setTaskDescription(String createDescription) {taskDescription = createDescription;}
    public void setTaskDeadline(LocalDate dueDate) {taskDeadline = dueDate;}
    public void setTaskPriority(int taskPriority) {this.taskPriority = taskPriority;}
    public void setTaskCompleted(boolean taskCompleted) {this.taskCompleted = taskCompleted;}
    public String getTaskTitle() {return taskTitle;}
    public String getTaskDescription() {return taskDescription;}

    public LocalDate getTaskDeadline() {return taskDeadline;}

    public int getTaskPriority() {return taskPriority;}

    public boolean isTaskCompleted() {return taskCompleted;}

    /**
     * The main class
     */
public static class ProjectMgmtClient {
    public static void main(String[] args) {
        Scanner keyboard = new Scanner(System.in);

        System.out.println("Enter project name: ");
        String project_name = keyboard.nextLine();
        Project createProject = new Project(project_name);

        System.out.println("Add project members (Type 'done' if you done adding members to your project): ");
        String pMCEmail = keyboard.nextLine();
        while(!pMCEmail.equalsIgnoreCase("done")) {
            createProject.addMembers(pMCEmail);
            pMCEmail = keyboard.nextLine();
        }

        System.out.println("Assign task to project members");
        while (true) {
            System.out.println("Member email (Type 'done' if you are done assigning task to your members): ");
            String memberEmailInput = keyboard.nextLine();
            if (memberEmailInput.equalsIgnoreCase("done"))
                break;

            System.out.println("Task title: ");
            String taskTitleInput = keyboard.nextLine();

            System.out.println("Task description: ");
            String taskDescInput = keyboard.nextLine();

            System.out.println("Task deadline (yyyy-mm-dd): ");
            LocalDate taskDeadlineInput = LocalDate.parse(keyboard.nextLine());

            System.out.println("Task priority: ");
            int taskPriorityInput = Integer.parseInt(keyboard.nextLine());
            keyboard.nextLine();

            createProject.assignedTask(memberEmailInput, taskTitleInput, taskDescInput, taskDeadlineInput, taskPriorityInput);
        }

        System.out.println();
        System.out.println("Project " + createProject.getProjectName());
        System.out.println("Members: ");
        for (Member members : createProject.getProjectMembers()) {
            System.out.println("- " + members.getMemEmail());
        }

        System.out.println("task assigned to members: ");
        for (Map.Entry<Member, List<TaskMgmt>> projectEntry : createProject.getProjectTask().entrySet()) {
            System.out.println("- Member name: " + projectEntry.getKey().getMemEmail());
            System.out.println("  Task: ");
            for (TaskMgmt setTask : projectEntry.getValue()) {
                System.out.println("   - Title: " + setTask.getTaskTitle());
                System.out.println("     Description: " + setTask.getTaskDescription());
                System.out.println("     Deadline: " + setTask.getTaskDeadline());
                System.out.println("     Priority: " + setTask.getTaskPriority());
                System.out.println("     Status: " + (setTask.isTaskCompleted() ? "Completed" : "Not Completed"));
            }
        }
    }
}

}

//For project members