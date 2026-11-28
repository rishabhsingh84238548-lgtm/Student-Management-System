import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Swing interface for managing student records stored in MySQL. */
public class AppGUI extends JFrame implements ActionListener {
    private final JTextField studentIdField = new JTextField(12);
    private final JTextField firstNameField = new JTextField(12);
    private final JTextField lastNameField = new JTextField(12);
    private final JTextField majorField = new JTextField(12);
    private final JTextField phoneField = new JTextField(12);
    private final JTextField gpaField = new JTextField(12);
    private final JTextField dobField = new JTextField(12);

    private final JButton addButton = new JButton("Add");
    private final JButton displayButton = new JButton("Display All");
    private final JButton sortButton = new JButton("Sort");
    private final JButton searchButton = new JButton("Search");
    private final JButton modifyButton = new JButton("Modify");
    private final JButton deleteButton = new JButton("Delete");

    private static final String SELECT_COLUMNS = "Student_ID, first_name, last_name, major, Phone, GPA, DOB";

    public AppGUI() {
        super("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        addField(form, "Student ID:", studentIdField);
        addField(form, "First Name:", firstNameField);
        addField(form, "Last Name:", lastNameField);
        addField(form, "Major:", majorField);
        addField(form, "Phone:", phoneField);
        addField(form, "GPA:", gpaField);
        addField(form, "Date of Birth (yyyy-mm-dd):", dobField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        JButton[] buttons = {addButton, displayButton, sortButton, searchButton, modifyButton, deleteButton};
        for (JButton button : buttons) {
            button.addActionListener(this);
            actions.add(button);
        }
        add(form, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        setBorderLayoutPadding();
        pack();
        setLocationRelativeTo(null);
    }

    private void setBorderLayoutPadding() {
        ((JPanel) getContentPane().getComponent(0)).setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        ((JPanel) getContentPane().getComponent(1)).setBorder(BorderFactory.createEmptyBorder(4, 12, 12, 12));
    }

    private void addField(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        Object source = event.getSource();
        try {
            if (source == addButton) addStudent();
            else if (source == displayButton) displayStudents(SELECT_COLUMNS, null, null);
            else if (source == sortButton) sortStudents();
            else if (source == searchButton) searchStudents();
            else if (source == modifyButton) modifyStudent();
            else if (source == deleteButton) deleteStudent();
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void addStudent() throws SQLException {
        String id = studentIdField.getText().trim();
        String first = firstNameField.getText().trim();
        String last = lastNameField.getText().trim();
        String major = majorField.getText().trim();
        String phone = phoneField.getText().trim();
        String gpa = gpaField.getText().trim();
        String dob = dobField.getText().trim();
        if (id.isEmpty() || first.isEmpty() || last.isEmpty() || major.isEmpty() || gpa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student ID, names, major and GPA are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String sql = "INSERT INTO sdata (Student_ID, first_name, last_name, major, Phone, GPA, DOB) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = new dbConnect().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            statement.setString(2, first);
            statement.setString(3, last);
            statement.setString(4, major);
            statement.setString(5, phone);
            statement.setString(6, gpa);
            statement.setString(7, dob);
            statement.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student added successfully.");
            clearFields();
        }
    }

    private void displayStudents(String sql, String parameter, String title) throws SQLException {
        try (Connection connection = new dbConnect().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (parameter != null) statement.setString(1, parameter);
            try (ResultSet resultSet = statement.executeQuery()) {
                JTable table = new JTable(new Table().buildTableModel(resultSet));
                table.setAutoCreateRowSorter(true);
                JScrollPane scrollPane = new JScrollPane(table);
                scrollPane.setPreferredSize(new Dimension(850, 300));
                JOptionPane.showMessageDialog(this, scrollPane, title == null ? "Student Records" : title, JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void sortStudents() throws SQLException {
        String[] options = {"First Name", "Last Name", "Major"};
        int choice = JOptionPane.showOptionDialog(this, "Sort students by:", "Sort", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        String column;
        if (choice == 0) column = "first_name";
        else if (choice == 1) column = "last_name";
        else if (choice == 2) column = "major";
        else return;
        displayStudents("SELECT " + SELECT_COLUMNS + " FROM sdata ORDER BY " + column, null, "Sorted Students");
    }

    private void searchStudents() throws SQLException {
        String[] options = {"Student ID", "Last Name", "Major"};
        int choice = JOptionPane.showOptionDialog(this, "Search students by:", "Search", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        String column;
        if (choice == 0) column = "Student_ID";
        else if (choice == 1) column = "last_name";
        else if (choice == 2) column = "major";
        else return;
        String term = JOptionPane.showInputDialog(this, "Enter search term:");
        if (term == null) return;
        displayStudents("SELECT " + SELECT_COLUMNS + " FROM sdata WHERE " + column + " LIKE ?", "%" + term.trim() + "%", "Search Results");
    }

    private void modifyStudent() throws SQLException {
        String id = JOptionPane.showInputDialog(this, "Enter Student ID to modify:");
        if (id == null || id.trim().isEmpty()) return;
        String[] labels = {"First Name", "Last Name", "Major", "Phone", "GPA", "Date of Birth"};
        String[] columns = {"first_name", "last_name", "major", "Phone", "GPA", "DOB"};
        int choice = JOptionPane.showOptionDialog(this, "Select field to modify:", "Modify Student", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, labels, labels[0]);
        if (choice < 0) return;
        String newValue = JOptionPane.showInputDialog(this, "Enter new value:");
        if (newValue == null) return;
        String sql = "UPDATE sdata SET " + columns[choice] + " = ? WHERE Student_ID = ?";
        try (Connection connection = new dbConnect().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newValue.trim());
            statement.setString(2, id.trim());
            int updated = statement.executeUpdate();
            JOptionPane.showMessageDialog(this, updated > 0 ? "Student updated successfully." : "Student not found.");
        }
    }

    private void deleteStudent() throws SQLException {
        String id = JOptionPane.showInputDialog(this, "Enter Student ID to delete:");
        if (id == null || id.trim().isEmpty()) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Delete student " + id.trim() + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try (Connection connection = new dbConnect().getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM sdata WHERE Student_ID = ?")) {
            statement.setString(1, id.trim());
            int deleted = statement.executeUpdate();
            JOptionPane.showMessageDialog(this, deleted > 0 ? "Student deleted successfully." : "Student not found.");
        }
    }

    private void clearFields() {
        studentIdField.setText(""); firstNameField.setText(""); lastNameField.setText("");
        majorField.setText(""); phoneField.setText(""); gpaField.setText(""); dobField.setText("");
    }

    private void showDatabaseError(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Could not complete the database operation. Check that MySQL is running, the studata database is imported, and DB_USER/DB_PASSWORD are correct.\n\nDetails: " + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
