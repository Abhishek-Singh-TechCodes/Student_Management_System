package sms;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main extends JFrame {
    private final StudentDAO dao = new StudentDAO();

    // Student form fields
    private final JTextField rollField = new JTextField(12);
    private final JTextField nameField = new JTextField(15);
    private final JTextField emailField = new JTextField(15);
    private final JTextField phoneField = new JTextField(12);
    private final JTextField courseField = new JTextField(10);
    private final JTextField semField = new JTextField(5);
    private final JTextField searchField = new JTextField(16);

    private final DefaultTableModel studentModel = new DefaultTableModel(
            new String[]{"ID", "Roll No", "Name", "Email", "Phone", "Course", "Sem"}, 0);
    private final JTable studentTable = new JTable(studentModel);
    private List<Student> studentList = new ArrayList<>();
    private int selectedStudentId = -1;

    // Attendance fields
    private final JComboBox<Student> attStudentBox = new JComboBox<>();
    private final JTextField attDateField = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField attSubjectField = new JTextField(12);
    private final JComboBox<String> attStatusBox = new JComboBox<>(new String[]{"Present", "Absent"});
    private final DefaultTableModel attModel = new DefaultTableModel(
            new String[]{"Roll No", "Name", "Date", "Subject", "Status"}, 0);

    // Marks fields
    private final JComboBox<Student> markStudentBox = new JComboBox<>();
    private final JTextField markSubjectField = new JTextField(12);
    private final JTextField markObtainedField = new JTextField(6);
    private final JTextField markMaxField = new JTextField("100", 6);
    private final DefaultTableModel markModel = new DefaultTableModel(
            new String[]{"Roll No", "Name", "Subject", "Marks", "Max Marks", "Percentage"}, 0);

    public Main() {
        super("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 580);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Students", createStudentsTab());
        tabs.addTab("Attendance", createAttendanceTab());
        tabs.addTab("Marks", createMarksTab());
        add(tabs);

        refreshAllData();
    }

    private JPanel createStudentsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Student Details"));
        form.add(new JLabel("Roll No:"));
        form.add(rollField);
        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Course:"));
        form.add(courseField);
        form.add(new JLabel("Semester:"));
        form.add(semField);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton searchBtn = new JButton("Search");
        JButton allBtn = new JButton("Show All");

        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        clearBtn.addActionListener(e -> clearStudentForm());
        searchBtn.addActionListener(e -> loadStudents(searchField.getText()));
        allBtn.addActionListener(e -> {
            searchField.setText("");
            loadStudents("");
        });

        btnBar.add(addBtn);
        btnBar.add(updateBtn);
        btnBar.add(deleteBtn);
        btnBar.add(clearBtn);
        btnBar.add(new JLabel("   Search:"));
        btnBar.add(searchField);
        btnBar.add(searchBtn);
        btnBar.add(allBtn);

        JPanel top = new JPanel(new BorderLayout(4, 4));
        top.add(form, BorderLayout.CENTER);
        top.add(btnBar, BorderLayout.SOUTH);

        studentTable.setDefaultEditor(Object.class, null);
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillStudentFormFromRow();
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAttendanceTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout(4, 4));
        top.setBorder(BorderFactory.createTitledBorder("Mark Attendance"));

        JPanel fields = new JPanel(new GridLayout(2, 4, 8, 6));
        fields.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        fields.add(new JLabel("Student:"));
        fields.add(attStudentBox);
        fields.add(new JLabel("Date (YYYY-MM-DD):"));
        fields.add(attDateField);
        fields.add(new JLabel("Subject:"));
        fields.add(attSubjectField);
        fields.add(new JLabel("Status:"));
        fields.add(attStatusBox);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton saveBtn = new JButton("Save Attendance");
        saveBtn.addActionListener(e -> saveAttendance());
        actions.add(saveBtn);

        top.add(fields, BorderLayout.CENTER);
        top.add(actions, BorderLayout.SOUTH);

        JTable table = new JTable(attModel);
        table.setDefaultEditor(Object.class, null);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMarksTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout(4, 4));
        top.setBorder(BorderFactory.createTitledBorder("Enter Marks"));

        JPanel fields = new JPanel(new GridLayout(2, 4, 8, 6));
        fields.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        fields.add(new JLabel("Student:"));
        fields.add(markStudentBox);
        fields.add(new JLabel("Subject:"));
        fields.add(markSubjectField);
        fields.add(new JLabel("Marks:"));
        fields.add(markObtainedField);
        fields.add(new JLabel("Out of:"));
        fields.add(markMaxField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton saveBtn = new JButton("Save Marks");
        saveBtn.addActionListener(e -> saveMarks());
        actions.add(saveBtn);

        top.add(fields, BorderLayout.CENTER);
        top.add(actions, BorderLayout.SOUTH);

        JTable table = new JTable(markModel);
        table.setDefaultEditor(Object.class, null);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void refreshAllData() {
        if (!loadStudents("")) {
            return;
        }
        loadAttendance();
        loadMarks();
    }

    private boolean loadStudents(String keyword) {
        try {
            studentList = dao.getStudents(keyword);
            studentModel.setRowCount(0);
            attStudentBox.removeAllItems();
            markStudentBox.removeAllItems();

            for (Student s : studentList) {
                studentModel.addRow(new Object[]{
                        s.getId(), s.getRollNo(), s.getFullName(),
                        s.getEmail(), s.getPhone(), s.getCourse(), s.getSemester()
                });
                attStudentBox.addItem(s);
                markStudentBox.addItem(s);
            }
            return true;
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage()
                    + "\n\nMake sure db.properties has your MySQL password and database/schema.sql has been run.");
            return false;
        }
    }

    private void loadAttendance() {
        try {
            attModel.setRowCount(0);
            for (Object[] row : dao.getAttendanceRows()) {
                attModel.addRow(row);
            }
        } catch (SQLException ex) {
            showError("Could not load attendance: " + ex.getMessage());
        }
    }

    private void loadMarks() {
        try {
            markModel.setRowCount(0);
            for (Object[] row : dao.getMarksRows()) {
                markModel.addRow(row);
            }
        } catch (SQLException ex) {
            showError("Could not load marks: " + ex.getMessage());
        }
    }

    private void fillStudentFormFromRow() {
        int row = studentTable.getSelectedRow();
        if (row < 0 || row >= studentList.size()) {
            return;
        }
        Student s = studentList.get(row);
        selectedStudentId = s.getId();
        rollField.setText(s.getRollNo());
        nameField.setText(s.getFullName());
        emailField.setText(s.getEmail());
        phoneField.setText(s.getPhone());
        courseField.setText(s.getCourse());
        semField.setText(String.valueOf(s.getSemester()));
    }

    private Student readStudentFromForm(int id) {
        String roll = rollField.getText().trim();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String course = courseField.getText().trim();
        String semText = semField.getText().trim();

        if (roll.isEmpty() || name.isEmpty() || email.isEmpty() || phone.isEmpty() || course.isEmpty() || semText.isEmpty()) {
            showError("Please fill all student fields.");
            return null;
        }
        if (!email.contains("@")) {
            showError("Please enter a valid email.");
            return null;
        }
        int sem;
        try {
            sem = Integer.parseInt(semText);
        } catch (NumberFormatException e) {
            showError("Semester must be a number.");
            return null;
        }
        return new Student(id, roll, name, email, phone, course, sem);
    }

    private void addStudent() {
        Student s = readStudentFromForm(0);
        if (s == null) return;
        try {
            dao.addStudent(s);
            clearStudentForm();
            refreshAllData();
            JOptionPane.showMessageDialog(this, "Student added.");
        } catch (SQLException ex) {
            showError("Could not add student: " + ex.getMessage());
        }
    }

    private void updateStudent() {
        if (selectedStudentId <= 0) {
            showError("Select a student row first.");
            return;
        }
        Student s = readStudentFromForm(selectedStudentId);
        if (s == null) return;
        try {
            dao.updateStudent(s);
            clearStudentForm();
            refreshAllData();
            JOptionPane.showMessageDialog(this, "Student updated.");
        } catch (SQLException ex) {
            showError("Could not update student: " + ex.getMessage());
        }
    }

    private void deleteStudent() {
        if (selectedStudentId <= 0) {
            showError("Select a student row to delete.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Delete selected student?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            dao.deleteStudent(selectedStudentId);
            clearStudentForm();
            refreshAllData();
        } catch (SQLException ex) {
            showError("Could not delete student: " + ex.getMessage());
        }
    }

    private void saveAttendance() {
        Student s = (Student) attStudentBox.getSelectedItem();
        if (s == null) {
            showError("Add a student first.");
            return;
        }
        String date = attDateField.getText().trim();
        String subject = attSubjectField.getText().trim();
        if (date.isEmpty() || subject.isEmpty()) {
            showError("Enter date and subject.");
            return;
        }
        try {
            dao.addAttendance(s.getId(), date, subject, (String) attStatusBox.getSelectedItem());
            loadAttendance();
        } catch (Exception ex) {
            showError("Could not save attendance (check YYYY-MM-DD format): " + ex.getMessage());
        }
    }

    private void saveMarks() {
        Student s = (Student) markStudentBox.getSelectedItem();
        if (s == null) {
            showError("Add a student first.");
            return;
        }
        String subject = markSubjectField.getText().trim();
        if (subject.isEmpty()) {
            showError("Enter subject name.");
            return;
        }
        try {
            double marks = Double.parseDouble(markObtainedField.getText().trim());
            double max = Double.parseDouble(markMaxField.getText().trim());
            if (max <= 0 || marks < 0 || marks > max) {
                showError("Marks must be between 0 and " + max + ".");
                return;
            }
            dao.saveMarks(s.getId(), subject, marks, max);
            markObtainedField.setText("");
            loadMarks();
        } catch (NumberFormatException e) {
            showError("Enter valid numeric marks.");
        } catch (SQLException ex) {
            showError("Could not save marks: " + ex.getMessage());
        }
    }

    private void clearStudentForm() {
        selectedStudentId = -1;
        rollField.setText("");
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        courseField.setText("");
        semField.setText("");
        studentTable.clearSelection();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
