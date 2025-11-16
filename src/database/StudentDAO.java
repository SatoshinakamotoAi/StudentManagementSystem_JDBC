package database;

import model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Student s = new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getString("year"));
                list.add(s);
            }
        } catch (SQLException ex) {
            System.err.println("Error fetching students: " + ex.getMessage());
        }
        return list;
    }

    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (name, course, year) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, student.getName());
            stmt.setString(2, student.getCourse());
            stmt.setString(3, student.getYear());
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException ex) {
            System.err.println("Error adding student: " + ex.getMessage());
        }
        return false;
    }

    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET name=?, course=?, year=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, student.getName());
            stmt.setString(2, student.getCourse());
            stmt.setString(3, student.getYear());
            stmt.setInt(4, student.getId());
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException ex) {
            System.err.println("Error updating student: " + ex.getMessage());
        }
        return false;
    }

    public boolean deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException ex) {
            System.err.println("Error deleting student: " + ex.getMessage());
        }
        return false;
    }
}
