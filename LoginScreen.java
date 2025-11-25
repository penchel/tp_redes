import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class LoginScreen extends JFrame {

    private JTextField userField;
    private JPasswordField passField;
    
    public LoginScreen() {
        setTitle("Login");
        setSize(320, 220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 2, 10, 10));

        JLabel userLabel = new JLabel("Username:");
        userField = new JTextField();

        JLabel passLabel = new JLabel("Password:");
        passField = new JPasswordField();

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> attemptLogin());

        JButton registerButton = new JButton("Register");
        registerButton.addActionListener(e -> attemptRegister());

        add(userLabel);
        add(userField);
        add(passLabel);
        add(passField);
        add(new JLabel());
        add(loginButton);
        add(new JLabel());
        add(registerButton);

        setVisible(true);
    }

    private void attemptLogin() {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());

        boolean ok = authenticateWithServer(user, pass);

        if (ok) {
            JOptionPane.showMessageDialog(this, "Login successful!");

            // Fecha tela de login
            dispose();

            // Abre tela principal
            new MainUI(user);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials.");
        }
    }

    private void attemptRegister() {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill username and password.");
            return;
        }

        try {
            String response = Client.register(user, pass);
            if ("OK".equals(response)) {
                JOptionPane.showMessageDialog(this, "User registered! You can login now.");
            } else if ("USER_EXISTS".equals(response)) {
                JOptionPane.showMessageDialog(this, "Username already exists.");
            } else {
                JOptionPane.showMessageDialog(this, "Could not register user.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Unable to connect to server.");
        }
    }

    private boolean authenticateWithServer(String user, String pass) {
        try {
            Socket socket = new Socket(Config.IP_SERVIDOR, Config.PORTA_SERVIDOR);

            PrintWriter out = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

            // enviar credenciais
            out.println("LOGIN " + user + " " + pass);

            // esperar resposta
            String response = in.readLine();

            socket.close();

            return response.equals("OK");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to connect to server.");
            return false;
        }
    }
}
