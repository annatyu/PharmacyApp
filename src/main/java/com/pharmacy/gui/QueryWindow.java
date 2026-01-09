package com.pharmacy.gui;

import com.pharmacy.dao.QueryDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class QueryWindow extends JFrame {
    private JComboBox<String> queryComboBox;
    private JTextArea sqlTextArea;
    private JButton btnExecute;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private QueryDAO queryDAO;

    private JTextField txtParam1;
    private JTextField txtParam2;
    private JTextField txtParam3;
    private JPanel paramPanel;

    public QueryWindow() {
        setTitle("Выполнение запросов");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        queryDAO = new QueryDAO();
        initComponents();
        setupListeners();
    }

    private void initComponents() {
        // Панель выбора запроса
        JPanel queryPanel = new JPanel(new BorderLayout(10, 10));
        queryPanel.setBorder(BorderFactory.createTitledBorder("Выберите запрос"));

        String[] queries = {
                "1. Клиенты, заказывавшие определенное лекарство за период",
                "2. Часто делающие заказы клиенты",
                "3. Информация о конкретном лекарстве",
                "4. Клиенты, ждущие прибытия товаров",
                "5. Лекарства с критическим остатком",
                "6. Лекарства с минимальным запасом",
                "7. Количество проданных товаров за период"
        };

        queryComboBox = new JComboBox<>(queries);
        queryPanel.add(queryComboBox, BorderLayout.NORTH);

        sqlTextArea = new JTextArea(5, 50);
        sqlTextArea.setEditable(false);
        sqlTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        queryPanel.add(new JScrollPane(sqlTextArea), BorderLayout.CENTER);

        // Панель параметров
        paramPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        paramPanel.setBorder(BorderFactory.createTitledBorder("Параметры запроса"));

        txtParam1 = new JTextField();
        txtParam2 = new JTextField();
        txtParam3 = new JTextField();

        paramPanel.add(new JLabel("Параметр 1:"));
        paramPanel.add(txtParam1);
        paramPanel.add(new JLabel("Параметр 2:"));
        paramPanel.add(txtParam2);
        paramPanel.add(new JLabel("Параметр 3:"));
        paramPanel.add(txtParam3);

        // Кнопка выполнения
        btnExecute = new JButton("Выполнить запрос");
        btnExecute.setFont(new Font("Arial", Font.BOLD, 14));

        // Таблица результатов
        tableModel = new DefaultTableModel();
        resultTable = new JTable(tableModel);
        resultTable.setRowHeight(25);
        JScrollPane tableScrollPane = new JScrollPane(resultTable);

        // Размещение компонентов
        setLayout(new BorderLayout(10, 10));

        JPanel northPanel = new JPanel(new BorderLayout(10, 10));
        northPanel.add(queryPanel, BorderLayout.NORTH);
        northPanel.add(paramPanel, BorderLayout.CENTER);

        add(northPanel, BorderLayout.NORTH);
        add(btnExecute, BorderLayout.CENTER);
        add(tableScrollPane, BorderLayout.SOUTH);
    }

    private void setupListeners() {
        queryComboBox.addActionListener(e -> updateQueryInfo());
        btnExecute.addActionListener(e -> executeQuery());

        updateQueryInfo();
    }

    private void updateQueryInfo() {
        int selectedIndex = queryComboBox.getSelectedIndex();
        String sql = "";

        switch (selectedIndex) {
            case 0:
                sql = "SELECT DISTINCT c.client_id, c.first_name, c.last_name, c.phone,\n" +
                        "COUNT(o.order_id) as total_orders\n" +
                        "FROM Clients c\n" +
                        "JOIN Orders o ON c.client_id = o.client_id\n" +
                        "JOIN OrderDetails od ON o.order_id = od.order_id\n" +
                        "JOIN Products p ON od.product_id = p.product_id\n" +
                        "WHERE p.product_name LIKE ? AND o.order_date BETWEEN ? AND ?\n" +
                        "GROUP BY c.client_id";
                break;
            case 1:
                sql = "SELECT c.client_id, c.first_name, c.last_name, \n" +
                        "COUNT(o.order_id) as order_count, \n" +
                        "SUM(od.quantity) as total_items\n" +
                        "FROM Clients c\n" +
                        "JOIN Orders o ON c.client_id = o.client_id\n" +
                        "JOIN OrderDetails od ON o.order_id = od.order_id\n" +
                        "JOIN Products p ON od.product_id = p.product_id\n" +
                        "WHERE p.category_id = ? OR p.product_id = ?\n" +
                        "GROUP BY c.client_id\n" +
                        "ORDER BY order_count DESC\n" +
                        "LIMIT 10";
                break;
            case 2:
                sql = "SELECT p.product_name, c.category_name, \n" +
                        "p.composition, p.manufacturer, p.price,\n" +
                        "SUM(pa.quantity) as total_quantity\n" +
                        "FROM Products p\n" +
                        "JOIN Categories c ON p.category_id = c.category_id\n" +
                        "LEFT JOIN ProductAvailability pa ON p.product_id = pa.product_id\n" +
                        "WHERE p.product_id = ?\n" +
                        "GROUP BY p.product_id";
                break;
            case 3:
                sql = "SELECT c.client_id, c.first_name, c.last_name, c.phone,\n" +
                        "p.product_name, pd.required_quantity, pd.expected_date\n" +
                        "FROM Clients c\n" +
                        "JOIN PendingDeliveries pd ON c.client_id = pd.client_id\n" +
                        "JOIN Products p ON pd.product_id = p.product_id\n" +
                        "WHERE pd.status = 'waiting'\n" +
                        "AND (? IS NULL OR p.category_id = ?)";
                break;
            case 4:
                sql = "SELECT p.product_id, p.product_name, c.category_name,\n" +
                        "SUM(pa.quantity) as total_quantity, p.critical_quantity\n" +
                        "FROM Products p\n" +
                        "JOIN Categories c ON p.category_id = c.category_id\n" +
                        "LEFT JOIN ProductAvailability pa ON p.product_id = pa.product_id\n" +
                        "GROUP BY p.product_id\n" +
                        "HAVING total_quantity <= p.critical_quantity OR total_quantity IS NULL\n" +
                        "ORDER BY total_quantity ASC";
                break;
            case 5:
                sql = "SELECT p.product_id, p.product_name, c.category_name,\n" +
                        "COALESCE(SUM(pa.quantity), 0) as total_quantity\n" +
                        "FROM Products p\n" +
                        "JOIN Categories c ON p.category_id = c.category_id\n" +
                        "LEFT JOIN ProductAvailability pa ON p.product_id = pa.product_id\n" +
                        "WHERE ? IS NULL OR p.category_id = ?\n" +
                        "GROUP BY p.product_id\n" +
                        "ORDER BY total_quantity ASC\n" +
                        "LIMIT 10";
                break;
            case 6:
                sql = "SELECT p.product_name, c.category_name,\n" +
                        "SUM(od.quantity) as sold_quantity,\n" +
                        "SUM(od.quantity * od.unit_price) as total_amount\n" +
                        "FROM Products p\n" +
                        "JOIN Categories c ON p.category_id = c.category_id\n" +
                        "JOIN OrderDetails od ON p.product_id = od.product_id\n" +
                        "JOIN Orders o ON od.order_id = o.order_id\n" +
                        "WHERE p.product_id = ? AND o.order_date BETWEEN ? AND ?\n" +
                        "GROUP BY p.product_id";
                break;
        }

        sqlTextArea.setText(sql);
        updateParameterLabels();
    }

    // В методе updateQueryInfo() в QueryWindow.java замените:
    private void updateParameterLabels() {
        int selectedIndex = queryComboBox.getSelectedIndex();

        switch (selectedIndex) {
            case 0:
                txtParam1.setText("Medicine name");
                txtParam2.setText("Start date (yyyy-mm-dd)");
                txtParam3.setText("End date (yyyy-mm-dd)");
                break;
            case 1:
                txtParam1.setText("Category ID (or 0)");
                txtParam2.setText("Product ID (or 0)");
                txtParam3.setText("Not used");
                break;
            case 2:
                txtParam1.setText("Product ID");
                txtParam2.setText("Not used");
                txtParam3.setText("Not used");
                break;
            case 3:
                txtParam1.setText("Category ID (or empty)");
                txtParam2.setText("Not used");
                txtParam3.setText("Not used");
                break;
            case 4:
                txtParam1.setText("Not used");
                txtParam2.setText("Not used");
                txtParam3.setText("Not used");
                break;
            case 5:
                txtParam1.setText("Category ID (or empty)");
                txtParam2.setText("Not used");
                txtParam3.setText("Not used");
                break;
            case 6:
                txtParam1.setText("Product ID");
                txtParam2.setText("Start date (yyyy-mm-dd)");
                txtParam3.setText("End date (yyyy-mm-dd)");
                break;
        }
    }

    private void executeQuery() {
        try {
            int selectedIndex = queryComboBox.getSelectedIndex();
            String param1 = txtParam1.getText().trim();
            String param2 = txtParam2.getText().trim();
            String param3 = txtParam3.getText().trim();

            Object[][] data = null;
            String[] columns = null;

            switch (selectedIndex) {
                case 0:
                    data = queryDAO.getClientsByProductAndDate(param1, param2, param3);
                    columns = new String[]{"ID", "First Name", "Last Name", "Phone", "Orders"};
                    break;
                case 1:
                    int catId = param1.isEmpty() ? 0 : Integer.parseInt(param1);
                    int prodId = param2.isEmpty() ? 0 : Integer.parseInt(param2);
                    data = queryDAO.getFrequentClients(catId, prodId);
                    columns = new String[]{"ID", "First Name", "Last Name", "Orders", "Total Items"};
                    break;
                case 2:
                    int productId = Integer.parseInt(param1);
                    data = queryDAO.getProductDetails(productId);
                    columns = new String[]{"Name", "Category", "Composition", "Manufacturer", "Price", "Quantity", "Critical"};
                    break;
                case 3:
                    // ОБНОВЛЕННЫЙ КОД для 4-го запроса
                    Integer categoryId = null;
                    if (!param1.isEmpty()) {
                        try {
                            categoryId = Integer.parseInt(param1);
                        } catch (NumberFormatException e) {
                            JOptionPane.showMessageDialog(this,
                                    "Category ID must be a number",
                                    "Input Error",
                                    JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    }
                    data = queryDAO.getClientsWaitingForProducts(categoryId);

                    // Получаем общее число клиентов
                    int totalClients = queryDAO.getTotalWaitingCustomers(categoryId);

                    columns = new String[]{"ID", "First Name", "Last Name", "Phone", "Product", "Category", "Required", "Expected Date"};

                    // Показываем общее число
                    JOptionPane.showMessageDialog(this,
                            "Found clients: " + data.length + "\n" +
                                    "Total waiting customers: " + totalClients,
                            "Results",
                            JOptionPane.INFORMATION_MESSAGE);
                    break;
                case 4:
                    data = queryDAO.getCriticalProducts();
                    int totalCritical = queryDAO.getTotalCriticalProducts();
                    columns = new String[]{"ID", "Name", "Category", "Quantity", "Critical", "Status"};

                    JOptionPane.showMessageDialog(this,
                            "Found products: " + data.length + "\n" +
                                    "Total critical products: " + totalCritical,
                            "Results",
                            JOptionPane.INFORMATION_MESSAGE);
                    break;
                case 5:
                    Integer catId2 = param1.isEmpty() ? null : Integer.parseInt(param1);
                    data = queryDAO.getLowStockProducts(catId2);
                    columns = new String[]{"ID", "Name", "Category", "Quantity"};
                    break;
                case 6:
                    int prodId2 = Integer.parseInt(param1);
                    data = queryDAO.getSalesByProductAndDate(prodId2, param2, param3);
                    columns = new String[]{"Name", "Category", "Sold", "Total Amount", "Orders"};
                    break;
            }

            if (data != null && columns != null) {
                tableModel.setDataVector(data, columns);

                // Для других запросов (кроме 3 и 4) показываем обычное сообщение
                if (selectedIndex != 3 && selectedIndex != 4) {
                    JOptionPane.showMessageDialog(this,
                            "Found records: " + data.length,
                            "Result",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Query execution error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}