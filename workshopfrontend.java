package preethu;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class WorkshopApp extends JFrame {
    Connection con;

    public WorkshopApp() {
        setTitle("Workshop Registration System");
        setSize(400, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(5, 1));

        JButton registerBtn = new JButton("Register User");
        JButton createWorkshopBtn = new JButton("Create Workshop");
        JButton enrollBtn = new JButton("Enroll in Workshop");
        JButton viewBtn = new JButton("View Registrations");
        JButton exitBtn = new JButton("Exit");

        add(registerBtn);
        add(createWorkshopBtn);
        add(enrollBtn);
        add(viewBtn);
        add(exitBtn);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/workshop_db2", "root", "namz19");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB Connection Failed: " + e.getMessage());
        }

        registerBtn.addActionListener(e -> registerUser());
        createWorkshopBtn.addActionListener(e -> createWorkshop());
        enrollBtn.addActionListener(e -> enrollWorkshop());
        viewBtn.addActionListener(e -> viewRegistrations());
        exitBtn.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    void registerUser() {
        JTextField username = new JTextField();
        JTextField password = new JPasswordField();
        Object[] fields = {"Username:", username, "Password:", password};
        int option = JOptionPane.showConfirmDialog(this, fields, "Register User", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                PreparedStatement ps = con.prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)");
                ps.setString(1, username.getText());
                ps.setString(2, password.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "User Registered");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    void createWorkshop() {
        JTextField title = new JTextField();
        JTextField desc = new JTextField();
        JTextField date = new JTextField();
        Object[] fields = {"Title:", title, "Description:", desc, "Date (YYYY-MM-DD):", date};
        int option = JOptionPane.showConfirmDialog(this, fields, "Create Workshop", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                PreparedStatement ps = con.prepareStatement("INSERT INTO workshops (title, description, date) VALUES (?, ?, ?)");
                ps.setString(1, title.getText());
                ps.setString(2, desc.getText());
                ps.setDate(3, Date.valueOf(date.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Workshop Created");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    void enrollWorkshop() {
        JTextField username = new JTextField();
        JTextField workshopId = new JTextField();
        Object[] fields = {"Username:", username, "Workshop ID:", workshopId};
        int option = JOptionPane.showConfirmDialog(this, fields, "Enroll in Workshop", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                PreparedStatement psUser = con.prepareStatement("SELECT user_id FROM users WHERE username = ?");
                psUser.setString(1, username.getText());
                ResultSet rs = psUser.executeQuery();
                if (rs.next()) {
                    int userId = rs.getInt("user_id");
                    PreparedStatement ps = con.prepareStatement("INSERT INTO registrations (user_id, workshop_id) VALUES (?, ?)");
                    ps.setInt(1, userId);
                    ps.setInt(2, Integer.parseInt(workshopId.getText()));
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Enrollment Successful");
                } else {
                    JOptionPane.showMessageDialog(this, "Username not found.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    void viewRegistrations() {
        try {
            String sql = """
                SELECT u.username, w.title, r.reg_date
                FROM registrations r
                JOIN users u ON r.user_id = u.user_id
                JOIN workshops w ON r.workshop_id = w.workshop_id
                ORDER BY r.reg_date DESC
                """;
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            StringBuilder sb = new StringBuilder("Registrations:\n\n");
            while (rs.next()) {
                sb.append("User: ").append(rs.getString("username"))
                  .append(" | Workshop: ").append(rs.getString("title"))
                  .append(" | Date: ").append(rs.getTimestamp("reg_date")).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new WorkshopApp();
    }
}