package gusahydrobillingsystem;

import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class UserManagement {

    // ✅ Load all users from SQL table
    public static void loadUsersToTable(JTable table) {
        try (Connection con = DatabaseConnection.connectDB()) {
            String sql = "SELECT * FROM users";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("full_name"),
                    rs.getString("email_address"),
                    rs.getString("contact_number"),
                    rs.getString("role"),
                    rs.getString("last_login"),
                    rs.getString("status")
                };
                model.addRow(row);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error loading users: " + e.getMessage());
        }
    }

    // ✅ Add new user
    public static void addUser(String username, String password, String fullName,
                               String email, String contact, String role, String status, JTable table) {
        try (Connection con = DatabaseConnection.connectDB()) {
            String sql = "INSERT INTO users (username, password, full_name, email_address, contact_number, role, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, fullName);
            pst.setString(4, email);
            pst.setString(5, contact);
            pst.setString(6, role);
            pst.setString(7, status);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(null, "User added successfully!");
            loadUsersToTable(table);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error adding user: " + e.getMessage());
        }
    }

    // ✅ Edit selected user
    public static void editUser(int userId, String username, String password, String fullName,
                                String email, String contact, String role, String status, JTable table) {
        try (Connection con = DatabaseConnection.connectDB()) {
            String sql = "UPDATE users SET username=?, password=?, full_name=?, email_address=?, contact_number=?, role=?, status=? WHERE user_id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, fullName);
            pst.setString(4, email);
            pst.setString(5, contact);
            pst.setString(6, role);
            pst.setString(7, status);
            pst.setInt(8, userId);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(null, "User updated successfully!");
            loadUsersToTable(table);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error editing user: " + e.getMessage());
        }
    }

    // ✅ Delete selected user
    public static void deleteUser(int userId, JTable table) {
        try (Connection con = DatabaseConnection.connectDB()) {
            String sql = "DELETE FROM users WHERE user_id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, userId);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(null, "User deleted successfully!");
            loadUsersToTable(table);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error deleting user: " + e.getMessage());
        }
    }

    // ✅ Search by username or full name
    public static void searchUser(String keyword, JTable table) {
        try (Connection con = DatabaseConnection.connectDB()) {
            String sql = "SELECT * FROM users WHERE username LIKE ? OR full_name LIKE ?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, "%" + keyword + "%");
            pst.setString(2, "%" + keyword + "%");
            ResultSet rs = pst.executeQuery();

            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("full_name"),
                    rs.getString("email_address"),
                    rs.getString("contact_number"),
                    rs.getString("role"),
                    rs.getString("last_login"),
                    rs.getString("status")
                };
                model.addRow(row);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error searching user: " + e.getMessage());
        }
    }

    // ✅ Toggle Active/Inactive status
    public static void toggleStatus(int userId, String currentStatus, JTable table) {
        String newStatus = currentStatus.equals("Active") ? "Inactive" : "Active";
        try (Connection con = DatabaseConnection.connectDB()) {
            String sql = "UPDATE users SET status=? WHERE user_id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, newStatus);
            pst.setInt(2, userId);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(null, "Status changed to " + newStatus + "!");
            loadUsersToTable(table);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error toggling status: " + e.getMessage());
        }
    }
}