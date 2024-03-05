package server.model;

import java.util.ArrayList;
import java.util.List;
public class Model {
    public static class Task {
        private String name;
        private String description;
        private String dueDate;
        private String projectName;
        private List<String> members;

        // Constructor
        public Task(String name, String description, String dueDate, String projectName, List<String> members) {
            this.name = name;
            this.description = description;
            this.dueDate = dueDate;
            this.projectName = projectName;
            this.members = members != null ? new ArrayList<>(members) : new ArrayList<>();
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
            this.members = members != null ? new ArrayList<>(members) : new ArrayList<>();
        }
    }

    // Inner class representing Project
    public static class Project {
        private String name;
        private String description;
        private String dueDate;
        private List<String> members;
        private List<Task> tasks;

        // Constructor
        public Project(String name, String description, String dueDate, List<String> members) {
            this.name = name;
            this.description = description;
            this.dueDate = dueDate;
            this.members = members != null ? new ArrayList<>(members) : new ArrayList<>();
            this.tasks = new ArrayList<>();
        }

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

        // Getter and setter methods for members
        public List<String> getMembers() {
            return members;
        }

        public void setMembers(List<String> members) {
            this.members = members != null ? new ArrayList<>(members) : new ArrayList<>();
        }

        // Method to add a member to the project
        public void addMember(String member) {
            members.add(member);
        }

        // Method to remove a member from the project
        public void removeMember(String member) {
            members.remove(member);
        }

        // Method to clear all members from the project
        public void clearMembers() {
            members.clear();
        }

        // Getter for tasks
        public List<Task> getTasks() {
            return tasks;
        }
    }

    public static class UserData {
        private String email;
        private String name;
        private String username;
        private String password;

        // Constructor
        public UserData(String email, String name, String username, String password) {
            this.email = email;
            this.name = name;
            this.username = username;
            this.password = password;
        }

        // Getter and setter methods
        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

}
