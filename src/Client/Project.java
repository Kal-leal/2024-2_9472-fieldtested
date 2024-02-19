package Client;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This class represents
 */
public class Project {
    private final String projectName;
    private final List<Member> projectMembers;
    private final Map<Member, List<TaskMgmt>> projectTask;

    public Project(String projName) {
        projectName = projName;
        projectMembers = new ArrayList<>();
        projectTask = new HashMap<>();
    }
     public String getProjectName() {
        return projectName;
     }

    public void addMembers(String memberEmail) {
        Member projMember = new Member(memberEmail);
        projectMembers.add(projMember);
        projectTask.put(projMember, new ArrayList<>());
    }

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

    public List<Member> getProjectMembers() {
        return projectMembers;
    }

    public Map<Member, List<TaskMgmt>> getProjectTask() {
        return projectTask;
    }
}