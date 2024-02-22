package Client;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * This class represents the operation that can be done
 * in the creation of project.
 */
public class Project {
    // Private attributes
    private String projectName;
    private String projectInformation;
    private LocalDate projectSubmissionDate;
    private final List<Member> projectMembers;
    private final Map<Member, List<TaskMgmt>> projectTask;

    /**
     * Constructor for the project class
     * @param projName The string name for the project
     */
    public Project(String projName, String projectInfo, LocalDate projectSub) {
        projectName = projName;
        projectInformation = projectInfo;
        projectSubmissionDate = projectSub;
        projectMembers = new ArrayList<>();
        projectTask = new HashMap<>();
    }

    /**
     * The function of this method is to add member to the project
     * @param addMemEmail The email of the member.
     */
    public void addMembers(String addMemEmail) {
        Member projMember = new Member(addMemEmail);
        projectMembers.add(projMember);
        projectTask.put(projMember, new ArrayList<>());
    }

    /**
     * The function of this method is to remove a member to the project using their email
     * @param removeMemEmail The email of the member to be removed.
     * @return True if search email to be removed match, otherwise false.
     */
    public boolean removeMember(String removeMemEmail) {
        Iterator<Member> memberIterator = projectMembers.iterator();
        while (memberIterator.hasNext()) {
            Member remMem = memberIterator.next();
            if (remMem.getMemEmail().equals(removeMemEmail)) {
                memberIterator.remove();
                projectTask.remove(remMem);
                return true;
            }
        }
        return false;
    }

    /**
     * The function of this method is to assign task to every member that has being added to the project.
     * @param member_email The email of the member.
     * @param task_title The title of task.
     * @param task_description The description of the task.
     * @param task_deadline The deadline of completion.
     * @param task_priority The level of task based on due dates.
     */
    public void assignedTask(String member_email, String task_title, String task_description, LocalDate task_deadline, int task_priority) {
        Member newMember = null;
        for (Member members : projectMembers) {
            if (members.getMemEmail().equals(member_email)) {
                newMember = members;
                break;
            }
        }

        if (newMember == null) {
            System.out.println("member with email " + member_email + "do not exist.");
            return;
        }

        List<TaskMgmt> memberSetTask = projectTask.get(newMember);
        memberSetTask.add(new TaskMgmt(task_title, task_description, task_deadline, task_priority));
    }

    /**
     * Accessor/Getter
     * @return The name of the project.
     */
    public String getProjectName() {
        return projectName;
    }

    /**
     * Accessor/Getter
     * @return The description of the project.
     */
    public String getProjectInformation() {return projectInformation;}

    /**
     * Accessor/Getter
     * @return The date was set in the project.
     */
    public LocalDate getProjectSubmissionDate() {return projectSubmissionDate;}

    /**
     * Accessor
     * @return The list of project members in assigning of task.
     */
    public List<Member> getProjectMembers() {
        return projectMembers;
    }

    /**
     * Accessor
     * @return The list of task to every member in the project management
     */
    public Map<Member, List<TaskMgmt>> getProjectTask() {
        return projectTask;
    }

    /**
     * Mutator/Setter
     * @param projName Set the name of the project.
     */
    public void setProjectName(String projName) {this.projectName = projName;}

    /**
     * Mutator/Getter
     * @param projInfo Set the description of the project.
     */
    public void setProjectInformation(String projInfo) {projectInformation = projInfo;}

    /**
     * Mutator/Setter
     * @param projectSubmissionDate Set the due date of the project.
     */
    public void setProjectSubmissionDate(LocalDate projectSubmissionDate) {this.projectSubmissionDate = projectSubmissionDate;}
}