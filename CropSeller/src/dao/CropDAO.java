package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Crop;

public class CropDAO {

    // ✅ Add Crop (Farmer side)
    public void addCrop(int farmerId, Crop crop) {

        try {
            Connection con = DBConnection.getConnection();

            String sql = "INSERT INTO crops(farmer_id, crop_name, price_per_kg, quantity_available) VALUES(?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, farmerId);
            ps.setString(2, crop.getCropName());
            ps.setDouble(3, crop.getPrice());
            ps.setDouble(4, crop.getQuantity());

            ps.executeUpdate();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ Get All Crops (Used in Buyer Dashboard)
    public List<Crop> getAllCrops() {

        List<Crop> crops = new ArrayList<>();

        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM crops";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                Crop crop = new Crop(
                        rs.getInt("crop_id"),
                        rs.getString("crop_name"),
                        rs.getDouble("price_per_kg"),
                        rs.getDouble("quantity_available")
                );

                crops.add(crop);
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return crops;
    }

    // ✅ Get Crop ID by Crop Name (Used in BuyerDashboard)
    public int getCropIdByName(String cropName) {

        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT crop_id FROM crops WHERE crop_name = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, cropName);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int cropId = rs.getInt("crop_id");
                con.close();
                return cropId;
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1; // Crop not found
    }
    // ===============================
// ✅ DELETE CROP (FARMER ONLY)
// ===============================
public void deleteCrop(int cropId, int farmerId) {

    try {
        Connection con = DBConnection.getConnection();

        String sql = "DELETE FROM crops WHERE crop_id=? AND farmer_id=?";
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, cropId);
        ps.setInt(2, farmerId);

        ps.executeUpdate();

        con.close();

    } catch (Exception e) {
        e.printStackTrace();
    }
}

    // ✅ Get Crops By Farmer (Used in FarmerDashboard)
    public List<Crop> getCropsByFarmer(int farmerId) {

        List<Crop> crops = new ArrayList<>();

        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM crops WHERE farmer_id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, farmerId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Crop crop = new Crop(
                        rs.getInt("crop_id"),
                        rs.getString("crop_name"),
                        rs.getDouble("price_per_kg"),
                        rs.getDouble("quantity_available")
                );

                crops.add(crop);
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return crops;
    }
}