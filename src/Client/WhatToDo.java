package Client;
import java.util.Scanner;
/*
 * Acts as the dashboard. This is where users will be directed once they have successfully
 * logged in to the system. This is where they will be prompted what they will be doing. 
 * 
 */
public class WhatToDo {
    public static void showDashboard() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to the Project Management Tool!");
        System.out.println("What would you like to do?");
        System.out.println("1. Create Project");
        System.out.println("2. View Projects");
        System.out.println("3. Update Project");
        System.out.println("4. Delete Project");
        System.out.println("5. Exit");

        System.out.print("Enter your choice: ");
        int choice = scanner.nextInt();

        // Process user choice
        switch (choice) {
            case 1:
                //createProject();
                break;
            case 2:
                //viewProjects();
                break;
            case 3:
                //updateProject();
                break;
            case 4:
                //deleteProject();
                break;
            case 5:
                System.out.println("Exiting the program.");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }

        // Close the scanner
        scanner.close();
    }   
}
