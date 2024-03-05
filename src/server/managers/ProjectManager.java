package server.managers;

import server.model.Model;
import server.model.Project;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;

public class ProjectManager {
    private List<Project> projects;


    public static void handleProject(PrintWriter writer, String credentials) {

        String[] parts = credentials.split(",", 2); // Limit split to 2 parts to handle cases where the description might contain commas
        System.out.println("Parts after split: " + Arrays.toString(parts));
        if (parts.length >= 2) {
            String[] projectDetails = parts[1].split(",", -1); // Split without limiting the number of resulting tokens
            if (projectDetails.length >= 6) { // At least 6 fields are expected: name, description, member1, member2, member3, member4
                int lastIndex = projectDetails.length - 1;
                String dueDate = projectDetails[lastIndex]; // Last element is the due date
                String description = projectDetails[1];
                String[] members = Arrays.copyOfRange(projectDetails, 2, lastIndex); // Members are from index 2 to lastIndex-1
                System.out.println("Members list: " + Arrays.toString(members));
                ProjectManager projectManager = new ProjectManager();
                String filePath = "XMLfiles/Projects&Tasks/projects.xml";
                projectManager.addProject(parts[0], description, dueDate, Arrays.asList(members), new File(filePath));
                writer.println("SUCCESS");
            } else {
                System.out.println("Invalid number of project details: " + projectDetails.length);
                writer.println("ERROR: Invalid project details format");
            }
        } else {
            writer.println("ERROR: Missing project details");
            System.out.println("Invalid request format: " + credentials);
            writer.println("ERROR: Missing project details");
            writer.println("ERROR: Invalid request");
        }
    }

    // Method to add a project
    public void addProject(String name, String description, String dueDate, List<String> members, File filepath) {
        if (name == null || name.isEmpty() || description == null || description.isEmpty() || dueDate == null || dueDate.isEmpty()) {
            System.out.println("Invalid project data. Name, description, and due date are required.");
            return;
        }

        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc;
            File file = new File(String.valueOf(filepath));
            if (file.exists()) {
                // If file exists, parse it to use existing data
                doc = dBuilder.parse(file);
            } else {
                // If file doesn't exist, create a new document
                doc = dBuilder.newDocument();
                Element rootElement = doc.createElement("projects");
                doc.appendChild(rootElement);
            }

            // Create project element
            Element projectElement = doc.createElement("project");
            doc.getDocumentElement().appendChild(projectElement);

            // Create and append child elements for project details
            appendChildElement(doc, projectElement, "name", name);
            appendChildElement(doc, projectElement, "description", description);
            appendChildElement(doc, projectElement, "dueDate", dueDate);

            // Create members element and append member elements
            Element membersElement = doc.createElement("members");
            for (String member : members) {
                appendChildElement(doc, membersElement, "member", member);
            }
            projectElement.appendChild(membersElement);

            // Write the updated XML back to the file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(file);
            transformer.transform(source, result);

            System.out.println("Project added successfully!");
        } catch (ParserConfigurationException | IOException | TransformerException | SAXException e) {
            System.out.println("Error adding project: " + e.getMessage());
        }
    }

    // Helper method to create and append child elements to a parent element
    private void appendChildElement(Document doc, Element parentElement, String tagName, String textContent) {
        Element childElement = doc.createElement(tagName);
        childElement.appendChild(doc.createTextNode(textContent));
        parentElement.appendChild(childElement);
    }

    public static void handleDeletion(PrintWriter writer, String deletionInfo) {
        try {
            System.out.println(deletionInfo);
            String[] parts = deletionInfo.trim().split(",");
            // Check if there are exactly two parts
            if (parts.length != 2) {
                writer.println("Invalid deletion format: " + deletionInfo);
                System.out.println(deletionInfo);
                return;
            }
            String projectName = parts[0];
            String deletionCriterion = parts[1];

            if (deletionCriterion.equalsIgnoreCase("project")) {
                boolean deletionSuccessful = deleteInfo(projectName);
                if (deletionSuccessful) {
                    System.out.println("Deleted" + projectName);
                    writer.println("Deletion successful for project: " + projectName);
                } else {
                    System.out.println("Failed" + projectName);
                    writer.println("Failed to delete project: " + projectName);
                }
            } else if (deletionCriterion.equalsIgnoreCase("duedate")) {
                // Note: Assuming new due date is provided as the third part
                if (parts.length < 3) {
                    writer.println("Invalid deletion format: " + deletionInfo);
                    System.out.println(deletionInfo);
                    return;
                }
                String newDueDate = parts[2];
                updateDueDate(projectName, newDueDate);
                System.out.println("Due date updated successfully for task: " + projectName);
                writer.println("Due date updated successfully for task: " + projectName);
            } else {
                writer.println("Invalid deletion criterion: " + deletionCriterion);
                System.out.println("Invalid deletion criterion: " + deletionCriterion);
            }
        } catch (Exception e) {
            System.err.println("Error handling deletion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static boolean deleteInfo(String projectName) {
        try {
            File xmlFile = new File("XMLfiles/Projects&Tasks/projects.xml");
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xmlFile);
            Element root = doc.getDocumentElement();
            NodeList projectList = root.getElementsByTagName("project");

            System.out.println("Total projects: " + projectList.getLength());

            for (int i = 0; i < projectList.getLength(); i++) {
                Element project = (Element) projectList.item(i);
                String name = project.getElementsByTagName("name").item(0).getTextContent();
                System.out.println("Found project: " + name);
                if (name.equals(projectName)) {
                    // Found the project to delete, remove it
                    root.removeChild(project);
                    System.out.println("Project deleted: " + projectName);
                    // Write the updated XML back to the file
                    TransformerFactory transformerFactory = TransformerFactory.newInstance();
                    Transformer transformer = transformerFactory.newTransformer();
                    transformer.setOutputProperty(OutputKeys.INDENT, "yes");
                    DOMSource source = new DOMSource(doc);
                    StreamResult result = new StreamResult(xmlFile);
                    transformer.transform(source, result);
                    System.out.println("XML file updated.");
                    return true;
                }
            }
            System.out.println("Entry deleted successfully.");
        } catch (ParserConfigurationException e) {
            System.err.println("Parser configuration error: " + e.getMessage());
            e.printStackTrace();
        } catch (SAXException e) {
            System.err.println("Error parsing XML document: " + e.getMessage());
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println("Error reading XML file: " + e.getMessage());
            e.printStackTrace();
        } catch (TransformerException e) {
            System.err.println("Error transforming XML document: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    public static void updateDueDate(String taskName, String newDueDate) {
        try {
            // Load the XML file from another folder
            File xmlFile = new File("XMLfiles/Projects&Tasks/tasks.xml");
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xmlFile);

            // Get the root element
            Element root = doc.getDocumentElement();

            // Get the list of task nodes
            NodeList taskList = root.getElementsByTagName("task");

            // Iterate over task nodes to find the one with the matching task name
            for (int i = 0; i < taskList.getLength(); i++) {
                Element task = (Element) taskList.item(i);
                String name = task.getElementsByTagName("name").item(0).getTextContent();
                if (name.equals(taskName)) {
                    // Found the task, update its due date
                    Element dueDateElement = (Element) task.getElementsByTagName("dueDate").item(0);
                    dueDateElement.setTextContent(newDueDate);
                    break;
                }
            }

            // Write the updated XML back to the file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(xmlFile);
            transformer.transform(source, result);

            System.out.println("Due date updated successfully.");
        } catch (ParserConfigurationException | SAXException | IOException | TransformerException e) {
            e.printStackTrace();
        }
    }
    // Method to send parsed projects over socket
    public void sendProjectsOverSocket(List<Model.Project> projects) {
        try (ServerSocket serverSocket = new ServerSocket(8888);
             Socket socket = serverSocket.accept();
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())) {

            // Serialize the list of projects
            out.writeObject(projects);
            out.flush();

            System.out.println("Projects sent successfully.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    // Method to parse XML and retrieve projects
    public List<Model.Project> parseProjectsFromXML() {
        return parseProjectsFromXML(new File("XMLfiles/Projects&Tasks/tasks.xml"));
    }
    public List<Model.Project> parseProjectsFromXML(File xmlFile) {
        List<Model.Project> projects = new ArrayList<>();
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xmlFile);

            doc.getDocumentElement().normalize();

            NodeList projectList = doc.getElementsByTagName("project");

            for (int i = 0; i < projectList.getLength(); i++) {
                Element projectElement = (Element) projectList.item(i);
                String name = projectElement.getElementsByTagName("name").item(0).getTextContent();
                String description = projectElement.getElementsByTagName("description").item(0).getTextContent();
                String dueDate = projectElement.getElementsByTagName("dueDate").item(0).getTextContent();
                NodeList memberNodes = projectElement.getElementsByTagName("member");
                List<String> members = new ArrayList<>();
                for (int j = 0; j < memberNodes.getLength(); j++) {
                    Element memberElement = (Element) memberNodes.item(j);
                    members.add(memberElement.getTextContent());
                }
                Model.Project project = new Model.Project(name, description, dueDate, members);
                projects.add(project);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return projects;
    }

    /*
    *
    * The methods below are unused and can't be reused. Will uncomment if used.
    private void createEmptyProjectsXml(File file) throws IOException {
        file.createNewFile();
        System.out.println("projects.xml created successfully.");
    }

    private int getNextProjectId(File file) throws Exception {
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        Document doc = dBuilder.parse(file);

        int maxId = 0;
        for (int i = 0; i < doc.getDocumentElement().getElementsByTagName("project").getLength(); i++) {
            Element projectElement = (Element) doc.getDocumentElement().getElementsByTagName("project").item(i);
            int id = Integer.parseInt(projectElement.getAttribute("id"));
            maxId = Math.max(maxId, id);
        }
        return maxId + 1;
    }


    // Method to retrieve all projects with necessary details
    public List<Project> getAllProjects() {
        List<Project> projects = new ArrayList<>();
        try {
            File file = new File("XMLfiles/Projects&Tasks/projects.xml");
            if (!file.exists()) {
                System.out.println("No projects found.");
                return projects;
            }

            // Parse projects.xml file
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(file);
            doc.getDocumentElement().normalize();

            // Extract project details
            NodeList projectNodes = doc.getElementsByTagName("project");
            for (int i = 0; i < projectNodes.getLength(); i++) {
                Element projectElement = (Element) projectNodes.item(i);
                String name = projectElement.getElementsByTagName("name").item(0).getTextContent();
                String description = projectElement.getElementsByTagName("description").item(0).getTextContent();
                String dueDate = projectElement.getElementsByTagName("dueDate").item(0).getTextContent();
                List<String> members = new ArrayList<>();
                NodeList memberNodes = projectElement.getElementsByTagName("member");
                for (int j = 0; j < memberNodes.getLength(); j++) {
                    members.add(memberNodes.item(j).getTextContent());
                }
                Project project = new Project(name, description, dueDate, members);
                projects.add(project);
            }

            // Sort projects by due date
            Collections.sort(projects, Comparator.comparing(Project::getDueDate));

        } catch (Exception e) {
            System.out.println("Error retrieving projects: " + e.getMessage());
        }
        return projects;
    }



    private Element createElement(Document doc, String tagName, String textContent) {
        Element element = doc.createElement(tagName);
        element.appendChild(doc.createTextNode(textContent));
        return element;
    }

    private void createEmptyTasksXml(File file) throws IOException {
        file.createNewFile();
        System.out.println("tasks.xml created successfully.");
    }
     */

    // Constructor
    public ProjectManager() {
        this.projects = new ArrayList<>();
    }

}
