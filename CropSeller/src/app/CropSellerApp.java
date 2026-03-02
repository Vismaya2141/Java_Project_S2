package app;

import ui.LoginForm;

public class CropSellerApp {

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}