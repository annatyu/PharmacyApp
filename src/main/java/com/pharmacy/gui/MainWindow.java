package com.pharmacy.gui;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {
    private JButton btnProducts;
    private JButton btnQueries;
    private JButton btnExit;

    public MainWindow() {
        setTitle("Аптека - Главное меню");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);

        initComponents();
        layoutComponents();
        setupListeners();
    }

    private void initComponents() {
        btnProducts = new JButton("Товары");
        btnProducts.setFont(new Font("Arial", Font.PLAIN, 16));

        btnQueries = new JButton("Запросы");
        btnQueries.setFont(new Font("Arial", Font.PLAIN, 16));

        btnExit = new JButton("Выход");
        btnExit.setFont(new Font("Arial", Font.PLAIN, 16));
    }

    private void layoutComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(btnProducts, gbc);

        gbc.gridy = 1;
        panel.add(btnQueries, gbc);

        gbc.gridy = 2;
        panel.add(btnExit, gbc);

        add(panel, BorderLayout.CENTER);
    }

    private void setupListeners() {
        btnProducts.addActionListener(e -> {
            ProductTableWindow productWindow = new ProductTableWindow();
            productWindow.setVisible(true);
        });

        btnQueries.addActionListener(e -> {
            QueryWindow queryWindow = new QueryWindow();
            queryWindow.setVisible(true);
        });

        btnExit.addActionListener(e -> System.exit(0));
    }
}