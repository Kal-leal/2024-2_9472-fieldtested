package Server;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.File;
import java.util.*;
public class TaskManager {
    // Method to get all tasks sorted by due date
    public void getAllTasks() {
        try {
            File file = new File("res/tasks.xml");
            if (!file.exists()) {
                System.out.println("No tasks found.");
                return;
            }

            // Parse tasks.xml file
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(file);
            doc.getDocumentElement().normalize();

            // Create list to store task details
            List<Task> tasks = new ArrayList<>();

            // Extract task details
            NodeList taskNodes = doc.getElementsByTagName("task");
            for (int i = 0; i < taskNodes.getLength(); i++) {
                Element taskElement = (Element) taskNodes.item(i);
                String name = taskElement.getElementsByTagName("name").item(0).getTextContent();
                String description = taskElement.getElementsByTagName("description").item(0).getTextContent();
                String dueDate = taskElement.getElementsByTagName("dueDate").item(0).getTextContent();
                String projectName = taskElement.getElementsByTagName("projectName").item(0).getTextContent();
                List<String> members = new ArrayList<>();
                NodeList memberNodes = taskElement.getElementsByTagName("member");
                for (int j = 0; j < memberNodes.getLength(); j++) {
                    members.add(memberNodes.item(j).getTextContent());
                }
                Task task = new Task(name, description, dueDate, projectName, members);
                tasks.add(task);
            }

            // Sort tasks by due date
            Collections.sort(tasks, Comparator.comparing(Task::getDueDate));

            // Display sorted tasks
            System.out.println("All Tasks:");
            for (Task task : tasks) {
                System.out.println("Name: " + task.getName() + ", Due Date: " + task.getDueDate() + ", Project: " + task.getProjectName());
            }
        } catch (Exception e) {
            System.out.println("Error retrieving tasks: " + e.getMessage());
        }
    }

}
