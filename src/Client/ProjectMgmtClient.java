package Client;

import java.time.format.DateTimeParseException;
import java.time.LocalDate;
import java.util.*;

/**
 * The Member class represents the members information
 * that will retrieve in adding of member in creation of project.
 */
class Member{
    // private attributes
    private String memEmail;

    /**
     * Constructor
     * @param mEmail The parameter will store the member email to a string
     */
    public Member(String mEmail) {memEmail = mEmail;}

    /**
     * Setter/Mutator of Member class
     * @param inputEmail The parameter takes the user input as string
     */
    public void setMemEmail(String inputEmail) {memEmail = inputEmail;}

    /**
     * Getter/Accessor
     * @return The email of the member
     */
    public String getMemEmail() {return memEmail;}
}

/**
 * This class represents the model for assigning of task
 * in making of the project.
 */
class TaskMgmt {
    // Private attributes
    private String taskTitle;
    private String taskDescription;
    private LocalDate taskDeadline;
    private int taskPriority;
    private boolean taskCompleted;

    /**
     * Constructors
     * @param tTitle The title of the task.
     * @param tDesc The description of the task.
     * @param tDate The date when will the task be done.
     * @param tPriority The level of task is given.
     */
    public TaskMgmt(String tTitle, String tDesc, LocalDate tDate, int tPriority) {
        taskTitle = tTitle;
        taskDescription = tDesc;
        taskDeadline = tDate;
        taskPriority = tPriority;
        taskCompleted = false;
    }

    // Mutators and Accessors of the TaskMgmt class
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

    public boolean taskNotification(int daysBefore) {
        LocalDate current = LocalDate.now();
        LocalDate deadlineApproach = taskDeadline.minusDays(daysBefore);
        return current.isAfter(deadlineApproach) && current.isBefore(taskDeadline);
    }

    /**
     * The main class for project management class
     */
    public static class ProjectMgmtClient {
        public static void main(String[] args) {
            // User input
            Scanner keyboard = new Scanner(System.in);
            // Create project
            Project createProject = null;

            try{
                // Name the project
                System.out.println("Enter project name: ");
                String project_name = keyboard.nextLine();
                createProject = new Project(project_name);

                System.out.println("Add project members (Type 'done' if you done adding members to your project)");
                String projectAction = keyboard.nextLine();
                while(!projectAction.equalsIgnoreCase("done")) {
                    // Add members in the project
                    if (projectAction.equalsIgnoreCase("add")) {
                        System.out.println("Enter member email to add: ");
                        String pMCEmail = keyboard.nextLine();
                        createProject.addMembers(pMCEmail);
                    } else if (projectAction.equalsIgnoreCase("remove")) {
                        // Remove member in the project
                        System.out.println("Enter member email to remove: ");
                        String removeMail = keyboard.nextLine();
                        // Indicate if member email is removed or not
                        boolean isRemoved = createProject.removeMember(removeMail);
                        if (isRemoved) {
                            System.out.println("Member remove successfully.");
                        } else {
                            System.out.println("Member email do not exist.");
                        }

                    } else {
                        System.out.println("Invalid input.");
                    }
                    projectAction = keyboard.nextLine();
                }

                // Assign task to members
                System.out.println("Assign task to project members");
                while (true) {
                    System.out.println("Member email (Type 'done' if you are done assigning task to your members): ");
                    String memberEmailInput = keyboard.nextLine();
                    if (memberEmailInput.equalsIgnoreCase("done"))
                        break;

                    // Create title for the member task
                    System.out.println("Task title: ");
                    String taskTitleInput = keyboard.nextLine();

                    // Create description
                    System.out.println("Task description: ");
                    String taskDescInput = keyboard.nextLine();

                    LocalDate taskDeadlineInput;
                    while (true) {
                        try {
                            // Set the task deadline
                            System.out.println("Task deadline (yyyy-mm-dd): ");
                            taskDeadlineInput = LocalDate.parse(keyboard.nextLine());
                            break;
                        } catch (DateTimeParseException errorDate) {
                            System.out.println("Invalid date format. Please enter the date format yyyy-mm-dd.");
                        }
                    }

                    // Task priority
                    System.out.println("Task priority: ");
                    int taskPriorityInput = Integer.parseInt(keyboard.nextLine());

                    // Retrieve project information
                    createProject.assignedTask(memberEmailInput, taskTitleInput, taskDescInput, taskDeadlineInput, taskPriorityInput);
                }

            } catch (DateTimeParseException dateException) {
                System.err.println("Error: " + dateException.getMessage());
            }

            // Check if the project is not empty
            if (createProject != null) {
                System.out.println();
                System.out.println("Project " + createProject.getProjectName());
                System.out.println("Members: ");
                for (Member members : createProject.getProjectMembers()) {
                    System.out.println("- " + members.getMemEmail());
                }

                // Project format
                System.out.println("task assigned to members: ");
                for (Map.Entry<Member, List<TaskMgmt>> projectEntry : createProject.getProjectTask().entrySet()) {
                    System.out.println("- Member name: " + projectEntry.getKey().getMemEmail());
                    System.out.println("  Task: ");
                    for (TaskMgmt setTask : projectEntry.getValue()) {
                        System.out.println("   - Title: " + setTask.getTaskTitle());
                        System.out.println("     Description: " + setTask.getTaskDescription());
                        System.out.println("     Deadline: " + setTask.getTaskDeadline());
                        System.out.println("     Priority: " + setTask.getTaskPriority());

                        // Check if the days is over the deadline
                        if (!setTask.isTaskCompleted() && setTask.getTaskDeadline().isBefore(LocalDate.now())) {
                            setTask.setTaskCompleted(false);
                            System.out.println("      Status: " + setTask.getTaskTitle() + "not completed.");
                        } else {
                            System.out.println("     Status: " + (setTask.isTaskCompleted() ? "Completed" : "Not Completed"));
                        }

                        // Task deadline notification
                        if (setTask.taskNotification(3)) {
                            System.out.println("Notification: Reminder!" + setTask.getTaskTitle()
                                    + " due on " + setTask.getTaskDeadline() + ".");
                        }
                    }
                }
            }
            keyboard.close();
        }
    }

}