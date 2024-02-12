package Client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

/*
* errors:
* When logging in using username LOGIN_FAILED message is sent.
*
* todo: make it loop.
* todo: if username or email entered does not exist, write user does not exist message.
* todo: if username or email is already registered, write user already exists message.
* todo: when we know how to edit xml files, make it so that all users are written in the same xml file
* todo: serialize xml files into object files so that there is some form of encryption.
* todo: exception handling.
*
* */

public class UserLogin {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 8888;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_ADDRESS, PORT);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("1. Login\n2. Create Account");
            System.out.print(":: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            if (choice == 1) {
                login(writer, scanner);
            } else if (choice == 2) {
                createAccount(writer, scanner);
            } else {
                System.out.println("Invalid choice");
            }

            String response = reader.readLine();
            System.out.println(response);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static boolean login(PrintWriter writer, Scanner scanner) {
        System.out.print("Enter email or username: ");
        String emailOrUsername = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        writer.println("LOGIN," + emailOrUsername + "," + password);

        return true; 
    }

    private static void redirectToDashboard() {
        // go to the WhatToDo class dashboard
        WhatToDo.showDashboard();
    }

    private static void createAccount(PrintWriter writer, Scanner scanner) {
        String confirmPassword;
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        do {
            System.out.print("Re-enter password: ");
            confirmPassword = scanner.nextLine();

            if (confirmPassword.equals(password)){
                writer.println("CREATE_ACCOUNT," + email + "," + name + "," + password + "," + username);
            } else {
                System.out.println("Password did not match. Try again.");
            }
        } while (!confirmPassword.equals(password));
    }
}
