package sms;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public List<Student> getStudents(String keyword) throws SQLException {
        List<Student> list = new ArrayList<>();
        String search = keyword == null ? "" : keyword.trim();

        String sql = search.isEmpty()
                ? "SELECT id, roll_no, full_name, email, phone, course, semester FROM students ORDER BY roll_no"
                : "SELECT id, roll_no, full_name, email, phone, course, semester FROM students "
                + "WHERE roll_no LIKE ? OR full_name LIKE ? ORDER BY roll_no";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!search.isEmpty()) {
                ps.setString(1, "%" + search + "%");
                ps.setString(2, "%" + search + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Student(
                            rs.getInt("id"),
                            rs.getString("roll_no"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("course"),
                            rs.getInt("semester")
                    ));
                }
            }
        }
        return list;
    }

    public void addStudent(Student s) throws SQLException {
        String sql = "INSERT INTO students (roll_no, full_name, email, phone, course, semester) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getRollNo());
            ps.setString(2, s.getFullName());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getPhone());
            ps.setString(5, s.getCourse());
            ps.setInt(6, s.getSemester());
            ps.executeUpdate();
        }
    }

    public void updateStudent(Student s) throws SQLException {
        String sql = "UPDATE students SET roll_no=?, full_name=?, email=?, phone=?, course=?, semester=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getRollNo());
            ps.setString(2, s.getFullName());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getPhone());
            ps.setString(5, s.getCourse());
            ps.setInt(6, s.getSemester());
            ps.setInt(7, s.getId());
            ps.executeUpdate();
        }
    }

    public void deleteStudent(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void addAttendance(int studentId, String dateText, String subject, String status) throws SQLException {
        String sql = "INSERT INTO attendance (student_id, attendance_date, subject, status) VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE status = VALUES(status)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setDate(2, Date.valueOf(dateText));
            ps.setString(3, subject);
            ps.setString(4, status);
            ps.executeUpdate();
        }
    }

    public List<Object[]> getAttendanceRows() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT s.roll_no, s.full_name, a.attendance_date, a.subject, a.status "
                + "FROM attendance a JOIN students s ON s.id = a.student_id "
                + "ORDER BY a.attendance_date DESC, s.roll_no";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getString("roll_no"),
                        rs.getString("full_name"),
                        rs.getString("attendance_date"),
                        rs.getString("subject"),
                        rs.getString("status")
                });
            }
        }
        return rows;
    }

    public void saveMarks(int studentId, String subject, double obtained, double maxMarks) throws SQLException {
        String sql = "INSERT INTO marks (student_id, subject, marks_obtained, max_marks, exam_type) "
                + "VALUES (?, ?, ?, ?, 'Semester') "
                + "ON DUPLICATE KEY UPDATE marks_obtained = VALUES(marks_obtained), max_marks = VALUES(max_marks)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, subject);
            ps.setDouble(3, obtained);
            ps.setDouble(4, maxMarks);
            ps.executeUpdate();
        }
    }

    public List<Object[]> getMarksRows() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT s.roll_no, s.full_name, m.subject, m.marks_obtained, m.max_marks "
                + "FROM marks m JOIN students s ON s.id = m.student_id "
                + "ORDER BY s.roll_no, m.subject";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                double marks = rs.getDouble("marks_obtained");
                double max = rs.getDouble("max_marks");
                double percent = max > 0 ? (marks / max) * 100.0 : 0;
                rows.add(new Object[]{
                        rs.getString("roll_no"),
                        rs.getString("full_name"),
                        rs.getString("subject"),
                        marks,
                        max,
                        String.format("%.1f%%", percent)
                });
            }
        }
        return rows;
    }
}
