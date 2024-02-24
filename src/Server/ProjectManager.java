package Server;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;
import java.util.Scanner;

import Client.Project;
import org.w3c.dom.*;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;
public class ProjectManager {
    private List<Project> projects;


    public static void handleProject(Socket clientSocket) {
        try (
                BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true);
        ) {
            String request = reader.readLine();
            if (request != null && request.startsWith("CREATE_PROJECT ")) {
                String[] parts = request.split(",", 2); // Limit split to 2 parts to handle cases where the description might contain spaces
                if (parts.length >= 2) {
                    String[] projectDetails = parts[1].split(",", -1); // Split without limiting the number of resulting tokens
                    if (projectDetails.length == 7) { // Assuming 7 fields: name, description, member1, member2, member3, member4, dueDate
                        List<String> members = Arrays.asList(projectDetails[2], projectDetails[3], projectDetails[4], projectDetails[5]);
                        ProjectManager projectManager = new ProjectManager();
                        projectManager.addProject(projectDetails[0], projectDetails[1], projectDetails[6], members);
                        writer.println("SUCCESS");
                    } else {
                        writer.println("ERROR: Invalid project details format");
                    }
                } else {
                    writer.println("ERROR: Missing project details");
                }
            } else {
                writer.println("ERROR: Invalid request");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    // Method to add a project
    public void addProject(String name, String description, String dueDate, List<String> members) {
        if (name == null || name.isEmpty() || description == null || description.isEmpty() || dueDate == null || dueDate.isEmpty()) {
            System.out.println("Invalid project data. Name, description, and due date are required.");
            return;
        }

        try {
            File file = new File("res/projects.xml");
            if (!file.exists()) {
                createEmptyProjectsXml(file);
            }

            int nextId = getNextProjectId(file);

            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(file);

            Element projectElement = doc.createElement("project");
            projectElement.setAttribute("id", Integer.toString(nextId));
            doc.getDocumentElement().appendChild(projectElement);

            projectElement.appendChild(createElement(doc, "name", name));
            projectElement.appendChild(createElement(doc, "description", description));
            projectElement.appendChild(createElement(doc, "dueDate", dueDate));
            Element membersElement = doc.createElement("members");
            projectElement.appendChild(membersElement);
            for (String member : members) {
                membersElement.appendChild(createElement(doc, "member", member));
            }

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(file);
            transformer.transform(source, result);

            System.out.println("Project added successfully!");
        } catch (ParserConfigurationException | IOException e) {
            System.out.println("Error configuring XML parser or file I/O: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error adding project: " + e.getMessage());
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
    /*
    // Method to retrieve all projects with necessary details (Name, Due Date)
    public void getAllProjects() {
        try {
            File file = new File("res/projects.xml");
            if (!file.exists()) {
                System.out.println("No projects found.");
                return;
            }

            // Parse projects.xml file
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(file);
            doc.getDocumentElement().normalize();

            // Create list to store project details
            List<Project> projects = new ArrayList<>();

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

            // Display sorted projects
            System.out.println("All Projects:");
            for (Project project : projects) {
                System.out.println("Name: " + project.getName() + ", Due Date: " + project.getDueDate());
            }
        } catch (Exception e) {
            System.out.println("Error retrieving projects: " + e.getMessage());
        }
    }
    */
    // Method to add a task to a specific project
    public void addTask(String projectName, String taskName, String taskDescription, String dueDate, List<String> members) {
        if (projectName == null || projectName.isEmpty() || taskName == null || taskName.isEmpty() || taskDescription == null || taskDescription.isEmpty() || dueDate == null || dueDate.isEmpty()) {
            System.out.println("Invalid task data. Project name, task name, description, and due date are required.");
            return;
        }

        try {
            File file = new File("res/tasks.xml");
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

    //Method to remove project. The method uses the project id attribute to determine what project to be removed.
    public void removeProject(String projectName) {
        if (projectName == null || projectName.isEmpty()) {
            System.out.println("Invalid project name.");
            return;
        }

        try {
            File file = new File("res/projects.xml");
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
    public void removeProjectMemberServer (String projectName, String memberName) {
        if (projectName == null || projectName.isEmpty() || memberName == null || memberName.isEmpty()) {
            System.out.println("Invalid project or member name.");
            return;
        }

        try {
            File file = new File("res/projects.xml");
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
            File file = new File("res/projects.xml");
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
            File file = new File("res/projects.xml");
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
            File file = new File("res/projects.xml");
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

    // Getter method for projects
    public List<Project> getProjects() {
        return projects;
    }


}
