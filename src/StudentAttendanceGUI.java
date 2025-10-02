dapackage ram;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.event.*;
import java.awt.print.*;
import java.io.File;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Vector;
import javax.swing.filechooser.FileNameExtensionFilter;

public class StudentAttendanceGUI extends JFrame {
    private static final String URL = "jdbc:mysql://localhost:3306/attendance_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "@hairom9800#";
    
    private JTable studentTable;
    private JButton markPresentBtn, markAbsentBtn, markLateBtn, refreshBtn, addStudentBtn, editStudentBtn;
    private JButton viewAttendanceBtn, logoutBtn, deleteStudentBtn, viewStatsBtn;
    private JButton searchBtn, viewAllBtn; // NEW
    private JLabel welcomeLabel;
    private int currentUserId;
    private String currentUsername;

    public StudentAttendanceGUI() {
        // First show login dialog
        if (!showLoginDialog()) {
            System.exit(0);
        }
        initializeMainUI();
    }
    //add background
    
    
    
    //end 
    
    private void initializeMainUI() {
        setTitle("Student Attendance System - Welcome " + currentUsername);
        setSize(1150, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Set background image
        ImageIcon icon = new ImageIcon("png.png");
        BackgroundPanel panel = new BackgroundPanel(icon.getImage());
        panel.setLayout(new BorderLayout());
        setContentPane(panel);

        // Welcome panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        welcomeLabel = new JLabel("Welcome, " + currentUsername + "! Today is: " +
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
        welcomeLabel.setForeground(Color.BLACK);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(255, 99, 71));
        logoutBtn.setForeground(Color.BLACK);
        logoutBtn.addActionListener(e -> logout());
        topPanel.add(logoutBtn, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        studentTable = new JTable();
        studentTable.setRowHeight(30);
        studentTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        studentTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        studentTable.setFillsViewportHeight(true);
        studentTable.setSelectionBackground(new Color(0, 0, 0));
        studentTable.setOpaque(false);


        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setOpaque(false);

        markPresentBtn = new JButton("Mark Present");
        markPresentBtn.setToolTipText("Mark selected student as Present");
        markAbsentBtn = new JButton("Mark Absent");
        markAbsentBtn.setToolTipText("Mark selected student as Absent");
        markLateBtn = new JButton("Mark Late");
        markLateBtn.setToolTipText("Mark selected student as Late");
        addStudentBtn = new JButton("Add Student");
        addStudentBtn.setToolTipText("Add a new student to the system");
        editStudentBtn = new JButton("Edit Student");
        editStudentBtn.setToolTipText("Edit selected student's details");
        deleteStudentBtn = new JButton("Delete Student");
        deleteStudentBtn.setToolTipText("Delete selected student from the system");
        viewAttendanceBtn = new JButton("View Attendance");
        viewAttendanceBtn.setToolTipText("View attendance records for selected student");
        viewStatsBtn = new JButton("View Statistics");
        viewStatsBtn.setToolTipText("View attendance statistics for selected student");
        refreshBtn = new JButton("Refresh");
        refreshBtn.setToolTipText("Refresh the student list");
        searchBtn = new JButton("Search Student");
        searchBtn.setToolTipText("Search students by name, roll no, or course");
        viewAllBtn = new JButton("View All Students");
        viewAllBtn.setToolTipText("View all students in the system");

        // Set button colors
        markPresentBtn.setBackground(new Color(144, 238, 144));
        markAbsentBtn.setBackground(new Color(250, 128, 114));
        markLateBtn.setBackground(new Color(255, 255, 102));
        addStudentBtn.setBackground(new Color(173, 216, 230));
        editStudentBtn.setBackground(new Color(255, 182, 193));
        deleteStudentBtn.setBackground(new Color(255, 99, 71));
        deleteStudentBtn.setForeground(Color.BLACK);
        viewAttendanceBtn.setBackground(new Color(221, 160, 221));
        viewStatsBtn.setBackground(new Color(152, 251, 152));
        refreshBtn.setBackground(new Color(211, 211, 211));
        searchBtn.setBackground(new Color(240, 230, 140));
        viewAllBtn.setBackground(new Color(176, 224, 230));

        buttonPanel.add(markPresentBtn);
        buttonPanel.add(markAbsentBtn);
        buttonPanel.add(markLateBtn);
        buttonPanel.add(addStudentBtn);
        buttonPanel.add(editStudentBtn);
        buttonPanel.add(deleteStudentBtn);
        buttonPanel.add(viewAttendanceBtn);
        buttonPanel.add(viewStatsBtn);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(searchBtn);
        buttonPanel.add(viewAllBtn);

        // Add Print Student Data button
        JButton printBtn = new JButton("Print Student Data");
        printBtn.setToolTipText("Print student data report");
        printBtn.setBackground(new Color(135, 206, 250));
        buttonPanel.add(printBtn);

        // Add Download Report button
        JButton downloadBtn = new JButton("Download Report");
        downloadBtn.setToolTipText("Download student data report as text file");
        downloadBtn.setBackground(new Color(255, 165, 0));
        buttonPanel.add(downloadBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        // Load students initially
        loadStudents();

        // Button actions
        markPresentBtn.addActionListener(e -> markAttendance("P"));
        markAbsentBtn.addActionListener(e -> markAttendance("A"));
        markLateBtn.addActionListener(e -> markAttendance("L"));
        addStudentBtn.addActionListener(e -> addStudent());
        editStudentBtn.addActionListener(e -> editStudent());
        deleteStudentBtn.addActionListener(e -> deleteStudent());
        viewAttendanceBtn.addActionListener(e -> viewAttendance());
        viewStatsBtn.addActionListener(e -> viewStatistics());
        refreshBtn.addActionListener(e -> loadStudents());
        searchBtn.addActionListener(e -> searchStudent());   // NEW
        viewAllBtn.addActionListener(e -> loadStudents());   // NEW
        printBtn.addActionListener(e -> printStudentData());
        downloadBtn.addActionListener(e -> downloadStudentData());
    }
    
    private boolean showLoginDialog() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel(""));
        JButton registerBtn = new JButton("Register New User");
        panel.add(registerBtn);
        
        registerBtn.addActionListener(e -> showRegistrationDialog());
        
        int option;
        do {
            option = JOptionPane.showOptionDialog(null, panel, "Login", 
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, 
                    null, new String[]{"Login", "Cancel"}, "Login");
            
            if (option == JOptionPane.OK_OPTION) {
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword());
                
                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please enter both username and password!");
                    continue;
                }
                
                if (authenticateUser(username, password)) {
                    currentUsername = username;
                    return true;
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid username or password!");
                }
            }
        } while (option == JOptionPane.OK_OPTION);
        
        return false;
    }
    
    private void showRegistrationDialog() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();
        JTextField fullNameField = new JTextField();
        
        panel.add(new JLabel("Full Name:"));
        panel.add(fullNameField);
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmPasswordField);
        
        int option = JOptionPane.showOptionDialog(null, panel, "Register New User", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, 
                null, new String[]{"Register", "Cancel"}, "Register");
        
        if (option == JOptionPane.OK_OPTION) {
            String fullName = fullNameField.getText().trim();
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            
            if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please fill all fields!");
                return;
            }
            
            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(null, "Passwords do not match!");
                return;
            }
            
            if (registerUser(fullName, username, password)) {
                JOptionPane.showMessageDialog(null, "Registration successful! You can now login.");
            } else {
                JOptionPane.showMessageDialog(null, "Registration failed. Username might already exist.");
            }
        }
    }
    
    private boolean authenticateUser(String username, String password) {
        String sql = "SELECT id FROM users WHERE username = ? AND password = ?";
        
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setString(1, username);
            pst.setString(2, password);
            
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                currentUserId = rs.getInt("id");
                return true;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
        }
        return false;
    }
    
    private boolean registerUser(String fullName, String username, String password) {
        String checkSql = "SELECT id FROM users WHERE username = ?";
        String insertSql = "INSERT INTO users (full_name, username, password) VALUES (?, ?, ?)";
        
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement checkPst = con.prepareStatement(checkSql);
             PreparedStatement insertPst = con.prepareStatement(insertSql)) {
            
            // Check if username already exists
            checkPst.setString(1, username);
            ResultSet rs = checkPst.executeQuery();
            if (rs.next()) {
                return false;
            }
            
            // Insert new user
            insertPst.setString(1, fullName);
            insertPst.setString(2, username);
            insertPst.setString(3, password);
            insertPst.executeUpdate();
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
            return false;
        }
    }
    
    private void logout() {
        currentUserId = 0;
        currentUsername = null;
        dispose();
        new StudentAttendanceGUI().setVisible(true);
    }

    private void loadStudents() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name, roll_no, course, image_path, date_added FROM students ORDER BY name")) {

            DefaultTableModel model = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false; // Make table cells non-editable
                }
            };

            model.addColumn("ID");
            model.addColumn("Image");
            model.addColumn("Name");
            model.addColumn("Roll No");
            model.addColumn("Course");
            model.addColumn("Date Added");

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(String.valueOf(rs.getInt("id")));
                String imagePath = rs.getString("image_path");
                if (imagePath != null && !imagePath.isEmpty()) {
                    ImageIcon icon = new ImageIcon(new ImageIcon(imagePath).getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH));
                    row.add(icon);
                } else {
                    row.add("No Image");
                }
                row.add(rs.getString("name"));
                row.add(rs.getString("roll_no"));
                row.add(rs.getString("course"));
                row.add(rs.getString("date_added"));
                model.addRow(row);
            }

            studentTable.setModel(model);
            studentTable.setRowHeight(55); // Increase row height for images

            // Custom renderer for Image column
            studentTable.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                               boolean hasFocus, int row, int column) {
                    if (value instanceof ImageIcon) {
                        JLabel label = new JLabel((ImageIcon) value);
                        label.setHorizontalAlignment(JLabel.CENTER);
                        if (isSelected) {
                            label.setBackground(table.getSelectionBackground());
                            label.setOpaque(true);
                        }
                        return label;
                    } else {
                        return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    }
                }
            });

            // Center align ID, Roll No, Date Added
            DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
            centerRenderer.setHorizontalAlignment(JLabel.CENTER);
            studentTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
            studentTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
            studentTable.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

            // Alternate row colors
            studentTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                               boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    if (!isSelected && column != 1) { // Skip image column for background
                        c.setBackground(row % 2 == 0 ? Color.GREEN : new Color(230, 230, 250));
                    }
                    return c;
                }
            });

            // Table header color
            studentTable.getTableHeader().setBackground(new Color(100, 200, 237));
            studentTable.getTableHeader().setForeground(Color.RED);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void markAttendance(String status) {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student first!");
            return;
        }

        int studentId = Integer.parseInt(studentTable.getValueAt(selectedRow, 0).toString());
        String studentName = studentTable.getValueAt(selectedRow, 2).toString();
        
        // Check if attendance already marked for today
        if (isAttendanceMarkedToday(studentId)) {
            int confirm = JOptionPane.showConfirmDialog(this, 
                    "Attendance already marked for " + studentName + " today. Overwrite?",
                    "Confirm Overwrite", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
        }
        
        String remark = JOptionPane.showInputDialog(this, "Enter remark for " + studentName + ":");
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // Delete existing attendance for today if exists
            PreparedStatement deletePst = con.prepareStatement(
                "DELETE FROM attendance WHERE student_id = ? AND marked_date = CURDATE()");
            deletePst.setInt(1, studentId);
            deletePst.executeUpdate();
            
            // Insert new attendance record
            PreparedStatement insertPst = con.prepareStatement(
                "INSERT INTO attendance (student_id, status, remark, marked_by, marked_date) VALUES (?, ?, ?, ?, CURDATE())");
            insertPst.setInt(1, studentId);
            insertPst.setString(2, status);
            insertPst.setString(3, remark != null ? remark : "");
            insertPst.setInt(4, currentUserId);
            insertPst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Attendance marked successfully for " + studentName + "!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
    
    private boolean isAttendanceMarkedToday(int studentId) {
        String sql = "SELECT COUNT(*) as count FROM attendance WHERE student_id = ? AND marked_date = CURDATE()";
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, studentId);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) return rs.getInt("count") > 0;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error checking attendance: " + ex.getMessage());
        }
        return false;
    }

    private void addStudent() {
        JTextField nameField = new JTextField();
        JTextField rollField = new JTextField();
        JTextField courseField = new JTextField();
        JButton imageBtn = new JButton("Select Image");
        JLabel imageLabel = new JLabel("No image selected");
        final String[] imagePath = {null};

        imageBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            fileChooser.setFileFilter(new FileNameExtensionFilter("Image files", "jpg", "jpeg", "png", "gif"));
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                imagePath[0] = selectedFile.getAbsolutePath();
                imageLabel.setText(selectedFile.getName());
            }
        });

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Roll No:"));
        panel.add(rollField);
        panel.add(new JLabel("Course:"));
        panel.add(courseField);
        panel.add(new JLabel("Image:"));
        panel.add(imageBtn);
        panel.add(new JLabel(""));
        panel.add(imageLabel);

        int option = JOptionPane.showConfirmDialog(this, panel, "Add New Student", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String roll = rollField.getText().trim();
            String course = courseField.getText().trim();

            if (name.isEmpty() || roll.isEmpty() || course.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }

            try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement pst = con.prepareStatement(
                         "INSERT INTO students (name, roll_no, course, image_path, date_added) VALUES (?, ?, ?, ?, CURDATE())")) {
                pst.setString(1, name);
                pst.setString(2, roll);
                pst.setString(3, course);
                pst.setString(4, imagePath[0]);
                pst.executeUpdate();
                 PreparedStatement pst = con.prepareStatement(
                         "INSERT INTO students (name, roll_no, course, image_path) VALUES (?, ?, ?, ?)")) {
                pst.setString(1, name);
                pst.setString(2, roll);
                pst.setString(3, course);
                pst.setString(4, imagePath[0]);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student added successfully!");
                loadStudents();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void editStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to edit!");
            return;
        }

        int studentId = Integer.parseInt(studentTable.getValueAt(selectedRow, 0).toString());
        String currentName = studentTable.getValueAt(selectedRow, 2).toString();
        String currentRoll = studentTable.getValueAt(selectedRow, 3).toString();
        String currentCourse = studentTable.getValueAt(selectedRow, 4).toString();

        JTextField nameField = new JTextField(currentName);
        JTextField rollField = new JTextField(currentRoll);
        JTextField courseField = new JTextField(currentCourse);
        JButton imageBtn = new JButton("Select Image");
        JLabel imageLabel = new JLabel("No image selected");
        final String[] imagePath = {null};

        imageBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            fileChooser.setFileFilter(new FileNameExtensionFilter("Image files", "jpg", "jpeg", "png", "gif"));
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                imagePath[0] = selectedFile.getAbsolutePath();
                imageLabel.setText(selectedFile.getName());
            }
        });

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Roll No:"));
        panel.add(rollField);
        panel.add(new JLabel("Course:"));
        panel.add(courseField);
        panel.add(new JLabel("Image:"));
        panel.add(imageBtn);
        panel.add(new JLabel(""));
        panel.add(imageLabel);

        int option = JOptionPane.showConfirmDialog(this, panel, "Edit Student", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String roll = rollField.getText().trim();
            String course = courseField.getText().trim();

            if (name.isEmpty() || roll.isEmpty() || course.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }

            try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement pst = con.prepareStatement(
                         "UPDATE students SET name=?, roll_no=?, course=?, image_path=? WHERE id=?")) {
                pst.setString(1, name);
                pst.setString(2, roll);
                pst.setString(3, course);
                pst.setString(4, imagePath[0]);
                pst.setInt(5, studentId);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student updated successfully!");
                loadStudents();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
    
    private void deleteStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete!");
            return;
        }

        int studentId = Integer.parseInt(studentTable.getValueAt(selectedRow, 0).toString());
        String studentName = studentTable.getValueAt(selectedRow, 2).toString();

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete student: " + studentName + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement pst = con.prepareStatement("DELETE FROM students WHERE id=?")) {
                pst.setInt(1, studentId);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student deleted successfully!");
                loadStudents();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
    
    private void viewAttendance() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student first!");
            return;
        }

        int studentId = Integer.parseInt(studentTable.getValueAt(selectedRow, 0).toString());
        String studentName = studentTable.getValueAt(selectedRow, 2).toString();

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pst = con.prepareStatement(
                     "SELECT a.marked_date, a.status, a.remark, u.username " +
                     "FROM attendance a JOIN users u ON a.marked_by = u.id " +
                     "WHERE a.student_id = ? ORDER BY a.marked_date DESC")) {
            
            pst.setInt(1, studentId);
            ResultSet rs = pst.executeQuery();
            
            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Date");
            model.addColumn("Status");
            model.addColumn("Remark");
            model.addColumn("Marked By");
            
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("marked_date"));
                row.add(rs.getString("status"));
                row.add(rs.getString("remark"));
                row.add(rs.getString("username"));
                model.addRow(row);
            }
            
            JTable attendanceTable = new JTable(model);
            attendanceTable.setFillsViewportHeight(true);
            
            JScrollPane sp = new JScrollPane(attendanceTable);
            sp.setPreferredSize(new Dimension(600, 400));
            
            JOptionPane.showMessageDialog(this, sp, 
                    "Attendance Records for " + studentName, JOptionPane.PLAIN_MESSAGE);
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
    
    private void viewStatistics() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student first!");
            return;
        }

        int studentId = Integer.parseInt(studentTable.getValueAt(selectedRow, 0).toString());
        String studentName = studentTable.getValueAt(selectedRow, 2).toString();

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pst = con.prepareStatement(
                     "SELECT status, COUNT(*) as count FROM attendance " +
                     "WHERE student_id = ? GROUP BY status")) {
            
            pst.setInt(1, studentId);
            ResultSet rs = pst.executeQuery();
            
            int present = 0, absent = 0, late = 0, total = 0;
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("count");
                switch (status) {
                    case "P": present = count; break;
                    case "A": absent = count; break;
                    case "L": late = count; break;
                }
                total += count;
            }
            double attendancePercentage = total > 0 ? (double) (present + late) / total * 100 : 0;
            
            String stats = String.format(
                "<html><body style='font-family: Segoe UI; font-size: 14px;'>" +
                "<h2>Attendance Statistics for %s</h2>" +
                "<table border='0' cellpadding='5'>" +
                "<tr><td><b>Total Classes:</b></td><td>%d</td></tr>" +
                "<tr><td><b>Present:</b></td><td>%d</td></tr>" +
                "<tr><td><b>Absent:</b></td><td>%d</td></tr>" +
                "<tr><td><b>Late:</b></td><td>%d</td></tr>" +
                "<tr><td><b>Attendance Percentage:</b></td><td>%.2f%%</td></tr>" +
                "</table></body></html>",
                studentName, total, present, absent, late, attendancePercentage
            );
            
            JLabel statsLabel = new JLabel(stats);
            statsLabel.setPreferredSize(new Dimension(400, 200));
            JOptionPane.showMessageDialog(this, statsLabel, 
                    "Attendance Statistics - " + studentName, JOptionPane.PLAIN_MESSAGE);
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // ==================== NEW: Search Function ====================
    private void searchStudent() {
        String keyword = JOptionPane.showInputDialog(this, "Enter Name / Roll No / Course to search:");
        if (keyword == null) return; // cancelled
        if (keyword.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter something to search!");
            return;
        }

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pst = con.prepareStatement(
                     "SELECT id, name, roll_no, course, image_path, date_added FROM students " +
                     "WHERE name LIKE ? OR roll_no LIKE ? OR course LIKE ? ORDER BY name")) {

            String pattern = "%" + keyword.trim() + "%";
            pst.setString(1, pattern);
            pst.setString(2, pattern);
            pst.setString(3, pattern);

            ResultSet rs = pst.executeQuery();

            DefaultTableModel model = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int r, int c) { return false; }
            };
            model.addColumn("ID");
            model.addColumn("Image");
            model.addColumn("Name");
            model.addColumn("Roll No");
            model.addColumn("Course");
            model.addColumn("Date Added");

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(String.valueOf(rs.getInt("id")));
                String imagePath = rs.getString("image_path");
                if (imagePath != null && !imagePath.isEmpty()) {
                    ImageIcon icon = new ImageIcon(new ImageIcon(imagePath).getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH));
                    row.add(icon);
                } else {
                    row.add("No Image");
                }
                row.add(rs.getString("name"));
                row.add(rs.getString("roll_no"));
                row.add(rs.getString("course"));
                row.add(rs.getString("date_added"));
                model.addRow(row);
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No students found matching: " + keyword);
            }
            studentTable.setModel(model);
            studentTable.setRowHeight(55); // Increase row height for images

            // Custom renderer for Image column
            studentTable.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                               boolean hasFocus, int row, int column) {
                    if (value instanceof ImageIcon) {
                        JLabel label = new JLabel((ImageIcon) value);
                        label.setHorizontalAlignment(JLabel.CENTER);
                        if (isSelected) {
                            label.setBackground(table.getSelectionBackground());
                            label.setOpaque(true);
                        }
                        return label;
                    } else {
                        return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    }
                }
            });

            // Center align ID, Roll No, Date Added
            DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
            centerRenderer.setHorizontalAlignment(JLabel.CENTER);
            studentTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
            studentTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
            studentTable.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

            // Alternate row colors
            studentTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                               boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    if (!isSelected && column != 1) { // Skip image column for background
                        c.setBackground(row % 2 == 0 ? Color.GREEN : new Color(230, 230, 250));
                    }
                    return c;
                }
            });

            // Table header color
            studentTable.getTableHeader().setBackground(new Color(100, 200, 237));
            studentTable.getTableHeader().setForeground(Color.RED);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error searching students: " + ex.getMessage());
        }
    }
    // ===============================================================

    public static void main(String[] args) {
        // Initialize database tables if they don't exist
        initializeDatabase();
        
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new StudentAttendanceGUI().setVisible(true);
        });
    }
    
    private static void initializeDatabase() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = con.createStatement()) {
            
            // Create users table if not exists
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "full_name VARCHAR(100) NOT NULL, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "password VARCHAR(100) NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
            stmt.execute(createUsersTable);
            
            // Create students table if not exists
            String createStudentsTable = "CREATE TABLE IF NOT EXISTS students (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "roll_no VARCHAR(20) NOT NULL, " +
                    "course VARCHAR(50) NOT NULL, " +
                    "image_path VARCHAR(255), " +
                    "date_added DATE DEFAULT (CURRENT_DATE))";
            stmt.execute(createStudentsTable);

            // Add image_path column if not exists (for existing tables)
            try {
                stmt.execute("ALTER TABLE students ADD COLUMN image_path VARCHAR(255)");
            } catch (SQLException e) {
                // Column might already exist, ignore
            }

            // Add date_added column if not exists (for existing tables)
            try {
                stmt.execute("ALTER TABLE students ADD COLUMN date_added DATE DEFAULT (CURRENT_DATE)");
            } catch (SQLException e) {
                // Column might already exist, ignore
            }
            
            // Create attendance table if not exists
            String createAttendanceTable = "CREATE TABLE IF NOT EXISTS attendance (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "student_id INT NOT NULL, " +
                    "status CHAR(1) NOT NULL, " +
                    "remark TEXT, " +
                    "marked_by INT NOT NULL, " +
                    "marked_date DATE NOT NULL, " +
                    "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (marked_by) REFERENCES users(id))";
            stmt.execute(createAttendanceTable);
            
            // Create default admin user if no users exist
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM users");
            if (rs.next() && rs.getInt("count") == 0) {
                stmt.execute("INSERT INTO users (full_name, username, password) VALUES " +
                        "('Administrator', 'admin', 'admin123')");
            }
            System.out.println("Database initialized successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Database initialization error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void printStudentData() {
        int selectedRow = studentTable.getSelectedRow();
        final java.util.List<String> names = new java.util.ArrayList<>();
        final java.util.List<String> rolls = new java.util.ArrayList<>();
        final java.util.List<String> courses = new java.util.ArrayList<>();
        final java.util.List<String> datesAdded = new java.util.ArrayList<>();
        final java.util.List<Image> images = new java.util.ArrayList<>();
        final java.util.List<java.util.List<String>> attendances = new java.util.ArrayList<>();
        final boolean isAllStudents = (selectedRow == -1);

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            if (isAllStudents) {
                // No student selected, print all students detailed info
                String sql = "SELECT id, name, roll_no, course, image_path, date_added FROM students ORDER BY name";
                try (Statement stmt = con.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {
                    while (rs.next()) {
                        names.add(rs.getString("name"));
                        rolls.add(rs.getString("roll_no"));
                        courses.add(rs.getString("course"));
                        datesAdded.add(rs.getString("date_added"));
                        String imagePath = rs.getString("image_path");
                        if (imagePath != null && !imagePath.isEmpty()) {
                            ImageIcon icon = new ImageIcon(imagePath);
                            images.add(icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH));
                        } else {
                            images.add(null);
                        }
                        attendances.add(null); // No attendance for all
                    }
                }
            } else {
                // Student selected, print detailed info including attendance
                int studentId = Integer.parseInt(studentTable.getValueAt(selectedRow, 0).toString());
                String studentName = studentTable.getValueAt(selectedRow, 2).toString();
                String studentRoll = studentTable.getValueAt(selectedRow, 3).toString();
                String studentCourse = studentTable.getValueAt(selectedRow, 4).toString();
                String studentDateAdded = studentTable.getValueAt(selectedRow, 5).toString();

                names.add(studentName);
                rolls.add(studentRoll);
                courses.add(studentCourse);
                datesAdded.add(studentDateAdded);
                Object imgObj = studentTable.getValueAt(selectedRow, 1);
                if (imgObj instanceof ImageIcon) {
                    images.add(((ImageIcon) imgObj).getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH));
                } else {
                    images.add(null);
                }

                java.util.List<String> attList = new java.util.ArrayList<>();
                String attendanceSql = "SELECT marked_date, status, remark FROM attendance WHERE student_id = ? ORDER BY marked_date DESC";
                try (PreparedStatement pst = con.prepareStatement(attendanceSql)) {
                    pst.setInt(1, studentId);
                    try (ResultSet rs = pst.executeQuery()) {
                        while (rs.next()) {
                            String date = rs.getString("marked_date");
                            String status = rs.getString("status");
                            String remark = rs.getString("remark");
                            attList.add(String.format("%s - %s - Remark: %s", date, status, remark));
                        }
                    }
                }
                attendances.add(attList);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage());
            return;
        }

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(new Printable() {
            public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
                if (pageIndex > 0) {
                    return NO_SUCH_PAGE;
                }

                Graphics2D g2d = (Graphics2D) graphics;
                g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

                int y = 20;
                g2d.setColor(Color.BLUE);
                g2d.setFont(new Font("Arial", Font.BOLD, 18));
                g2d.drawString("Student Attendance Report", 20, y);
                y += 40;

                for (int i = 0; i < names.size(); i++) {
                    // Draw image on left
                    Image img = images.get(i);
                    int imageX = 20;
                    int textX = 140; // Text starts after image
                    if (img != null) {
                        g2d.drawImage(img, imageX, y, null);
                    }
                    // Draw details on right
                    g2d.setColor(Color.BLACK);
                    g2d.setFont(new Font("Arial", Font.BOLD, 14));
                    g2d.drawString("Name: " + names.get(i), textX, y);
                    y += 20;
                    g2d.setColor(Color.DARK_GRAY);
                    g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                    g2d.drawString("Roll No: " + rolls.get(i), textX, y);
                    y += 20;
                    g2d.drawString("Course: " + courses.get(i), textX, y);
                    y += 20;
                    g2d.drawString("Date Added: " + datesAdded.get(i), textX, y);
                    y += 30;

                    if (!isAllStudents && attendances.get(i) != null) {
                        g2d.setColor(Color.BLUE);
                        g2d.setFont(new Font("Arial", Font.BOLD, 14));
                        g2d.drawString("Attendance Records:", textX, y);
                        y += 20;
                        g2d.setColor(Color.BLACK);
                        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                        for (String att : attendances.get(i)) {
                            g2d.drawString(att, textX + 20, y);
                            y += 15;
                        }
                        y += 20;
                    }
                }

                return PAGE_EXISTS;
            }
        });

        if (job.printDialog()) {
            try {
                job.print();
                JOptionPane.showMessageDialog(this, "Report printed successfully!");
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Error printing: " + ex.getMessage());
            }
        }
    }

    private void downloadStudentData() {
        int selectedRow = studentTable.getSelectedRow();
        final boolean isAllStudents = (selectedRow == -1);
        StringBuilder report = new StringBuilder();
        report.append("Student Attendance Report\n");
        report.append("Generated on: ").append(LocalDate.now()).append("\n\n");

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            if (isAllStudents) {
                // Download all students detailed info
                String sql = "SELECT id, name, roll_no, course, date_added FROM students ORDER BY name";
                try (Statement stmt = con.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {
                    while (rs.next()) {
                        report.append("Name: ").append(rs.getString("name")).append("\n");
                        report.append("Roll No: ").append(rs.getString("roll_no")).append("\n");
                        report.append("Course: ").append(rs.getString("course")).append("\n");
                        report.append("Date Added: ").append(rs.getString("date_added")).append("\n");
                        report.append("---\n");
                    }
                }
            } else {
                // Download selected student detailed info including attendance
                int studentId = Integer.parseInt(studentTable.getValueAt(selectedRow, 0).toString());
                String studentName = studentTable.getValueAt(selectedRow, 2).toString();
                String studentRoll = studentTable.getValueAt(selectedRow, 3).toString();
                String studentCourse = studentTable.getValueAt(selectedRow, 4).toString();
                String studentDateAdded = studentTable.getValueAt(selectedRow, 5).toString();

                report.append("Name: ").append(studentName).append("\n");
                report.append("Roll No: ").append(studentRoll).append("\n");
                report.append("Course: ").append(studentCourse).append("\n");
                report.append("Date Added: ").append(studentDateAdded).append("\n");
                report.append("Attendance Records:\n");

                String attendanceSql = "SELECT marked_date, status, remark FROM attendance WHERE student_id = ? ORDER BY marked_date DESC";
                try (PreparedStatement pst = con.prepareStatement(attendanceSql)) {
                    pst.setInt(1, studentId);
                    try (ResultSet rs = pst.executeQuery()) {
                        while (rs.next()) {
                            String date = rs.getString("marked_date");
                            String status = rs.getString("status");
                            String remark = rs.getString("remark");
                            report.append("  ").append(date).append(" - ").append(status).append(" - Remark: ").append(remark).append("\n");
                        }
                    }
                }
                report.append("---\n");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage());
            return;
        }

        // Save to file
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("student_report.txt"));
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (java.io.FileWriter writer = new java.io.FileWriter(file)) {
                writer.write(report.toString());
                JOptionPane.showMessageDialog(this, "Report downloaded successfully to " + file.getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving report: " + ex.getMessage());
            }
        }
    }

    // BackgroundPanel class for setting background image
    class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel(Image image) {
            this.backgroundImage = image;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
}
