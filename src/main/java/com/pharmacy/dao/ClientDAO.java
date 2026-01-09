package com.pharmacy.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {
    private Connection connection;

    public ClientDAO() {
        connection = DatabaseConnection.getConnection();
    }

    public List<Object[]> getAllClients() {
        List<Object[]> clients = new ArrayList<>();
        String sql = "SELECT client_id, first_name, last_name, phone, email, registration_date " +
                "FROM Clients ORDER BY last_name, first_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object[] client = {
                        rs.getInt("client_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getDate("registration_date")
                };
                clients.add(client);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return clients;
    }

    public int getTotalClientCount() {
        int count = 0;
        String sql = "SELECT COUNT(*) as total FROM Clients";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                count = rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return count;
    }

    public boolean addClient(String firstName, String lastName, String phone, String email) {
        String sql = "INSERT INTO Clients (first_name, last_name, phone, email, registration_date) " +
                "VALUES (?, ?, ?, ?, CURDATE())";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, phone);
            stmt.setString(4, email);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Object[]> getClientsByProduct(String productName, Date startDate, Date endDate) {
        List<Object[]> clients = new ArrayList<>();
        String sql = "SELECT DISTINCT c.client_id, c.first_name, c.last_name, c.phone, " +
                "COUNT(o.order_id) as order_count, SUM(od.quantity) as total_quantity " +
                "FROM Clients c " +
                "JOIN Orders o ON c.client_id = o.client_id " +
                "JOIN OrderDetails od ON o.order_id = od.order_id " +
                "JOIN Products p ON od.product_id = p.product_id " +
                "WHERE p.product_name LIKE ? AND o.order_date BETWEEN ? AND ? " +
                "GROUP BY c.client_id, c.first_name, c.last_name, c.phone " +
                "ORDER BY order_count DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "%" + productName + "%");
            stmt.setDate(2, startDate);
            stmt.setDate(3, endDate);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] client = {
                        rs.getInt("client_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("phone"),
                        rs.getInt("order_count"),
                        rs.getInt("total_quantity")
                };
                clients.add(client);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return clients;
    }

    public List<Object[]> getClientsWaitingForProducts(Integer categoryId) {
        List<Object[]> clients = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT c.client_id, c.first_name, c.last_name, c.phone, " +
                        "p.product_name, pd.required_quantity, pd.expected_date " +
                        "FROM Clients c " +
                        "JOIN PendingDeliveries pd ON c.client_id = pd.client_id " +
                        "JOIN Products p ON pd.product_id = p.product_id " +
                        "JOIN Categories cat ON p.category_id = cat.category_id " +
                        "WHERE pd.status = 'waiting' "
        );

        if (categoryId != null) {
            sql.append("AND cat.category_id = ? ");
        }

        sql.append("ORDER BY pd.expected_date");

        try (PreparedStatement stmt = connection.prepareStatement(sql.toString())) {
            if (categoryId != null) {
                stmt.setInt(1, categoryId);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] client = {
                        rs.getInt("client_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("phone"),
                        rs.getString("product_name"),
                        rs.getInt("required_quantity"),
                        rs.getDate("expected_date")
                };
                clients.add(client);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return clients;
    }

    public List<Object[]> getTopClientsByOrders(int limit) {
        List<Object[]> clients = new ArrayList<>();
        String sql = "SELECT c.client_id, c.first_name, c.last_name, c.phone, " +
                "COUNT(o.order_id) as order_count, SUM(o.total_amount) as total_spent " +
                "FROM Clients c " +
                "LEFT JOIN Orders o ON c.client_id = o.client_id " +
                "GROUP BY c.client_id, c.first_name, c.last_name, c.phone " +
                "ORDER BY order_count DESC, total_spent DESC " +
                "LIMIT ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, limit);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] client = {
                        rs.getInt("client_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("phone"),
                        rs.getInt("order_count"),
                        rs.getDouble("total_spent")
                };
                clients.add(client);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return clients;
    }
}