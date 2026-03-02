package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    // ✅ 1. Get All Order Details
    public List<Object[]> getFullOrderDetails() {

        List<Object[]> list = new ArrayList<>();

        try {
            Connection con = DBConnection.getConnection();

            String sql = """
                SELECT 
                    o.order_id,
                    buyer.name AS buyer_name,
                    c.crop_name,
                    farmer.name AS farmer_name,
                    oi.quantity,
                    oi.price,
                    o.total_amount,
                    t.payment_status,
                    t.delivery_status
                FROM orders o
                JOIN users buyer ON o.buyer_id = buyer.user_id
                JOIN order_items oi ON o.order_id = oi.order_id
                JOIN crops c ON oi.crop_id = c.crop_id
                JOIN users farmer ON c.farmer_id = farmer.user_id
                JOIN transactions t ON o.order_id = t.order_id
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Object[] row = {
                    rs.getInt("order_id"),
                    rs.getString("buyer_name"),
                    rs.getString("crop_name"),
                    rs.getString("farmer_name"),
                    rs.getDouble("quantity"),
                    rs.getDouble("price"),
                    rs.getDouble("total_amount"),
                    rs.getString("payment_status"),
                    rs.getString("delivery_status")
                };

                list.add(row);
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ✅ 2. Delete Order
    public void deleteOrder(int orderId) {

        try {
            Connection con = DBConnection.getConnection();
            con.setAutoCommit(false);

            PreparedStatement ps1 = con.prepareStatement(
                    "DELETE FROM transactions WHERE order_id=?");
            ps1.setInt(1, orderId);
            ps1.executeUpdate();

            PreparedStatement ps2 = con.prepareStatement(
                    "DELETE FROM order_items WHERE order_id=?");
            ps2.setInt(1, orderId);
            ps2.executeUpdate();

            PreparedStatement ps3 = con.prepareStatement(
                    "DELETE FROM orders WHERE order_id=?");
            ps3.setInt(1, orderId);
            ps3.executeUpdate();

            con.commit();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ 3. Update Payment & Delivery Status
    public void updateOrderStatus(int orderId, String payment, String delivery) {

        try {
            Connection con = DBConnection.getConnection();

            String sql = """
                UPDATE transactions
                SET payment_status = ?, delivery_status = ?
                WHERE order_id = ?
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, payment);
            ps.setString(2, delivery);
            ps.setInt(3, orderId);

            ps.executeUpdate();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}