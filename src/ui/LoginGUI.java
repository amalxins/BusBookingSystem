package ui;

import javax.swing.*;
import dao.UserDAO;
import dao.AdminDAO;
import dao.BusStopDAO;
import java.time.LocalDate;
import java.util.List;

public class LoginGUI extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole; // User / Admin

    public LoginGUI() {
        setTitle("Bus Booking - Login");
        setSize(420, 280);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {

        JLabel lblRole = new JLabel("Login as:");
        lblRole.setBounds(50, 20, 100, 25);
        add(lblRole);

        cmbRole = new JComboBox<>(new String[]{"User", "Admin"});
        cmbRole.setBounds(150, 20, 150, 25);
        add(cmbRole);

        JLabel lblUsername = new JLabel("Email / Username:");
        lblUsername.setBounds(50, 60, 120, 25);
        add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(180, 60, 150, 25);
        add(txtUsername);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setBounds(50, 100, 100, 25);
        add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(180, 100, 150, 25);
        add(txtPassword);

        JButton btnLogin = new JButton("Login");
        btnLogin.setBounds(150, 150, 100, 30);
        add(btnLogin);

        // Login action
        btnLogin.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String role = (String) cmbRole.getSelectedItem();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username/email and password!");
            return;
        }

        if ("Admin".equalsIgnoreCase(role)) {
            // ✅ Admin Login
            boolean ok = AdminDAO.login(username, password); // Implement this in AdminDAO
            if (ok) {
                JOptionPane.showMessageDialog(this, "✅ Admin Login Successful!");
                dispose();
                new AdminPanel(); // open the admin dashboard
            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid admin credentials!");
            }
        } else {
            // ✅ User Login
            int userId = UserDAO.login(username, password); // should return userId or -1
            if (userId > 0) {
                JOptionPane.showMessageDialog(this, "✅ User Login Successful!");
                dispose();
                askTravelDetails(userId);
            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid email or password!");
            }
        }
    }

    /** Prompt for trip details after user login */
    private void askTravelDetails(int userId) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        List<String> stops = BusStopDAO.getAllStops();
        JComboBox<String> cmbOrigin = new JComboBox<>(stops.toArray(new String[0]));
        JComboBox<String> cmbDestination = new JComboBox<>(stops.toArray(new String[0]));
        JTextField txtDate = new JTextField(LocalDate.now().toString());

        panel.add(new JLabel("Select Origin:"));
        panel.add(cmbOrigin);
        panel.add(new JLabel("Select Destination:"));
        panel.add(cmbDestination);
        panel.add(new JLabel("Enter Date (YYYY-MM-DD):"));
        panel.add(txtDate);

        int result = JOptionPane.showConfirmDialog(
                null,
                panel,
                "Enter Travel Details",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String origin = (String) cmbOrigin.getSelectedItem();
            String destination = (String) cmbDestination.getSelectedItem();
            String dateStr = txtDate.getText().trim();

            if (origin.equals(destination)) {
                JOptionPane.showMessageDialog(null, "Origin and Destination cannot be the same!");
                return;
            }

            try {
                LocalDate.parse(dateStr); // validate date
                // Open user’s bus search panel
                new BusSearchPanel(userId, origin, destination, dateStr);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Invalid date format! Use YYYY-MM-DD.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginGUI::new);
    }
}
