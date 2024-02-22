package Client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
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

    /**
     * This method prompt the user if the days is over the deadline
     * @param daysBefore The gap between days before the deadline.
     * @return True if the days near the deadline, otherwise false.
     */
    public boolean taskNotification(int daysBefore) {
        LocalDate current = LocalDate.now();
        LocalDate deadlineApproach = taskDeadline.minusDays(daysBefore);
        return current.isAfter(deadlineApproach) && current.isBefore(taskDeadline);
    }

    /**
     * The main class for project management class
     */
public static class ProjectMgmtClient {
        public static void main(String[] args) throws IOException {
            // User input
            BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));
            // Initialize the new project as null
            Project newProject = null;

            try {
                // Create project
                newProject = createProject(keyboard);

                // Add and remove of member in the project
                addAndRemoveMembers(newProject, keyboard);

                // Assign task to members
                assignTasks(newProject, keyboard);

                // Error handler for date time format and user input
            } catch (DateTimeParseException | IOException userError) {
                System.err.println("Error: " + userError);
            } finally {
                keyboard.close();
            }

            if (newProject != null) {
                displayProjectDetails(newProject);
            }
        }

        /**
         * This method create project
         * @param keyboard The user input
         * @return The project name.
         * @throws IOException Handler exception for user input error.
         */

        //Will call addProject method in the server
        private static Project createProject(BufferedReader keyboard) throws IOException {
            System.out.println("Enter project name: ");
            String project_name = keyboard.readLine();
            System.out.println("Enter project description: ");
            String project_desc = keyboard.readLine();
            System.out.println("Enter the deadline for the project: ");
            LocalDate project_date  = LocalDate.parse(keyboard.readLine());
            return new Project(project_name, project_desc, project_date);
        }

        /**
         * This method allows the user to add and remove member from the project
         * @param projectPhase The projectPhase identifier object which member will add or remove from the project.
         * @param keyboard The BufferedReader object will read the user input.
         * @throws IOException The handler exception occurs if reading of input has errors.
         */
        private static void addAndRemoveMembers(Project projectPhase, BufferedReader keyboard) throws IOException {
            String project_action;
            do {
                System.out.println("Add or remove project members");
                project_action = keyboard.readLine();
                switch (project_action.toLowerCase()) {
                    case "add":
                        addProjectMember(projectPhase, keyboard);
                        break;
                    case "remove":
                        removeProjectMember(projectPhase, keyboard);
                        break;
                    case "done":
                        break;
                    default:
                        System.out.println("Invalid input");
                }
            } while (!project_action.equalsIgnoreCase("done"));
        }

        /**
         * This method adds member to the created project
         * @param projectPhase The projectPhase identifier object which add member to the project.
         * @param keyboard The BufferedReader object will read the input from the user.
         * @throws IOException The handler exception occurs if reading of input has errors.
         */
        private static void addProjectMember(Project projectPhase, BufferedReader keyboard) throws IOException {
            System.out.println("Member email (Type 'done' if you are done assigning task to your members): ");
            String memberEmailInput = keyboard.readLine();
            projectPhase.addMembers(memberEmailInput);
        }

        /**
         * This method remove member from the project
         * @param projectPhase The projectPhase identifier object which add member to the project.
         * @param keyboard The BufferedReader object will read the input from the user.
         * @throws IOException The handler exception occurs if reading of input has errors.
         */

        //Will call removeProjectMemberServer method
        private static void removeProjectMember(Project projectPhase, BufferedReader keyboard) throws IOException {
            // Remove member in the project
            System.out.println("Enter member email to remove: ");
            String removeMail = keyboard.readLine();
            // Indicate if member email is removed or not
            boolean isRemoved = projectPhase.removeMember(removeMail);
            if (isRemoved) {
                System.out.println("Member remove successfully.");
            } else {
                System.out.println("Member email do not exist.");
            }
        }

        /**
         * This method assigned task to specific member from the project.
         * @param projectPhase The projectPhase identifier object which add member to the project.
         * @param keyboard The BufferedReader object will read the input from the user.
         * @throws IOException The handler exception occurs if reading of input has errors.
         */

        //Will call assignTaskServer method in the server
        private static void assignTasks(Project projectPhase, BufferedReader keyboard) throws IOException {
            String memberEmailInput;
            // Assign task to members
            System.out.println("Assign task to project members");
            do {
                System.out.println("Member email (Type 'done' if you are done assigning task to your members): ");
                memberEmailInput = keyboard.readLine();
            } while (!memberEmailInput.equalsIgnoreCase("done"));
            assignTaskToMembers(projectPhase, memberEmailInput, keyboard);
        }
    }

    /**
     * THis method assign task to each member being added to the project.
     * @param projectPhase The projectPhase identifier object which add member to the project.
     * @param membersEmail The email of the members in the project.
     * @param keyboard The BufferedReader object will read the input from the user.
     * @throws IOException The handler exception occurs if reading of input has errors.
     */


    //This method will probably call the addTask method (Server)
    private static void assignTaskToMembers(Project projectPhase, String membersEmail, BufferedReader keyboard) throws IOException {
        // Create title for the member task
        System.out.println("Task title: ");
        String taskTitleInput = keyboard.readLine();

        // Create description
        System.out.println("Task description: ");
        String taskDescInput = keyboard.readLine();

        LocalDate taskDeadlineInput;
        while (true) {
            try {
                // Set the task deadline
                System.out.println("Task deadline (yyyy-mm-dd): ");
                taskDeadlineInput = LocalDate.parse(keyboard.readLine());
                break;
            } catch (DateTimeParseException errorDate) {
                System.out.println("Invalid date format. Please enter the date format yyyy-mm-dd.");
            }
        }

        // Task priority
        System.out.println("Task priority: ");
        int taskPriorityInput = Integer.parseInt(keyboard.readLine());

        // Populate
        projectPhase.assignedTask(membersEmail, taskTitleInput, taskDescInput, taskDeadlineInput, taskPriorityInput);
    }

    /**
     * THis method display the contents of the project.
     * @param displayProjectContent The object identifier that will display all the information from the project and each member tasks/
     */

    //Will call getAllProjects Method (Server)
    private static void displayProjectDetails(Project displayProjectContent) {
        System.out.println();
        System.out.println("Project name: " + displayProjectContent.getProjectName());
        System.out.println("Description: " + displayProjectContent.getProjectInformation());
        System.out.println("Due date: " + displayProjectContent.getProjectSubmissionDate());
        System.out.println("---------------------------------------------------------------");
        System.out.println("Members: ");
        for (Member members : displayProjectContent.getProjectMembers()) {
            System.out.println("- " + members.getMemEmail());
        }

        // Project format
        System.out.println("task assigned to members: ");
        for (Map.Entry<Member, List<TaskMgmt>> projectEntry : displayProjectContent.getProjectTask().entrySet()) {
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
    //Method to remove/delete the whole project (client)- will call removeProject in the server
    //Method to edit projectName (Client) - will call updateProjectName (server)
    //Method to edit projectDescription (Client) - will call updateProjDescription (server)
    //Method to edit projectDueDate (Client) - will call updateProjDueDate (server)


}