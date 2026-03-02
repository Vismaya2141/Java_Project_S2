package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public String placeOrder(int buyerId, int cropId, double quantity) {

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // 1️⃣ Get crop details
            String cropQuery =
                    "SELECT price_per_kg, quantity_available FROM crops WHERE crop_id=?";
            PreparedStatement psCrop = con.prepareStatement(cropQuery);
            psCrop.setInt(1, cropId);
            ResultSet rs = psCrop.executeQuery();

            if (!rs.next()) {
                con.rollback();
                return "Crop not found!";
            }

            double pricePerKg = rs.getDouble("price_per_kg");
            double availableQty = rs.getDouble("quantity_available");

            // 🔥 STOCK VALIDATION
            if (quantity > availableQty) {
                con.rollback();
                return "Only " + availableQty + " Kg available in stock!";
            }

            if (quantity <= 0) {
                con.rollback();
                return "Quantity must be greater than 0!";
            }

            double totalAmount = pricePerKg * quantity;

            // 2️⃣ Insert into orders
            String orderSql =
                    "INSERT INTO orders(buyer_id, total_amount) VALUES(?, ?)";
            PreparedStatement psOrder =
                    con.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
            psOrder.setInt(1, buyerId);
            psOrder.setDouble(2, totalAmount);
            psOrder.executeUpdate();

            ResultSet orderKeys = psOrder.getGeneratedKeys();
            orderKeys.next();
            int orderId = orderKeys.getInt(1);

            // 3️⃣ Insert into order_items
            String itemSql =
                    "INSERT INTO order_items(order_id, crop_id, quantity, price) VALUES(?,?,?,?)";
            PreparedStatement psItem = con.prepareStatement(itemSql);
            psItem.setInt(1, orderId);
            psItem.setInt(2, cropId);
            psItem.setDouble(3, quantity);
            psItem.setDouble(4, pricePerKg);
            psItem.executeUpdate();

            // 4️⃣ Reduce stock
            String updateSql =
                    "UPDATE crops SET quantity_available = quantity_available - ? WHERE crop_id=?";
            PreparedStatement psUpdate = con.prepareStatement(updateSql);
            psUpdate.setDouble(1, quantity);
            psUpdate.setInt(2, cropId);
            psUpdate.executeUpdate();

            // 5️⃣ Insert transaction
            String transSql =
                    "INSERT INTO transactions(order_id, payment_status, delivery_status) VALUES(?, 'Paid', 'In Transit')";
            PreparedStatement psTrans = con.prepareStatement(transSql);
            psTrans.setInt(1, orderId);
            psTrans.executeUpdate();

            con.commit();
            return "SUCCESS";

        } catch (Exception e) {

            try {
                if (con != null) con.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            e.printStackTrace();
            return "Error placing order!";

        } finally {
            try {
                if (con != null) con.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public List<Object[]> getOrdersByBuyer(int buyerId) {

        List<Object[]> list = new ArrayList<>();

        try {
            Connection con = DBConnection.getConnection();

            String sql = """
                SELECT o.order_id,
                       c.crop_name,
                       oi.quantity,
                       o.total_amount,
                       t.payment_status,
                       t.delivery_status
                FROM orders o
                JOIN order_items oi ON o.order_id = oi.order_id
                JOIN crops c ON oi.crop_id = c.crop_id
                JOIN transactions t ON o.order_id = t.order_id
                WHERE o.buyer_id = ?
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, buyerId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Object[] row = {
                        rs.getInt("order_id"),
                        rs.getString("crop_name"),
                        rs.getDouble("quantity"),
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

    public void cancelOrder(int orderId, int buyerId) {

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // 🔒 Verify ownership
            String checkSql = """
                SELECT oi.crop_id, oi.quantity
                FROM orders o
                JOIN order_items oi ON o.order_id = oi.order_id
                WHERE o.order_id=? AND o.buyer_id=?
            """;

            PreparedStatement psCheck = con.prepareStatement(checkSql);
            psCheck.setInt(1, orderId);
            psCheck.setInt(2, buyerId);

            ResultSet rs = psCheck.executeQuery();

            if (!rs.next()) {
                con.rollback();
                return;
            }

            int cropId = rs.getInt("crop_id");
            double quantity = rs.getDouble("quantity");

            // 1️⃣ Restore stock
            String restoreSql =
                    "UPDATE crops SET quantity_available = quantity_available + ? WHERE crop_id=?";
            PreparedStatement psRestore = con.prepareStatement(restoreSql);
            psRestore.setDouble(1, quantity);
            psRestore.setInt(2, cropId);
            psRestore.executeUpdate();

            // 2️⃣ Delete transaction
            PreparedStatement psTrans =
                    con.prepareStatement("DELETE FROM transactions WHERE order_id=?");
            psTrans.setInt(1, orderId);
            psTrans.executeUpdate();

            // 3️⃣ Delete order_items
            PreparedStatement psItems =
                    con.prepareStatement("DELETE FROM order_items WHERE order_id=?");
            psItems.setInt(1, orderId);
            psItems.executeUpdate();

            // 4️⃣ Delete order
            PreparedStatement psOrder =
                    con.prepareStatement("DELETE FROM orders WHERE order_id=? AND buyer_id=?");
            psOrder.setInt(1, orderId);
            psOrder.setInt(2, buyerId);
            psOrder.executeUpdate();

            con.commit();

        } catch (Exception e) {

            try {
                if (con != null) con.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            e.printStackTrace();

        } finally {
            try {
                if (con != null) con.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}