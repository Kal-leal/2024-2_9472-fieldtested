package Server;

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
import java.io.PrintWriter;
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

    // Method to add a task to a specific project
    public void addTask(String projectName, String taskName, String taskDescription, String dueDate, List<String> members) {
        if (projectName == null || projectName.isEmpty() || taskName == null || taskName.isEmpty() || taskDescription == null || taskDescription.isEmpty() || dueDate == null || dueDate.isEmpty()) {
            System.out.println("Invalid task data. Project name, task name, description, and due date are required.");
            return;
        }

        try {
            File file = new File("XMLfiles/Projects&Tasks/tasks.xml");
            if (!file.exists()) {
                createEmptyTasksXml(file);
            }

            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(file);

            Element taskElement = doc.createElement("task");
            doc.getDocumentElement().appendChild(taskElement);

            taskElement.appendChild(createElement(doc, "projectName", projectName));
            taskElement.appendChild(createElement(doc, "name", taskName));
            taskElement.appendChild(createElement(doc, "description", taskDescription));
            taskElement.appendChild(createElement(doc, "dueDate", dueDate));
            Element membersElement = doc.createElement("members");
            taskElement.appendChild(membersElement);
            for (String member : members) {
                membersElement.appendChild(createElement(doc, "member", member));
            }

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(file);
            transformer.transform(source, result);

            System.out.println("Task added successfully!");
        } catch (ParserConfigurationException | IOException | TransformerException e) {
            System.out.println("Error adding task: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error adding task: " + e.getMessage());
        }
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

    public void removeProject(String projectName) {
        if (projectName == null || projectName.isEmpty()) {
            System.out.println("Invalid project name.");
            return;
        }

        try {
            File file = new File("XMLfiles/Projects&Tasks/projects.xml");
            if (!file.exists()) {
                System.out.println("No projects found.");
                return;
            }

            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(file);

            NodeList projectNodes = doc.getElementsByTagName("project");
            for (int i = 0; i < projectNodes.getLength(); i++) {
                Element projectElement = (Element) projectNodes.item(i);
                String name = projectElement.getElementsByTagName("name").item(0).getTextContent();
                if (name.equals(projectName)) {
                    // Remove project node
                    projectElement.getParentNode().removeChild(projectElement);
                    System.out.println("Project '" + projectName + "' removed successfully.");
                    break;
                }
            }
            // Update the XML file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(file);
            transformer.transform(source, result);
        } catch (ParserConfigurationException | IOException | TransformerException | SAXException e) {
            System.out.println("Error removing project: " + e.getMessage());
        }
    }

    //Method to remove project Member: reads the xml file, removes member from list, then updates xml.
    public void removeProjectMemberServer(String projectName, String memberName) {
        if (projectName == null || projectName.isEmpty() || memberName == null || memberName.isEmpty()) {
            System.out.println("Invalid project or member name.");
            return;
        }

        try {
            File file = new File("XMLfiles/Projects&Tasks/projects.xml");
            if (!file.exists()) {
                System.out.println("No projects found.");
                return;
            }

            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(file);

            NodeList projectNodes = doc.getElementsByTagName("project");
            for (int i = 0; i < projectNodes.getLength(); i++) {
                Element projectElement = (Element) projectNodes.item(i);
                String name = projectElement.getElementsByTagName("name").item(0).getTextContent();
                if (name.equals(projectName)) {
                    // Find members element
                    Element membersElement = (Element) projectElement.getElementsByTagName("members").item(0);
                    // Find member node to remove
                    NodeList memberNodes = membersElement.getElementsByTagName("member");
                    for (int j = 0; j < memberNodes.getLength(); j++) {
                        Element memberElement = (Element) memberNodes.item(j);
                        String member = memberElement.getTextContent();
                        if (member.equals(memberName)) {
                            // Remove member node
                            membersElement.removeChild(memberElement);
                            System.out.println("Member '" + memberName + "' removed from project '" + projectName + "'.");
                            break;
                        }
                    }
                    break;
                }
            }

            // Update the XML file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(file);
            transformer.transform(source, result);
        } catch (ParserConfigurationException | IOException | TransformerException | SAXException e) {
            System.out.println("Error removing project member: " + e.getMessage());
        }
    }

    // Method to update the project name in the XML file
    public void updateProjectName(String oldName, String newName) {
        if (oldName == null || oldName.isEmpty() || newName == null || newName.isEmpty()) {
            System.out.println("Invalid project names.");
            return;
        }

        try {
            File file = new File("XMLfiles/Projects&Tasks/projects.xml");
            if (!file.exists()) {
                System.out.println("No projects found.");
                return;
            }

            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(file);

            NodeList projectNodes = doc.getElementsByTagName("project");
            for (int i = 0; i < projectNodes.getLength(); i++) {
                Element projectElement = (Element) projectNodes.item(i);
                String name = projectElement.getElementsByTagName("name").item(0).getTextContent();
                if (name.equals(oldName)) {
                    // Update project name
                    projectElement.getElementsByTagName("name").item(0).setTextContent(newName);
                    System.out.println("Project name updated successfully.");
                    break;
                }
            }

            // Write the updated XML back to the file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(file);
            transformer.transform(source, result);
        } catch (ParserConfigurationException | IOException | TransformerException | SAXException e) {
            System.out.println("Error updating project name: " + e.getMessage());
        }
    }

    // Method to update the project description in the XML file
    public void updateProjectDescription(String projectName, String newDescription) {
        if (projectName == null || projectName.isEmpty() || newDescription == null || newDescription.isEmpty()) {
            System.out.println("Invalid project name or description.");
            return;
        }

        try {
            File file = new File("XMLfiles/Projects&Tasks/projects.xml");
            if (!file.exists()) {
                System.out.println("No projects found.");
                return;
            }

            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(file);

            NodeList projectNodes = doc.getElementsByTagName("project");
            for (int i = 0; i < projectNodes.getLength(); i++) {
                Element projectElement = (Element) projectNodes.item(i);
                String name = projectElement.getElementsByTagName("name").item(0).getTextContent();
                if (name.equals(projectName)) {
                    // Update project description
                    projectElement.getElementsByTagName("description").item(0).setTextContent(newDescription);
                    System.out.println("Project description updated successfully.");
                    break;
                }
            }

            // Write the updated XML back to the file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(file);
            transformer.transform(source, result);
        } catch (ParserConfigurationException | IOException | TransformerException | SAXException e) {
            System.out.println("Error updating project description: " + e.getMessage());
        }
    }

    // Method to update the project due date in the XML file
    public void updateProjectDueDate(String projectName, String newDueDate) {
        if (projectName == null || projectName.isEmpty() || newDueDate == null || newDueDate.isEmpty()) {
            System.out.println("Invalid project name or due date.");
            return;
        }

        try {
            File file = new File("XMLfiles/Projects&Tasks/projects.xml");
            if (!file.exists()) {
                System.out.println("No projects found.");
                return;
            }

            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(file);

            NodeList projectNodes = doc.getElementsByTagName("project");
            for (int i = 0; i < projectNodes.getLength(); i++) {
                Element projectElement = (Element) projectNodes.item(i);
                String name = projectElement.getElementsByTagName("name").item(0).getTextContent();
                if (name.equals(projectName)) {
                    // Update project due date
                    projectElement.getElementsByTagName("dueDate").item(0).setTextContent(newDueDate);
                    System.out.println("Project due date updated successfully.");
                    break;
                }
            }

            // Write the updated XML back to the file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(file);
            transformer.transform(source, result);
        } catch (ParserConfigurationException | IOException | TransformerException | SAXException e) {
            System.out.println("Error updating project due date: " + e.getMessage());
        }
    }

    // Constructor
    public ProjectManager() {
        this.projects = new ArrayList<>();
    }

}
