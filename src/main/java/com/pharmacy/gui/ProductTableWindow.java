package com.pharmacy.gui;

import com.pharmacy.dao.ProductDAO;
import com.pharmacy.model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductTableWindow extends JFrame {
    private JTable productTable;
    private DefaultTableModel tableModel;
    private ProductDAO productDAO;

    public ProductTableWindow() {
        setTitle("Таблица товаров");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        productDAO = new ProductDAO();
        initComponents();
        loadProducts();
    }

    private void initComponents() {
        // Создание таблицы
        String[] columns = {"ID", "Название", "Категория", "Производитель", "Цена", "Остаток"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        productTable.setRowHeight(30);
        productTable.setFont(new Font("Arial", Font.PLAIN, 14));
        productTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(productTable);

        // Кнопка закрытия
        JButton btnClose = new JButton("Закрыть");
        btnClose.addActionListener(e -> dispose());

        // Панель для кнопки
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnClose);

        // Размещение компонентов
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Обработчик двойного клика по товару
        productTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = productTable.getSelectedRow();
                    if (row != -1) {
                        int productId = (int) tableModel.getValueAt(row, 0);
                        showProductInfo(productId);
                    }
                }
            }
        });
    }

    private void loadProducts() {
        try {
            List<Product> products = productDAO.getAllProducts();
            tableModel.setRowCount(0);

            for (Product product : products) {
                Object[] row = {
                        product.getId(),
                        product.getName(),
                        product.getCategoryName(),
                        product.getManufacturer(),
                        product.getPrice(),
                        product.getTotalQuantity()
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка загрузки данных: " + e.getMessage());
        }
    }

    private void showProductInfo(int productId) {
        ProductInfoDialog dialog = new ProductInfoDialog(this, productId);
        dialog.setVisible(true);
    }
}