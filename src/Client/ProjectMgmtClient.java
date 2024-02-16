package Client;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.DocumentBuilder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import java.util.Scanner;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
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
    // Method to serialize task data to XML and write it to a file
    public void writeTasksToXML(String filename) {
        try {
            XMLOutputFactory factory = XMLOutputFactory.newInstance();
            XMLStreamWriter writer = factory.createXMLStreamWriter(new FileWriter(filename));

            writer.writeStartDocument();
            writer.writeStartElement("tasks");

            for (TaskList task : pinnedTask) {
                writer.writeStartElement("task");
                writer.writeStartElement("name");
                writer.writeCharacters(task.getTaskName());
                writer.writeEndElement();
                writer.writeStartElement("description");
                writer.writeCharacters(task.getTaskDescription());
                writer.writeEndElement();
                writer.writeStartElement("completed");
                writer.writeCharacters(Boolean.toString(task.isCompleted()));
                writer.writeEndElement();
                writer.writeEndElement();
            }

            writer.writeEndElement();
            writer.writeEndDocument();

            writer.flush();
            writer.close();
        } catch (XMLStreamException | IOException e) {
            e.printStackTrace();
        }
    }
    // Method to read tasks from XML file
    public void readTasksFromXML(String filename) {
        try {
            XMLInputFactory factory = XMLInputFactory.newInstance();
            XMLStreamReader reader = factory.createXMLStreamReader(new FileReader(filename));

            // Loop through XML elements and process task data
            while (reader.hasNext()) {
                if (reader.isStartElement() && reader.getLocalName().equals("task")) {
                    String name = "";
                    String description = "";
                    boolean completed = false;

                    // Read task details from XML
                    while (reader.hasNext()) {
                        reader.next();
                        if (reader.isStartElement()) {
                            switch (reader.getLocalName()) {
                                case "name":
                                    name = reader.getElementText();
                                    break;
                                case "description":
                                    description = reader.getElementText();
                                    break;
                                case "completed":
                                    completed = Boolean.parseBoolean(reader.getElementText());
                                    break;
                            }
                        } else if (reader.isEndElement() && reader.getLocalName().equals("task")) {
                            // Create TaskList object and add it to the list
                            TaskList task = new TaskList(name, description);
                            task.setCompleted(completed);
                            pinnedTask.add(task);
                            break;
                        }
                    }
                }
            }

            reader.close();
        } catch (XMLStreamException | IOException e) {
            e.printStackTrace();
        }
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

   /* public void displayMemberTask() {
        for (TaskList newTask : pinnedTask) {
            System.out.println("Name: " + newTask.getTaskName());
            System.out.println("Description: " + newTask.getTaskDescription());
            System.out.println("Status: " + (newTask.isCompleted() ? "Complete" : "Not Completed"));
        }
    } */
   public void displayMemberTask() {
       if (pinnedTask.isEmpty()) {
           System.out.println("No tasks added yet.");
       } else {
           for (TaskList newTask : pinnedTask) {
               System.out.println("Name: " + newTask.getTaskName());
               System.out.println("Description: " + newTask.getTaskDescription());
               System.out.println("Status: " + (newTask.isCompleted() ? "Complete" : "Not Completed"));
           }
       }
   }
    public static void main(String[] args) {
        // Create a scanner object to read user input
        Scanner scanner = new Scanner(System.in);

        // Create a TaskMgmtClient object
        TaskMgmtClient taskManager = new TaskMgmtClient();

        // Prompt the user to add tasks
        System.out.println("WORKEASE (You are now adding the tasks details)");
        System.out.println("-----------------------------------------------");
        System.out.print("Task Name: ");
        String taskName = scanner.nextLine();
        System.out.print("Task Description: ");
        String taskDescription = scanner.nextLine();

        // Add the task to the task manager
        taskManager.addTask(taskName, taskDescription);

        // Write tasks to XML file in the res folder
        String xmlFilePath = "res/tasks.xml";
        taskManager.writeTasksToXML(xmlFilePath);

        // Prompt the user if they want to display task details
        System.out.print("Do you want to display the task details? (yes/no): ");
        String displayChoice = scanner.nextLine();

        // Check user's choice and display task details if requested
        if (displayChoice.equalsIgnoreCase("yes")) {
            // Read tasks from XML file
            taskManager.readTasksFromXML(xmlFilePath);

            // Display the tasks read from XML file
            System.out.println("Tasks read from XML file:");
            taskManager.displayMemberTask();
        } else {
            System.out.println("Task details will not be displayed.");
        }

        // Close the scanner
        scanner.close();
    }
}

//For project members