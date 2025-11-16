package gui;

import database.StudentDAO;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Student;

public class StudentForm extends JFrame {
    private JTextField nameField, courseField, searchField;
    private JButton addButton, updateButton, deleteButton, clearButton, searchButton;
    private JTable table;
    private DefaultTableModel model;
    private final StudentDAO studentDAO;
    private int selectedStudentId = -1;

    // Year buttons panel and buttons
    private JPanel yearButtonPanel;
    private JButton btn1stYear, btn2ndYear, btn3rdYear, btn4thYear, btnGraduate;
    private String selectedYear = "1st Year"; // default selected year

    public StudentForm() {
        setTitle("Student Management System");
        setSize(750, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        studentDAO = new StudentDAO();
        initComponents();
        loadStudents();
        setVisible(true);
    }

    private void initComponents() {
        // ===== Form Panel =====
        JPanel formPanel = new JPanel();
        formPanel.setBorder(BorderFactory.createTitledBorder("Student Details"));

        JLabel nameLabel = new JLabel("Name:");
        JLabel courseLabel = new JLabel("Course:");
        JLabel yearLabel = new JLabel("Year Level:");

        nameField = new JTextField(10);
        courseField = new JTextField(10);

        // Create Year Buttons
        yearButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        btn1stYear = createYearButton("1st Year");
        btn2ndYear = createYearButton("2nd Year");
        btn3rdYear = createYearButton("3rd Year");
        btn4thYear = createYearButton("4th Year");
        btnGraduate = createYearButton("Graduate");

        yearButtonPanel.add(btn1stYear);
        yearButtonPanel.add(btn2ndYear);
        yearButtonPanel.add(btn3rdYear);
        yearButtonPanel.add(btn4thYear);
        yearButtonPanel.add(btnGraduate);

        highlightSelectedYearByName(selectedYear); // initial highlight

        // Layout for form panel using GroupLayout
        GroupLayout layout = new GroupLayout(formPanel);
        formPanel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);

        layout.setHorizontalGroup(
                layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                .addComponent(nameLabel)
                                .addComponent(courseLabel)
                                .addComponent(yearLabel))
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                .addComponent(nameField)
                                .addComponent(courseField)
                                .addComponent(yearButtonPanel)));

        layout.setVerticalGroup(
                layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                .addComponent(nameLabel)
                                .addComponent(nameField))
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                .addComponent(courseLabel)
                                .addComponent(courseField))
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                .addComponent(yearLabel)
                                .addComponent(yearButtonPanel)));

        // ===== Search Panel =====
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        searchField = new JTextField(20);
        searchButton = new JButton("Search");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        // ===== Button Panel =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Clear");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // ===== Table =====
        model = new DefaultTableModel(new String[] { "ID", "Name", "Course", "Year" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);

        // ===== Listeners =====

        // Year buttons listener: select year and highlight
        ActionListener yearButtonListener = e -> {
            JButton clickedButton = (JButton) e.getSource();
            selectedYear = clickedButton.getText();
            highlightSelectedYearByName(selectedYear);
        };
        btn1stYear.addActionListener(yearButtonListener);
        btn2ndYear.addActionListener(yearButtonListener);
        btn3rdYear.addActionListener(yearButtonListener);
        btn4thYear.addActionListener(yearButtonListener);
        btnGraduate.addActionListener(yearButtonListener);

        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearForm());
        searchButton.addActionListener(e -> searchStudents(searchField.getText().trim()));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                selectedStudentId = (int) model.getValueAt(row, 0);
                nameField.setText(model.getValueAt(row, 1).toString());
                courseField.setText(model.getValueAt(row, 2).toString());
                String year = model.getValueAt(row, 3).toString();

                selectedYear = year;
                highlightSelectedYearByName(year);
            }
        });

        // ===== Main Layout =====
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        setLayout(new BorderLayout(20, 20));
        add(formPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    // Helper: create year buttons with uniform style
    private JButton createYearButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(null);
        btn.setPreferredSize(new Dimension(90, 25));
        return btn;
    }

    // Highlight the selected year button based on name, using switch
    private void highlightSelectedYearByName(String yearName) {
        // Reset all buttons style
        resetYearButtonsStyle();

        JButton buttonToHighlight = null;

        switch (yearName) {
            case "1st Year" -> buttonToHighlight = btn1stYear;
            case "2nd Year" -> buttonToHighlight = btn2ndYear;
            case "3rd Year" -> buttonToHighlight = btn3rdYear;
            case "4th Year" -> buttonToHighlight = btn4thYear;
            case "Graduate" -> buttonToHighlight = btnGraduate;
            default -> {
            } // no highlight
        }

        if (buttonToHighlight != null) {
            buttonToHighlight.setBackground(Color.BLUE);
            buttonToHighlight.setForeground(Color.WHITE);
        }
    }

    private void resetYearButtonsStyle() {
        JButton[] buttons = { btn1stYear, btn2ndYear, btn3rdYear, btn4thYear, btnGraduate };
        for (JButton btn : buttons) {
            btn.setBackground(null);
            btn.setForeground(Color.BLACK);
        }
    }

    private void loadStudents() {
        model.setRowCount(0);
        List<Student> students = studentDAO.getAllStudents();
        for (Student s : students) {
            model.addRow(new Object[] { s.getId(), s.getName(), s.getCourse(), s.getYear() });
        }
    }

    private void searchStudents(String keyword) {
        model.setRowCount(0);
        List<Student> students = studentDAO.getAllStudents();
        for (Student s : students) {
            if (s.getName().toLowerCase().contains(keyword.toLowerCase()) ||
                    s.getCourse().toLowerCase().contains(keyword.toLowerCase()) ||
                    s.getYear().toLowerCase().contains(keyword.toLowerCase())) {
                model.addRow(new Object[] { s.getId(), s.getName(), s.getCourse(), s.getYear() });
            }
        }
    }

    private void addStudent() {
        String name = nameField.getText().trim();
        String course = courseField.getText().trim();
        String year = selectedYear;

        if (name.isEmpty() || course.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Student student = new Student();
        student.setName(name);
        student.setCourse(course);
        student.setYear(year);

        if (studentDAO.addStudent(student)) {
            JOptionPane.showMessageDialog(this, "Student added successfully!");
            loadStudents();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add student", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStudent() {
        if (selectedStudentId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to update", "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = nameField.getText().trim();
        String course = courseField.getText().trim();
        String year = selectedYear;

        if (name.isEmpty() || course.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Student student = new Student(selectedStudentId, name, course, year);
        if (studentDAO.updateStudent(student)) {
            JOptionPane.showMessageDialog(this, "Student updated successfully!");
            loadStudents();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update student", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteStudent() {
        if (selectedStudentId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete", "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this student?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (studentDAO.deleteStudent(selectedStudentId)) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully!");
                loadStudents();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete student", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        nameField.setText("");
        courseField.setText("");
        selectedYear = "1st Year";
        highlightSelectedYearByName(selectedYear);
        selectedStudentId = -1;
        table.clearSelection();
        searchField.setText("");
        loadStudents();
    }

    // Main method for quick testing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentForm());
    }
}
