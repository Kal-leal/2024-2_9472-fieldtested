package Client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class UserMgmtClient {
        private static final String SERVER_ADDRESS = "localhost";
        private static final int PORT = 8888;

        public static void main(String[] args) {
            Scanner scanner = new Scanner(System.in);

            label:
            while (true) {
                try (Socket socket = new Socket(SERVER_ADDRESS, PORT);
                     BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                     PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {

                    int choice;
                    boolean loop = true;
                    System.out.println("1. Login\n2. Create Account\n3. Exit");

                    while (loop) {
                        System.out.print(":: ");
                        choice = scanner.nextInt();
                        scanner.nextLine(); // consume newline

                        switch (choice) {
                            case 1:
                                login(writer, scanner);
                                loop = false;
                                break;

                            case 2:
                                createAccount(writer, scanner);
                                loop = false;
                                break;

                            case 3:
                                System.out.println("Exiting the program. Goodbye!");
                                System.exit(0);

                            default:
                                System.out.println("Invalid choice.");
                        }
                    }

                    String response = reader.readLine();

                    switch (response) {
                        case "LOGIN_SUCCESS":
                            System.out.println("Login successful!");
                            break label; // Added to exit the loop on successful login
                        case "LOGIN_FAILED":
                            System.out.println("Login failed. User does not exist or incorrect password.");
                            break;
                        case "USER_NOT_FOUND":
                            System.out.println("User does not exist.");
                            break;
                        case "ACCOUNT_CREATED":
                            System.out.println("Account created successfully!");
                            break;
                        case "INVALID_INPUT":
                            System.out.println("Invalid input. User already exists or invalid email format.");
                            break;
                        //case null:
                        default:
                            System.out.println("Unexpected response from server: " + response);
                            break;
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            scanner.close();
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
            String password, confirmPassword;
            System.out.print("Enter email: ");
            String email = scanner.nextLine();
            System.out.print("Enter name: ");
            String name = scanner.nextLine();
            System.out.print("Enter username: ");
            String username = scanner.nextLine();

            do {
                System.out.print("Enter password: ");
                password = scanner.nextLine();
                System.out.print("Re-enter password: ");
                confirmPassword = scanner.nextLine();

                if (confirmPassword.equals(password)) {
                    writer.println("CREATE_ACCOUNT," + email + "," + name + "," + username + "," + password);
                } else {
                    System.out.println("Password did not match. Try again.");
                }
            } while (!confirmPassword.equals(password));
        }

}