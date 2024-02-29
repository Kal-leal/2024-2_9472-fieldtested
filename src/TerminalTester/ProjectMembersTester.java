package TerminalTester;

/**
 * The Member class represents the members information
 * that will retrieve in adding of member in creation of project.
 */
public class ProjectMembersTester {
    // private attributes
    private String memEmail;

    /**
     * Constructor
     *
     * @param mEmail The parameter will store the member email to a string
     */
    public ProjectMembersTester(String mEmail) {
        memEmail = mEmail;
    }

    /**
     * Setter/Mutator of Member class
     *
     * @param inputEmail The parameter takes the user input as string
     */
    public void setMemEmail(String inputEmail) {
        memEmail = inputEmail;
    }

    /**
     * Getter/Accessor
     *
     * @return The email of the member
     */
    public String getMemEmail() {
        return memEmail;
    }
}