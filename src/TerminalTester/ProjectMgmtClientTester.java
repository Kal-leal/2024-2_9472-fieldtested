package TerminalTester;

import java.io.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class ProjectMgmtClientTester {

    public static void main(String[] args) throws IOException {
        BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));
        ProjectClientTester newProject = null;
        try {
            newProject = createProject(keyboard);
            addAndRemoveMembers(newProject, keyboard);
            assignTasks(newProject, keyboard);
            updateTaskDetails(newProject, keyboard);
            updateDaProject(newProject, keyboard);
            deleteDaProject(newProject, keyboard);
        } catch (DateTimeParseException | IOException dateTimeErrors) {
            System.err.println("Error: " + dateTimeErrors);
        } finally {
            keyboard.close();
        }

        if (newProject != null) {
            displayProjectInfo(newProject);
        }
    }

    /**
     * This method creates a project
     *
     * @param keyboard The user input
     * @return The project name.
     * @throws IOException Handler exception for user input error.
     */

    private static ProjectClientTester createProject(BufferedReader keyboard) throws IOException {
        System.out.println("Enter project name: ");
        String enterProjName = keyboard.readLine();
        System.out.println("Enter project description: ");
        String enterProjDescription = keyboard.readLine();
        System.out.println("Enter project deadline: ");
        LocalDateTime enterProjDeadline = LocalDateTime.parse(keyboard.readLine());
        return new ProjectClientTester(enterProjName, enterProjDescription, enterProjDeadline);
    }

    /**
     * This method deletes the whole project permanently.
     *
     * @param deletePermanently The deletePermanently allows the user to perform deletion of a project.
     * @param keyboard          The BufferedReader reads the user input.
     * @throws IOException The error handler that will prompt the user if an error occurs.
     */
    private static void deleteDaProject(ProjectClientTester deletePermanently, BufferedReader keyboard) throws IOException {
        if (deletePermanently == null) {
            System.out.println("There is no existing project.");
            return;
        }

        System.out.println("Are you sure you want to delete the project? (yes or no): ");
        try {
            String confirmation = keyboard.readLine().toLowerCase();
            if (confirmation.equals("yes")) {
                deletePermanently.deleteProject();
                System.out.println("Project successfully deleted.");
            } else {
                System.out.println("Canceled.");
            }
        } catch (IOException ex) {
            System.err.println("Error reading input.");
        }
    }

    /**
     * This method allows the user to add and remove member from the project
     *
     * @param insideProject The insideProject identifier object which member will add or remove from the project.
     * @param keyboard      The BufferedReader object will read the user input.
     * @throws IOException The handler exception occurs if reading of input has errors.
     */

    private static void addAndRemoveMembers(ProjectClientTester insideProject, BufferedReader keyboard) throws IOException {
        String performAction;

        do {
            System.out.println("[Add or Remove] members");
            performAction = keyboard.readLine();

            switch (performAction.toLowerCase()) {
                case "add":
                    addMemberToProject(insideProject, keyboard);
                    break;
                case "remove":
                    removeMemberToProject(insideProject, keyboard);
                    break;
                case "done":
                    break;
                default:
                    System.out.println("Invalid input.");
            }
        } while (!performAction.equalsIgnoreCase("done"));
    }

    /**
     * This method adds a member to the created project
     *
     * @param insideProject The insideProject identifier object that adds member to the project.
     * @param keyboard      The BufferedReader object will read the input from the user.
     * @throws IOException The handler exception occurs if reading of input has errors.
     */

    private static void addMemberToProject(ProjectClientTester insideProject, BufferedReader keyboard) throws IOException {
        System.out.print("Type [done] if you are done adding members to your project.");
        System.out.println("Enter email members: ");
        String enterMembersEmail = keyboard.readLine();
        insideProject.addMembers(enterMembersEmail);
    }

    /**
     * This method remove member from the project
     *
     * @param insideProject The insideProject identifier object that adds member to the project.
     * @param keyboard      The BufferedReader object will read the input from the user.
     * @throws IOException The handler exception occurs if reading of input has errors.
     */

    private static void removeMemberToProject(ProjectClientTester insideProject, BufferedReader keyboard) throws IOException {
        // Remove member in the project
        System.out.println("Enter member email to remove: ");
        String removeMail = keyboard.readLine();
        // Indicate if member email is removed or not
        boolean isRemoved = insideProject.removeMember(removeMail);
        if (isRemoved) {
            System.out.println("Member remove successfully.");
        } else {
            System.out.println("Member email do not exist.");
        }
    }

    /**
     * This method assigned a task to a specific member from the project.
     *
     * @param insideProject The insideProject identifier object that adds member to the project.
     * @param keyboard      The BufferedReader object will read the input from the user.
     * @throws IOException The handler exception occurs if reading of input has errors.
     */

    private static void assignTasks(ProjectClientTester insideProject, BufferedReader keyboard) throws IOException {
        String memberEmailInput;
        // Assign task to members
        System.out.println("Assign task to project members");
        do {
            System.out.println("Member email (Type 'done' if you are done assigning task to your members): ");
            memberEmailInput = keyboard.readLine();
        } while (!memberEmailInput.equalsIgnoreCase("done"));
        assignTaskToMembers(insideProject, memberEmailInput, keyboard);
        updateTaskDetails(insideProject, keyboard);
    }

    /**
     * THis method assign task to each member being added to the project.
     *
     * @param insideProject The insideProject identifier object that adds member to the project.
     * @param membersEmail  The email of the members in the project.
     * @param keyboard      The BufferedReader object will read the input from the user.
     * @throws IOException The handler exception occurs if reading of input has errors.
     */

    private static void assignTaskToMembers(ProjectClientTester insideProject, String membersEmail, BufferedReader keyboard) throws IOException {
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

        insideProject.assignedTask(membersEmail, taskTitleInput, taskDescInput, taskDeadlineInput, taskPriorityInput);
    }

    /**
     * THis method displays the contents of the project.
     *
     * @param displayProjectContent The object identifier that will display all the information from the project and each member tasks/
     */

    private static void displayProjectInfo(ProjectClientTester displayProjectContent) {
        System.out.println();
        System.out.println("Project " + displayProjectContent.getProjectName());
        System.out.println("Members: ");
        for (ProjectMembersTester members : displayProjectContent.getProjectMembers()) {
            System.out.println("- " + members.getMemEmail());
        }

        // Project format
        System.out.println("task assigned to members: ");
        for (Map.Entry<ProjectMembersTester, List<TaskMgmtTester>> projectEntry : displayProjectContent.getProjectTask().entrySet()) {
            ProjectMembersTester member = projectEntry.getKey();
            System.out.println("- Member name: " + member.getMemEmail());
            System.out.println("  Task: ");
            List<TaskMgmtTester> tasks = projectEntry.getValue();
            for (TaskMgmtTester setTask : tasks) {
                System.out.println("   - Title: " + setTask.getTaskTitle());
                System.out.println("     Description: " + setTask.getTaskDescription());
                System.out.println("     Deadline: " + setTask.getTaskDeadline());
                System.out.println("     Priority: " + setTask.getTaskPriority());

                // Check if the days is over the deadline
                if (!setTask.isTaskCompleted() && setTask.getTaskDeadline().isBefore(LocalDate.now())) {
                    setTask.setTaskCompleted(false);
                    System.out.println("      Status: " + setTask.getTaskTitle() + " not completed.");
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

    /**
     * This method allows the user to update their given task.
     *
     * @param insideProject The insideProject perform the action being chosen by the user to update.
     * @param keyboard      The BufferedReader read the user input.
     * @throws IOException The error handle if the user enters an invalid input from the choices.
     */
    private static void updateTaskDetails(ProjectClientTester insideProject, BufferedReader keyboard) throws IOException {
        System.out.println("Enter the member email you want to update: ");
        String updateMemTask = keyboard.readLine();

        TaskMgmtTester updateInput = insideProject.getMemberTask(updateMemTask);

        if (updateInput != null) {
            System.out.println("     Title: " + updateInput.getTaskTitle());
            System.out.println("     Description: " + updateInput.getTaskDescription());
            System.out.println("     Deadline: " + updateInput.getTaskDeadline());
            System.out.println("     Priority: " + updateInput.getTaskPriority());

            System.out.println("Which do you want to update from the member task? ");
            String userUpdate = keyboard.readLine();

            switch (userUpdate) {
                case "title":
                    System.out.println("New task title: ");
                    updateInput.setTaskTitle(keyboard.readLine());
                    break;
                case "description":
                    System.out.println("New task description: ");
                    updateInput.setTaskDescription(keyboard.readLine());
                    break;
                case "deadline":
                    System.out.println("New task deadline (yyyy-mm-dd): ");
                    updateInput.setTaskDeadline(LocalDate.parse(keyboard.readLine()));
                    break;
                case "priority":
                    System.out.println("New task priority: ");
                    updateInput.setTaskPriority(Integer.parseInt(keyboard.readLine()));
                    break;
                default:
                    System.out.println("Invalid choice.");
                    break;
            }
        } else {
            System.out.println("No task assigned to this member.");
        }
    }

    /**
     * THis method allows the user to update the project.
     *
     * @param daProject The daProject allows the user to update the specific from the project, such as the name, description, and deadline.
     * @param keyboard  The BufferedReader reads the user input.
     * @throws IOException The error handler that prompts the user if error occurs.
     */
    private static void updateDaProject(ProjectClientTester daProject, BufferedReader keyboard) throws IOException {
        System.out.print("Do you want to update your project? ");
        System.out.println("[name]              Update project name");
        System.out.println("[description]       Update project description");
        System.out.println("[deadline]          Update project deadline");
        System.out.println("Type your choice in lower case.");

        String updateByChoice = keyboard.readLine();

        switch (updateByChoice) {
            case "name":
                System.out.println("Enter new project name: ");
                daProject.setProjectName(keyboard.readLine());
                break;
            case "description":
                System.out.println("Enter new project description: ");
                daProject.setProjectInformation(keyboard.readLine());
                break;
            case "deadline":
                System.out.println("Enter new project deadline (yyyy-mm-dd): ");
                daProject.setProjectSubmissionDate(LocalDateTime.parse(keyboard.readLine()));
                break;
            default:
                System.out.println("Invalid choice.");
                break;
        }
    }
}
