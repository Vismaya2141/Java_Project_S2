package model;

public class Crop {

    private int cropId;
    private String cropName;
    private double price;
    private double quantity;

    // Constructor for loading from DB
    public Crop(int cropId, String cropName, double price, double quantity) {
        this.cropId = cropId;
        this.cropName = cropName;
        this.price = price;
        this.quantity = quantity;
    }

    // Constructor for inserting
    public Crop(String cropName, double price, double quantity) {
        this.cropName = cropName;
        this.price = price;
        this.quantity = quantity;
    }

    public int getCropId() { return cropId; }
    public String getCropName() { return cropName; }
    public double getPrice() { return price; }
    public double getQuantity() { return quantity; }
}