package ui;

import java.util.Scanner;
import java.util.List;
import dao.CropDAO;
import dao.OrderDAO;
import model.User;
import model.Crop;

public class BuyerMenu {

    Scanner sc = new Scanner(System.in);
    private User currentUser;

    public BuyerMenu(User user) {
        this.currentUser = user;
    }

    public void menu() {

        System.out.println("\n=== Buyer Menu ===");
        System.out.println("Welcome, " + currentUser.getName());

        CropDAO cropDAO = new CropDAO();
        List<Crop> crops = cropDAO.getAllCrops();   // 🔥 NEW METHOD

        // Display crops
        for (Crop c : crops) {
            System.out.println(
                    c.getCropId() + " | " +
                    c.getCropName() + " | ₹" +
                    c.getPrice() + " | Qty: " +
                    c.getQuantity()
            );
        }

        System.out.print("\nEnter Crop ID to buy: ");
        int cropId = sc.nextInt();

        System.out.print("Enter Quantity: ");
        double quantity = sc.nextDouble();

        OrderDAO orderDAO = new OrderDAO();
        orderDAO.placeOrder(currentUser.getUserId(), cropId, quantity);
    }
}