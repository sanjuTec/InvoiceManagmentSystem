package ui;

import dao.UserDAO;
import model.User;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblError;
    private Runnable onLoginSuccess; // callback to notify MainFrame
    public static User loggedInUser;

    public LoginPanel(Runnable onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
        setLayout(null);
        setBackground(new Color(245, 245, 245));

        // Login card
        JPanel loginCard = new JPanel();
        loginCard.setLayout(null);
        loginCard.setBounds(450, 150, 500, 350);
        loginCard.setBackground(Color.WHITE);
        loginCard.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180), 2));

        // Title
        JLabel lblTitle = new JLabel("Login", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 30));
        lblTitle.setForeground(new Color(70, 130, 180));
        lblTitle.setBounds(0, 20, 500, 50);
        loginCard.add(lblTitle);

        // Username
        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setFont(new Font("Arial", Font.BOLD, 18));
        lblUsername.setBounds(50, 90, 150, 30);
        loginCard.add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(200, 90, 250, 30);
        txtUsername.setFont(new Font("Arial", Font.PLAIN, 16));
        loginCard.add(txtUsername);

        // Password
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Arial", Font.BOLD, 18));
        lblPassword.setBounds(50, 140, 150, 30);
        loginCard.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(200, 140, 250, 30);
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 16));
        loginCard.add(txtPassword);

        // Error label
        lblError = new JLabel("", SwingConstants.CENTER);
        lblError.setForeground(Color.RED);
        lblError.setBounds(0, 190, 500, 30);
        loginCard.add(lblError);

        // Login button
        JButton btnLogin = new JButton("Login");
        btnLogin.setBounds(150, 240, 200, 40);
        btnLogin.setBackground(new Color(70, 130, 180));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 18));
        btnLogin.setFocusPainted(false);
        loginCard.add(btnLogin);

        btnLogin.addActionListener(e -> doLogin());

        add(loginCard);
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Please enter both username and password!");
            return;
        }

        UserDAO userDAO = new UserDAO();
        User user = userDAO.login(username, password);

        if (user != null) {
            loggedInUser = user;
            onLoginSuccess.run(); // notify MainFrame
        } else {
            lblError.setText("Incorrect username or password!");
        }
        }

}
