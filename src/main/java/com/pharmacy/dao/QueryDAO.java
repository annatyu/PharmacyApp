package com.pharmacy.dao;

import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QueryDAO {
    private Connection connection;

    public QueryDAO() {
        connection = DatabaseConnection.getConnection();
    }

    // 1. Get list and total number of customers who ordered specific medicine
    public Object[][] getClientsByProductAndDate(String productName, String startDate, String endDate) {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT DISTINCT c.client_id, c.first_name, c.last_name, c.phone, " +
                "COUNT(o.order_id) as total_orders " +
                "FROM Clients c " +
                "JOIN Orders o ON c.client_id = o.client_id " +
                "JOIN OrderDetails od ON o.order_id = od.order_id " +
                "JOIN Products p ON od.product_id = p.product_id " +
                "WHERE p.product_name LIKE ? AND o.order_date BETWEEN ? AND ? " +
                "GROUP BY c.client_id " +
                "ORDER BY total_orders DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "%" + productName + "%");
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                        rs.getInt("client_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("phone"),
                        rs.getInt("total_orders")
                };
                results.add(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Query execution error 1: " + e.getMessage());
            e.printStackTrace();
        }

        return results.toArray(new Object[0][]);
    }

    // 2. Get information about most frequent customers
    public Object[][] getFrequentClients(int categoryId, int productId) {
        List<Object[]> results = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT c.client_id, c.first_name, c.last_name, " +
                        "COUNT(o.order_id) as order_count, " +
                        "SUM(od.quantity) as total_items " +
                        "FROM Clients c " +
                        "JOIN Orders o ON c.client_id = o.client_id " +
                        "JOIN OrderDetails od ON o.order_id = od.order_id " +
                        "JOIN Products p ON od.product_id = p.product_id " +
                        "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (categoryId > 0) {
            sql.append("AND p.category_id = ? ");
            params.add(categoryId);
        }
        if (productId > 0) {
            sql.append("AND p.product_id = ? ");
            params.add(productId);
        }

        sql.append("GROUP BY c.client_id ORDER BY order_count DESC LIMIT 10");

        try (PreparedStatement stmt = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                        rs.getInt("client_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getInt("order_count"),
                        rs.getInt("total_items")
                };
                results.add(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Query execution error 2: " + e.getMessage());
            e.printStackTrace();
        }

        return results.toArray(new Object[0][]);
    }

    // 3. Get information about specific medicine
    public Object[][] getProductDetails(int productId) {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT p.product_name, c.category_name, " +
                "p.composition, p.manufacturer, p.price, " +
                "COALESCE(SUM(pa.quantity), 0) as total_quantity, " +
                "p.critical_quantity " +
                "FROM Products p " +
                "JOIN Categories c ON p.category_id = c.category_id " +
                "LEFT JOIN ProductAvailability pa ON p.product_id = pa.product_id " +
                "WHERE p.product_id = ? " +
                "GROUP BY p.product_id";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, productId);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Object[] row = {
                        rs.getString("product_name"),
                        rs.getString("category_name"),
                        rs.getString("composition"),
                        rs.getString("manufacturer"),
                        String.format("%.2f", rs.getDouble("price")),
                        rs.getInt("total_quantity"),
                        rs.getInt("critical_quantity")
                };
                results.add(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Query execution error 3: " + e.getMessage());
            e.printStackTrace();
        }

        return results.toArray(new Object[0][]);
    }

    // 4. Get list of customers waiting for product delivery
    // 4. Получить перечень покупателей, которые ждут прибытия товаров
    public Object[][] getClientsWaitingForProducts(Integer categoryId) {
        List<Object[]> results = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT c.client_id, c.first_name, c.last_name, c.phone, " +
                        "p.product_name, cat.category_name, " +
                        "pd.required_quantity, pd.expected_date " +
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
                Object[] row = {
                        rs.getInt("client_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("phone"),
                        rs.getString("product_name"),
                        rs.getString("category_name"),
                        rs.getInt("required_quantity"),
                        rs.getDate("expected_date")
                };
                results.add(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Query execution error 4: " + e.getMessage());
            e.printStackTrace();
        }

        return results.toArray(new Object[0][]);
    }

    // 5. Get list of medicines that reached critical level
    public Object[][] getCriticalProducts() {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT p.product_id, p.product_name, c.category_name, " +
                "COALESCE(SUM(pa.quantity), 0) as total_quantity, " +
                "p.critical_quantity, " +
                "CASE WHEN COALESCE(SUM(pa.quantity), 0) = 0 THEN 'Out of stock' " +
                "     WHEN COALESCE(SUM(pa.quantity), 0) <= p.critical_quantity THEN 'Critical level' " +
                "END as status " +
                "FROM Products p " +
                "JOIN Categories c ON p.category_id = c.category_id " +
                "LEFT JOIN ProductAvailability pa ON p.product_id = pa.product_id " +
                "GROUP BY p.product_id " +
                "HAVING total_quantity <= p.critical_quantity OR total_quantity IS NULL " +
                "ORDER BY total_quantity ASC";

        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Object[] row = {
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getString("category_name"),
                        rs.getInt("total_quantity"),
                        rs.getInt("critical_quantity"),
                        rs.getString("status")
                };
                results.add(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Query execution error 5: " + e.getMessage());
            e.printStackTrace();
        }

        return results.toArray(new Object[0][]);
    }

    // 6. Get list of medicines with minimal stock
    public Object[][] getLowStockProducts(Integer categoryId) {
        List<Object[]> results = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT p.product_id, p.product_name, c.category_name, " +
                        "COALESCE(SUM(pa.quantity), 0) as total_quantity " +
                        "FROM Products p " +
                        "JOIN Categories c ON p.category_id = c.category_id " +
                        "LEFT JOIN ProductAvailability pa ON p.product_id = pa.product_id " +
                        "WHERE 1=1 "
        );

        if (categoryId != null) {
            sql.append("AND c.category_id = ? ");
        }

        sql.append("GROUP BY p.product_id " +
                "ORDER BY total_quantity ASC " +
                "LIMIT 10");

        try (PreparedStatement stmt = connection.prepareStatement(sql.toString())) {
            if (categoryId != null) {
                stmt.setInt(1, categoryId);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getString("category_name"),
                        rs.getInt("total_quantity")
                };
                results.add(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Query execution error 6: " + e.getMessage());
            e.printStackTrace();
        }

        return results.toArray(new Object[0][]);
    }

    // 7. Get quantity of sold products for period
    public Object[][] getSalesByProductAndDate(int productId, String startDate, String endDate) {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT p.product_name, c.category_name, " +
                "SUM(od.quantity) as sold_quantity, " +
                "SUM(od.quantity * od.unit_price) as total_amount, " +
                "COUNT(DISTINCT o.order_id) as order_count " +
                "FROM Products p " +
                "JOIN Categories c ON p.category_id = c.category_id " +
                "JOIN OrderDetails od ON p.product_id = od.product_id " +
                "JOIN Orders o ON od.order_id = o.order_id " +
                "WHERE p.product_id = ? AND o.order_date BETWEEN ? AND ? " +
                "GROUP BY p.product_id";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Object[] row = {
                        rs.getString("product_name"),
                        rs.getString("category_name"),
                        rs.getInt("sold_quantity"),
                        String.format("%.2f", rs.getDouble("total_amount")),
                        rs.getInt("order_count")
                };
                results.add(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Query execution error 7: " + e.getMessage());
            e.printStackTrace();
        }

        return results.toArray(new Object[0][]);
    }

    // Additional methods for ComboBox data
    public List<Object[]> getAllProductsForComboBox() {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT product_id, product_name, price FROM Products ORDER BY product_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getDouble("price")
                };
                results.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return results;
    }

    public List<Object[]> getAllCategoriesForComboBox() {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT category_id, category_name FROM Categories ORDER BY category_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("category_id"),
                        rs.getString("category_name")
                };
                results.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return results;
    }

    // Method for executing custom SQL query
    public Object[][] executeCustomQuery(String sql) {
        List<Object[]> results = new ArrayList<>();

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                results.add(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Query execution error: " + e.getMessage());
            e.printStackTrace();
        }

        return results.toArray(new Object[0][]);
    }

    // New method for getting total number of waiting customers
    // Новый метод для получения общего числа ожидающих клиентов
    public int getTotalWaitingCustomers(Integer categoryId) {
        int count = 0;
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(DISTINCT c.client_id) as total " +
                        "FROM Clients c " +
                        "JOIN PendingDeliveries pd ON c.client_id = pd.client_id " +
                        "JOIN Products p ON pd.product_id = p.product_id " +
                        "JOIN Categories cat ON p.category_id = cat.category_id " +
                        "WHERE pd.status = 'waiting' "
        );

        if (categoryId != null) {
            sql.append("AND cat.category_id = ?");
        }

        try (PreparedStatement stmt = connection.prepareStatement(sql.toString())) {
            if (categoryId != null) {
                stmt.setInt(1, categoryId);
            }

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                count = rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return count;
    }

    // New method for getting total critical products
    public int getTotalCriticalProducts() {
        int count = 0;
        String sql = "SELECT COUNT(*) as total " +
                "FROM (SELECT p.product_id " +
                "      FROM Products p " +
                "      LEFT JOIN ProductAvailability pa ON p.product_id = pa.product_id " +
                "      GROUP BY p.product_id " +
                "      HAVING COALESCE(SUM(pa.quantity), 0) <= p.critical_quantity OR " +
                "             COALESCE(SUM(pa.quantity), 0) IS NULL) as critical_products";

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
}