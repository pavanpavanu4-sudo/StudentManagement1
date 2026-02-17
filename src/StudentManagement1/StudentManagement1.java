package StudentManagement1;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.sql.*;

public class StudentManagement1 extends JFrame {

    // UI Components
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private DefaultTableModel mainTableModel;

    // Design Constants
    private final Color SIDEBAR_COLOR = new Color(44, 62, 80);
    private final Color ACCENT_COLOR = new Color(52, 152, 219);
    private final Color BG_LIGHT = new Color(245, 247, 250);
    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    // Database Constant
    private static final String DB_URL = "jdbc:sqlite:students_v2.db";

    public StudentManagement1() {
        // Initialize Database
        initializeDB();

        // Window Setup
        setTitle("Student Management System v2.0");
        setSize(1100, 750);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Menu Bar
        setJMenuBar(createSystemMenuBar());

        JPanel root = new JPanel(new BorderLayout());
        root.add(createSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_LIGHT);

        // Screens
        contentPanel.add(createWelcomeScreen(), "Home");
        contentPanel.add(createFormWrapper(createAddForm(), "Add New Student"), "Add");
        contentPanel.add(createViewStudentsScreen(), "View");
        contentPanel.add(createFormWrapper(createUpdateForm(), "Update Student Details"), "Update");
        contentPanel.add(createFormWrapper(createDeleteForm(), "Delete Student"), "Delete");
        contentPanel.add(createFormWrapper(createAttendanceForm(), "Attendance Entry"), "Attendance");
        contentPanel.add(createFormWrapper(createProjectForm(), "Project Assignment"), "Project");
        contentPanel.add(createReportsScreen(), "Reports");

        root.add(contentPanel, BorderLayout.CENTER);
        add(root);
        setVisible(true);
    }

    private void initializeDB() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            // UPDATED: Added 'project' column to the table creation
            stmt.execute("CREATE TABLE IF NOT EXISTS students (" +
                    "id TEXT PRIMARY KEY, name TEXT, email TEXT, dept TEXT, project TEXT)");
            stmt.execute("CREATE TABLE IF NOT EXISTS attendance (" +
                    "name TEXT, date TEXT, status TEXT)");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "DB Error: " + e.getMessage());
        }
    }

    // ================= TASK 2: ADD (INSERT) =================
    private JPanel createAddForm() {
        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.setOpaque(false);

        JTextField idF = new JTextField();
        JTextField nameF = new JTextField();
        JTextField emailF = new JTextField();
        JComboBox<String> deptF = new JComboBox<>(new String[]{"Computer Science and Engineering", "Mechanical Engineering", "Civil Engineering", "Information Science and Engineering","Artifial Intelligent and Data Science"});
        // UPDATED: Added Project Field
        JTextField projectF = new JTextField();

        form.add(new JLabel("Student ID:")); form.add(idF);
        form.add(new JLabel("Full Name:")); form.add(nameF);
        form.add(new JLabel("Email:")); form.add(emailF);
        form.add(new JLabel("Department:")); form.add(deptF);
        // UPDATED: Added UI Label
        form.add(new JLabel("Assigned Project:")); form.add(projectF);

        JButton save = new JButton("Save Student");
        save.setBackground(ACCENT_COLOR);
        save.setForeground(Color.WHITE);
        
        save.addActionListener(e -> {
            // UPDATED: SQL query now includes 'project'
            String sql = "INSERT INTO students(id, name, email, dept, project) VALUES(?,?,?,?,?)";
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, idF.getText());
                pstmt.setString(2, nameF.getText());
                pstmt.setString(3, emailF.getText());
                pstmt.setString(4, deptF.getSelectedItem().toString());
                // UPDATED: Set 5th parameter for project
                pstmt.setString(5, projectF.getText());
                
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student Added!");
                idF.setText(""); nameF.setText(""); emailF.setText(""); projectF.setText("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        form.add(new JLabel("")); form.add(save);
        return form;
    }

    // ================= TASK 3: VIEW (SELECT) =================
    private JPanel createViewStudentsScreen() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // UPDATED: Added "Project" to column headers
        mainTableModel = new DefaultTableModel(new String[]{"ID", "Name", "Email", "Dept", "Project"}, 0);
        JTable table = new JTable(mainTableModel);
        
        JButton loadBtn = new JButton("Refresh Table Data");
        loadBtn.addActionListener(e -> {
            mainTableModel.setRowCount(0);
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM students")) {
                while (rs.next()) {
                    // UPDATED: Fetch project column
                    mainTableModel.addRow(new Object[]{
                        rs.getString("id"), 
                        rs.getString("name"), 
                        rs.getString("email"), 
                        rs.getString("dept"),
                        rs.getString("project") // Add project data to row
                    });
                }
            } catch (SQLException ex) { ex.printStackTrace(); }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(loadBtn, BorderLayout.SOUTH);
        return panel;
    }

    // ================= TASK 4: UPDATE (FULL UPDATE) =================
    private JPanel createUpdateForm() {
        JPanel f = new JPanel(new GridLayout(0, 1, 5, 5));
        f.setOpaque(false);

        JTextField idSearch = new JTextField();
        JTextField newName = new JTextField();
        JTextField newEmail = new JTextField();
        JComboBox<String> newDept = new JComboBox<>(new String[]{"Computer Science", "Engineering", "Business", "Arts"});
        // UPDATED: Added Project Field for Update
        JTextField newProject = new JTextField();
        
        JButton fetchBtn = new JButton("Find Student by ID");
        JButton upBtn = new JButton("Update All Information");
        upBtn.setBackground(ACCENT_COLOR);
        upBtn.setForeground(Color.WHITE);

        f.add(new JLabel("Enter Student ID to Update:")); f.add(idSearch);
        f.add(fetchBtn);
        f.add(new JSeparator());
        f.add(new JLabel("New Full Name:")); f.add(newName);
        f.add(new JLabel("New Email Address:")); f.add(newEmail);
        f.add(new JLabel("New Department:")); f.add(newDept);
        // UPDATED: Added UI Label
        f.add(new JLabel("New Project:")); f.add(newProject);
        f.add(new JLabel("")); 
        f.add(upBtn);

        // Helper to load existing data first
        fetchBtn.addActionListener(e -> {
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM students WHERE id = ?")) {
                pstmt.setString(1, idSearch.getText());
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    newName.setText(rs.getString("name"));
                    newEmail.setText(rs.getString("email"));
                    newDept.setSelectedItem(rs.getString("dept"));
                    // UPDATED: Load existing project
                    newProject.setText(rs.getString("project"));
                } else {
                    JOptionPane.showMessageDialog(this, "Student not found.");
                }
            } catch (SQLException ex) { ex.printStackTrace(); }
        });

        // The Update Action
        upBtn.addActionListener(e -> {
            // UPDATED: SQL query now includes project
            String sql = "UPDATE students SET name = ?, email = ?, dept = ?, project = ? WHERE id = ?";
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, newName.getText());
                pstmt.setString(2, newEmail.getText());
                pstmt.setString(3, newDept.getSelectedItem().toString());
                pstmt.setString(4, newProject.getText()); // Update project
                pstmt.setString(5, idSearch.getText());
                
                int rows = pstmt.executeUpdate();
                if(rows > 0) JOptionPane.showMessageDialog(this, "Student Record Updated!");
                else JOptionPane.showMessageDialog(this, "Update failed. Check ID.");
            } catch (SQLException ex) { ex.printStackTrace(); }
        });
        return f;
    }

    // ================= TASK 5: DELETE =================
    private JPanel createDeleteForm() {
        JPanel f = new JPanel(new GridLayout(0, 1, 5, 5));
        JTextField idDelete = new JTextField();
        JButton delBtn = new JButton("Delete Record Permanently");
        delBtn.setBackground(new Color(231, 76, 60)); delBtn.setForeground(Color.WHITE);

        f.add(new JLabel("Student ID to Remove:")); f.add(idDelete);
        f.add(delBtn);

        delBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION) {
                try (Connection conn = DriverManager.getConnection(DB_URL);
                     PreparedStatement pstmt = conn.prepareStatement("DELETE FROM students WHERE id = ?")) {
                    pstmt.setString(1, idDelete.getText());
                    int result = pstmt.executeUpdate();
                    if(result > 0) JOptionPane.showMessageDialog(this, "Deleted.");
                    else JOptionPane.showMessageDialog(this, "ID not found.");
                } catch (SQLException ex) { ex.printStackTrace(); }
            }
        });
        return f;
    }

    // ================= TASK 6: ATTENDANCE =================
    private JPanel createAttendanceForm() {
        JPanel f = new JPanel(new GridLayout(0, 1, 5, 5));
        JTextField nameField = new JTextField();
        JTextField dateField = new JTextField("2026-02-17");
        JRadioButton p = new JRadioButton("Present", true);
        JRadioButton a = new JRadioButton("Absent");
        ButtonGroup bg = new ButtonGroup(); bg.add(p); bg.add(a);

        f.add(new JLabel("Student Name:")); f.add(nameField);
        f.add(new JLabel("Date:")); f.add(dateField);
        JPanel rp = new JPanel(); rp.add(p); rp.add(a); f.add(rp);
        
        JButton sub = new JButton("Log Attendance");
        sub.addActionListener(e -> {
            String status = p.isSelected() ? "Present" : "Absent";
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement pstmt = conn.prepareStatement("INSERT INTO attendance VALUES(?,?,?)")) {
                pstmt.setString(1, nameField.getText());
                pstmt.setString(2, dateField.getText());
                pstmt.setString(3, status);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Attendance Logged.");
            } catch (SQLException ex) { ex.printStackTrace(); }
        });
        f.add(sub);
        return f;
    }

    // ================= GUI HELPERS & WRAPPERS =================
    private JPanel createReportsScreen() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        DefaultTableModel rModel = new DefaultTableModel(new String[]{"ID", "Name", "Department", "Project"}, 0);
        JTable rTable = new JTable(rModel);

        JPanel btnP = new JPanel();
        JButton b1 = new JButton("Generate Student Report");
        b1.addActionListener(e -> {
            rModel.setRowCount(0);
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 ResultSet rs = conn.createStatement().executeQuery("SELECT id, name, dept, project FROM students")) {
                while(rs.next()) rModel.addRow(new Object[]{
                    rs.getString(1), 
                    rs.getString(2), 
                    rs.getString(3),
                    rs.getString(4)
                });
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        btnP.add(b1);
        panel.add(btnP, BorderLayout.NORTH);
        panel.add(new JScrollPane(rTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("CAMPUS ADMIN");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setBorder(new EmptyBorder(30, 25, 40, 0));
        sidebar.add(logo);

        sidebar.add(createNavBtn("Dashboard", "Home", "Overview"));
        sidebar.add(createNavBtn("Add Student", "Add", "Add Record"));
        sidebar.add(createNavBtn("View List", "View", "View All"));
        sidebar.add(createNavBtn("Update Records", "Update", "Edit Info"));
        sidebar.add(createNavBtn("Delete Student", "Delete", "Remove Record"));
        sidebar.add(createNavBtn("Attendance", "Attendance", "Log Attendance"));
        sidebar.add(createNavBtn("Project", "Project", "Assignments"));
        sidebar.add(createNavBtn("Reports", "Reports", "Data Export"));

        sidebar.add(Box.createVerticalGlue());
        JButton exitBtn = createNavBtn("Exit System", null, "Close App");
        exitBtn.addActionListener(e -> handleExit());
        sidebar.add(exitBtn);
        return sidebar;
    }

    private JMenuBar createSystemMenuBar() {
        JMenuBar mb = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem exit = new JMenuItem("Exit");
        exit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, ActionEvent.CTRL_MASK));
        exit.addActionListener(e -> handleExit());
        file.add(exit);
        mb.add(file);
        return mb;
    }

    private JButton createNavBtn(String text, String card, String tip) {
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(230, 45));
        b.setFont(MAIN_FONT);
        b.setForeground(new Color(189, 195, 199));
        b.setBackground(SIDEBAR_COLOR);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMargin(new Insets(0, 25, 0, 0));
        b.setToolTipText(tip);
        if (card != null) b.addActionListener(e -> cardLayout.show(contentPanel, card));
        return b;
    }

    private JPanel createFormWrapper(JPanel inner, String title) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_LIGHT);
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(450, 500));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), title, TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 16), ACCENT_COLOR));
        inner.setBorder(new EmptyBorder(15, 15, 15, 15));
        card.add(inner, BorderLayout.CENTER);
        wrapper.add(card);
        return wrapper;
    }

    private JPanel createWelcomeScreen() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG_LIGHT);
        JLabel welcome = new JLabel("Student Management System");
        welcome.setFont(new Font("Segoe UI Light", Font.PLAIN, 32));
        p.add(welcome);
        return p;
    }

    private JPanel createProjectForm() {
        return new JPanel() {{ add(new JLabel("Use the 'Add' or 'Update' tabs to manage Project details.")); }};
    }

    private void handleExit() {
        if(JOptionPane.showConfirmDialog(this, "Exit System?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) System.exit(0);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        SwingUtilities.invokeLater(StudentManagement1::new);
    }
}