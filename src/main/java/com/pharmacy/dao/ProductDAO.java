package com.pharmacy.dao;

import com.pharmacy.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    private Connection connection;

    public ProductDAO() {
        connection = DatabaseConnection.getConnection();
    }

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.product_id, p.product_name, c.category_name, " +
                "p.manufacturer, p.composition, p.expiration_days, " +
                "p.price, COALESCE(SUM(pa.quantity), 0) as total_quantity " +
                "FROM Products p " +
                "LEFT JOIN Categories c ON p.category_id = c.category_id " +
                "LEFT JOIN ProductAvailability pa ON p.product_id = pa.product_id " +
                "GROUP BY p.product_id, p.product_name, c.category_name, " +
                "p.manufacturer, p.composition, p.expiration_days, p.price " +
                "ORDER BY p.product_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Product product = new Product(
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getString("category_name"),
                        rs.getString("manufacturer"),
                        rs.getString("composition"),
                        rs.getInt("expiration_days"),
                        rs.getDouble("price"),
                        rs.getInt("total_quantity")
                );
                products.add(product);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    public Product getProductById(int productId) {
        Product product = null;
        String sql = "SELECT p.product_id, p.product_name, c.category_name, " +
                "p.manufacturer, p.composition, p.expiration_days, " +
                "p.price, p.critical_quantity, " +
                "COALESCE(SUM(pa.quantity), 0) as total_quantity " +
                "FROM Products p " +
                "LEFT JOIN Categories c ON p.category_id = c.category_id " +
                "LEFT JOIN ProductAvailability pa ON p.product_id = pa.product_id " +
                "WHERE p.product_id = ? " +
                "GROUP BY p.product_id";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                product = new Product();
                product.setId(rs.getInt("product_id"));
                product.setName(rs.getString("product_name"));
                product.setCategoryName(rs.getString("category_name"));
                product.setManufacturer(rs.getString("manufacturer"));
                product.setComposition(rs.getString("composition"));
                product.setExpirationDays(rs.getInt("expiration_days"));
                product.setPrice(rs.getDouble("price"));
                product.setTotalQuantity(rs.getInt("total_quantity"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return product;
    }

    public List<Product> getProductsByCategory(int categoryId) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.product_id, p.product_name, c.category_name, " +
                "p.manufacturer, p.composition, p.expiration_days, " +
                "p.price, COALESCE(SUM(pa.quantity), 0) as total_quantity " +
                "FROM Products p " +
                "LEFT JOIN Categories c ON p.category_id = c.category_id " +
                "LEFT JOIN ProductAvailability pa ON p.product_id = pa.product_id " +
                "WHERE p.category_id = ? " +
                "GROUP BY p.product_id " +
                "ORDER BY p.product_name";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, categoryId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Product product = new Product(
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getString("category_name"),
                        rs.getString("manufacturer"),
                        rs.getString("composition"),
                        rs.getInt("expiration_days"),
                        rs.getDouble("price"),
                        rs.getInt("total_quantity")
                );
                products.add(product);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    public List<Product> getLowStockProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.product_id, p.product_name, c.category_name, " +
                "p.manufacturer, p.composition, p.expiration_days, " +
                "p.price, p.critical_quantity, " +
                "COALESCE(SUM(pa.quantity), 0) as total_quantity " +
                "FROM Products p " +
                "LEFT JOIN Categories c ON p.category_id = c.category_id " +
                "LEFT JOIN ProductAvailability pa ON p.product_id = pa.product_id " +
                "GROUP BY p.product_id " +
                "HAVING total_quantity <= p.critical_quantity " +
                "ORDER BY total_quantity ASC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Product product = new Product();
                product.setId(rs.getInt("product_id"));
                product.setName(rs.getString("product_name"));
                product.setCategoryName(rs.getString("category_name"));
                product.setManufacturer(rs.getString("manufacturer"));
                product.setComposition(rs.getString("composition"));
                product.setExpirationDays(rs.getInt("expiration_days"));
                product.setPrice(rs.getDouble("price"));
                product.setTotalQuantity(rs.getInt("total_quantity"));
                products.add(product);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    public int getTotalProductCount() {
        int count = 0;
        String sql = "SELECT COUNT(*) as total FROM Products";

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

    public boolean updateProductQuantity(int productId, int pharmacyId, int quantity) {
        String sql = "UPDATE ProductAvailability SET quantity = ?, last_update = CURDATE() " +
                "WHERE product_id = ? AND pharmacy_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, quantity);
            stmt.setInt(2, productId);
            stmt.setInt(3, pharmacyId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT category_name FROM Categories ORDER BY category_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                categories.add(rs.getString("category_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categories;
    }
}