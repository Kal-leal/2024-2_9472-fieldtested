package server.managers;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class TaskManager {


    // Method to get all tasks sorted by due date
    /*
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
     */

    // New method for the mvc, using the UI in adding tasks for members
    public void addTask(String name, String description, String dueDate, String projectName, List<String> members) {
        try {
            File file = new File("XMLfiles/Projects&Tasks/tasks.xml");
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc;
            if (file.exists()) {
                doc = dBuilder.parse(file);
                doc.getDocumentElement().normalize();
            } else {
                doc = dBuilder.newDocument();
                Element rootElement = doc.createElement("tasks");
                doc.appendChild(rootElement);
            }

            Element taskElement = doc.createElement("task");

            Element nameElement = doc.createElement("name");
            nameElement.appendChild(doc.createTextNode(name));
            taskElement.appendChild(nameElement);

            Element descriptionElement = doc.createElement("description");
            descriptionElement.appendChild(doc.createTextNode(description));
            taskElement.appendChild(descriptionElement);

            Element dueDateElement = doc.createElement("dueDate");
            dueDateElement.appendChild(doc.createTextNode(dueDate));
            taskElement.appendChild(dueDateElement);

            Element projectNameElement = doc.createElement("projectName");
            projectNameElement.appendChild(doc.createTextNode(projectName));
            taskElement.appendChild(projectNameElement);

            for (String member : members) {
                Element memberElement = doc.createElement("member");
                memberElement.appendChild(doc.createTextNode(member));
                taskElement.appendChild(memberElement);
            }

            Node root = doc.getDocumentElement();
            root.appendChild(taskElement);

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(new FileWriter(file));
            transformer.transform(source, result);

            System.out.println("Task added successfully.");

        } catch (ParserConfigurationException | SAXException | IOException e) {
            System.out.println("Error adding task: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

