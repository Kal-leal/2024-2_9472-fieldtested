package Client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class UserLogin {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 8888;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_ADDRESS, PORT);
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
                Scanner scanner = new Scanner(System.in)) {

            System.out.println("1. Login\n2. Create Account");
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

    private static void login(PrintWriter writer, Scanner scanner) {
        System.out.println("Enter email or username:");
        String emailOrUsername = scanner.nextLine();
        System.out.println("Enter password:");
        String password = scanner.nextLine();

        writer.println("LOGIN," + emailOrUsername + "," + password);
    }

    private static void createAccount(PrintWriter writer, Scanner scanner) {
        System.out.println("Enter email:");
        String email = scanner.nextLine();
        System.out.println("Enter name");
        String name = scanner.nextLine();
        System.out.println("Enter username:");
        String username = scanner.nextLine();
        System.out.println("Enter password:");
        String password = scanner.nextLine();

        writer.println("CREATE_ACCOUNT," + email + "," + name + "," + password + "," + username);
    }
}
