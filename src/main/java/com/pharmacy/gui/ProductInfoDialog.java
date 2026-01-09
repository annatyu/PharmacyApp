package com.pharmacy.gui;

import com.pharmacy.dao.ProductDAO;
import com.pharmacy.model.Product;

import javax.swing.*;
import java.awt.*;

public class ProductInfoDialog extends JDialog {
    private Product product;

    public ProductInfoDialog(JFrame parent, int productId) {
        super(parent, "Информация о товаре", true);
        setSize(500, 400);
        setLocationRelativeTo(parent);

        ProductDAO productDAO = new ProductDAO();
        product = productDAO.getProductById(productId);

        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Название
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Название:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(product.getName()), gbc);

        // Категория
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Категория:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(product.getCategoryName()), gbc);

        // Производитель
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Производитель:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(product.getManufacturer()), gbc);

        // Состав
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Состав:"), gbc);
        gbc.gridx = 1;
        JTextArea compositionArea = new JTextArea(product.getComposition(), 3, 30);
        compositionArea.setEditable(false);
        compositionArea.setLineWrap(true);
        compositionArea.setWrapStyleWord(true);
        panel.add(new JScrollPane(compositionArea), gbc);

        // Срок годности
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Срок годности:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(product.getExpirationDays() + " дней"), gbc);

        // Цена
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Цена:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(String.format("%.2f руб.", product.getPrice())), gbc);

        // Количество на складе
        gbc.gridx = 0; gbc.gridy = 6;
        panel.add(new JLabel("Остаток на складах:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(product.getTotalQuantity() + " шт."), gbc);

        // Кнопка закрытия
        gbc.gridx = 0; gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton btnClose = new JButton("Закрыть");
        btnClose.addActionListener(e -> dispose());
        panel.add(btnClose, gbc);

        add(panel);
    }
}