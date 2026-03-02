package ui;

import java.util.Scanner;
import dao.CropDAO;
import model.User;
import model.Crop;

public class FarmerMenu {

    Scanner sc = new Scanner(System.in);
    private User currentUser;

    public FarmerMenu(User user) {
        this.currentUser = user;
    }

    public void menu() {

        System.out.println("\n=== Farmer Menu ===");
        System.out.println("Welcome, " + currentUser.getName());

        System.out.print("Enter Crop Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Price per Kg: ");
        double price = sc.nextDouble();

        System.out.print("Enter Quantity: ");
        double quantity = sc.nextDouble();

        Crop crop = new Crop(name, price, quantity);

        CropDAO cropDAO = new CropDAO();
        cropDAO.addCrop(currentUser.getUserId(), crop);

        System.out.println("Crop Added Successfully!");
    }
}