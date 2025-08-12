package org.example.client.gui;

import org.example.shared.dto.Request;
import org.example.shared.dto.Response;
import org.example.shared.product.Product;
import org.example.client.Client;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainWindow extends JFrame {
    private final String username;
    private final String passwordHash;

    private final JTable productTable;
    private final ProductTableModel tableModel;
    private final VisualizationPanel visualizationPanel;

    public MainWindow(String username, String passwordHash) {
        super("Dragon Manager - User: " + username);
        this.username = username;
        this.passwordHash = passwordHash;

        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Верхняя панель — имя пользователя
        JLabel userLabel = new JLabel("Logged in as: " + username);
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(userLabel);
        add(topPanel, BorderLayout.NORTH);

        // Центральная область — таблица и визуализация
        tableModel = new ProductTableModel();
        productTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(productTable);

        visualizationPanel = new VisualizationPanel(username);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScrollPane, visualizationPanel);
        splitPane.setDividerLocation(600);
        add(splitPane, BorderLayout.CENTER);

        // Нижняя панель — кнопки команд
        JPanel commandPanel = new JPanel();
        JButton refreshButton = new JButton("Refresh");
        JButton addButton = new JButton("Add");
        JButton removeButton = new JButton("Remove");
        // TODO: Добавить другие кнопки

        refreshButton.addActionListener(e -> loadCollection());
        commandPanel.add(refreshButton);
        commandPanel.add(addButton);
        commandPanel.add(removeButton);

        add(commandPanel, BorderLayout.SOUTH);

        loadCollection();
    }

    private void loadCollection() {
        Request request = new Request("show", username, passwordHash);
        Response response = Client.sendRequest(request);

        if (response != null && response.success()) {
            List<Product> products = response.getCollection();
            tableModel.setProducts(products);
            visualizationPanel.setProducts(products);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to load collection: " + (response != null ? response.getMessage() : "no response"),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
