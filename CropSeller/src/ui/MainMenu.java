package ui;

import java.util.Scanner;
import dao.UserDAO;
import model.User;

public class MainMenu {

    private Scanner sc = new Scanner(System.in);
    private UserDAO userDAO = new UserDAO();

    public void start() {

        while (true) {
            System.out.println("\n=== CropSeller ===");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose: ");

            int choice = sc.nextInt();
            sc.nextLine(); // clear buffer

            switch (choice) {

                case 1:
                    register();
                    break;

                case 2:
                    login();
                    break;

                case 3:
                    System.out.println("Thank you for using CropSeller!");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private void register() {

        System.out.print("Name: ");
        String name = sc.nextLine();

        System.out.print("Email: ");          // ✅ Added
        String email = sc.nextLine();

        System.out.print("Role (Farmer/Buyer): ");
        String role = sc.nextLine();

        System.out.print("Phone: ");
        String phone = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();

        User user = new User(name, email, role, phone, password);  // ✅ fixed

        if (userDAO.register(user)) {
            System.out.println("Registered Successfully!");
        } else {
            System.out.println("Registration Failed!");
        }
    }

    private void login() {

        System.out.print("Email: ");          // ✅ changed from Phone
        String email = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();

        User user = userDAO.login(email, password);   // ✅ email login

        if (user == null) {
            System.out.println("Invalid credentials!");
        } 
        else if (user.getRole().equalsIgnoreCase("Farmer")) {
            new FarmerMenu(user).menu();
        } 
        else {
            new BuyerMenu(user).menu();
        }
    }
}