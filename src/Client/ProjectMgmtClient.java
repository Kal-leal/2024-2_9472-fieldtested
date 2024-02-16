package Client;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.DocumentBuilder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

public class ProjectMgmtClient {

    private String projectName;
    private List<String> projectMembers;
    private TaskMgmtClient projectTasks;
    private Date projectStartDate;
    private Date pprojectEndDate;

    public ProjectMgmtClient(String nameList) {
        projectName = nameList;
        this.projectMembers = new ArrayList<>();
        this.projectTasks = new TaskMgmtClient();
    }

    public void addMembers(String memberName) {
        projectMembers.add(memberName);
    }

    public void assignTask(String assignedTask, String assignedDescription) {
        projectTasks.addTask(assignedTask, assignedDescription);
    }

    public void isTaskCompleted(String taskName) {
        projectTasks.taskStatus(taskName);
    }

    public void displayProjectDetails() {
        System.out.println();
    }
}

class TaskList {

    private final String taskName;
    private final String taskDescription;
    private boolean isCompleted;

    public TaskList(String tName, String tDescription) {
        taskName = tName;
        taskDescription = tDescription;
        this.isCompleted = false;
    }


    public String getTaskName() {
        return taskName;
    }

    public String getTaskDescription() {
        return taskDescription;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean statusCompleted) {
        isCompleted = statusCompleted;
    }
}
class TaskMgmtClient {

    private List<TaskList> pinnedTask;
    public TaskMgmtClient() {
       pinnedTask = new ArrayList<>();
    }

    public void addTask(String memberTask, String memberTaskDesc) {
        TaskList newTask = new TaskList(memberTask, memberTaskDesc);
        pinnedTask.add(newTask);
    }

    public void taskStatus(String taskName) {
        for (TaskList newTask : pinnedTask) {
            if (newTask.getTaskName().equals(taskName)) {
                newTask.setCompleted(true);
                return;
            }
        }
        System.out.println("Task " + taskName + "is not found.");
    }

    public void displayMemberTask() {
        for (TaskList newTask : pinnedTask) {
            System.out.println("Name: " + newTask.getTaskName());
            System.out.println("Description: " + newTask.getTaskDescription());
            System.out.println("Status: " + (newTask.isCompleted() ? "Complete" : "Not Completed"));
        }
    }
}
//For project members