package org.example.client.gui;

import org.example.shared.dto.Request;
import org.example.shared.dto.Response;
import org.example.client.Client;
import org.example.client.gui.MainWindow;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class LoginWindow extends JFrame {
    private final JTextField loginField;
    private final JPasswordField passwordField;
    private final JButton loginButton;
    private final JButton registerButton;

    public LoginWindow() {
        super("Dragon Manager - Login");

        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        loginField = new JTextField();
        passwordField = new JPasswordField();
        loginButton = new JButton("Login");
        registerButton = new JButton("Register");

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Login:"), gbc);

        gbc.gridx = 1;
        panel.add(loginField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(loginButton, gbc);

        gbc.gridx = 1;
        panel.add(registerButton, gbc);

        add(panel);

        loginButton.addActionListener(this::loginAction);
        registerButton.addActionListener(this::registerAction);
    }

    private void loginAction(ActionEvent e) {
        authenticate("login");
    }

    private void registerAction(ActionEvent e) {
        authenticate("register");
    }

    private void authenticate(String command) {
        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (login.isEmpty() || password.isEmpty()) {
            showError("Login and password must not be empty.");
            return;
        }

        String hash = hashPassword(password);
        Request request = new Request(command, null, null, login, hash);
        Response response = Client.sendRequest(request);

        if (response == null) {
            showError("Server is not responding.");
        } else if (response.success()) {
            JOptionPane.showMessageDialog(this, "Welcome, " + login + "!");
            this.dispose();
            MainWindow mainWindow = new MainWindow(login, hash); // имя и хэш передаём для авторизации и команд
            mainWindow.setVisible(true);
        } else {
            showError(response.getMessage());
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] hashBytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-512 algorithm not found", e);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Auth error", JOptionPane.ERROR_MESSAGE);
    }
}
