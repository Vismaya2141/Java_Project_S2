package dao;

import java.sql.*;
import model.User;

public class UserDAO {

    // ✅ Updated register method (with email)
    public boolean register(User user) {
        try {
            Connection con = DBConnection.getConnection();
            
            String sql = "INSERT INTO users(name, email, role, phone, password) VALUES(?,?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getRole());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getPassword());

            ps.executeUpdate();
            con.close();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Updated login method (Email-based)
    public User login(String email, String password) {
        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM users WHERE email=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getString("phone"),
                        rs.getString("password")
                );

                con.close();
                return user;
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}