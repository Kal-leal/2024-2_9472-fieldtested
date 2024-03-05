package server.model;

import java.util.List;

public class Task {
    private String name;
    private String description;
    private String dueDate;
    private String projectName; // New field to store the project name
    private List<String> members; // New field to store the list of members

    // Constructor
    public Task(String name, String description, String dueDate, String projectName, List<String> members) {
        this.name = name;
        this.description = description;
        this.dueDate = dueDate;
        this.projectName = projectName;
        this.members = members;
    }

    // Getter and setter methods
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public List<String> getMembers() {
        return members;
    }

    public void setMembers(List<String> members) {
        this.members = members;
    }
}
