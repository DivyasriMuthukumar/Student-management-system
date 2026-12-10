package com.studentapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    public List<Student> findAll(String keyword) throws SQLException {
        String sql = "SELECT * FROM students WHERE roll_no LIKE ? OR full_name LIKE ? OR department LIKE ? ORDER BY student_id DESC";
        List<Student> students = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern); ps.setString(2, pattern); ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) students.add(map(rs));
            }
        }
        return students;
    }

    public void insert(Student s) throws SQLException {
        String sql = "INSERT INTO students(roll_no,full_name,department,email,phone,year_of_study) VALUES(?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, s); ps.executeUpdate();
        }
    }

    public void update(int id, Student s) throws SQLException {
        String sql = "UPDATE students SET roll_no=?,full_name=?,department=?,email=?,phone=?,year_of_study=? WHERE student_id=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, s); ps.setInt(7, id); ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE student_id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }

    private void bind(PreparedStatement ps, Student s) throws SQLException {
        ps.setString(1, s.getRollNo()); ps.setString(2, s.getFullName());
        ps.setString(3, s.getDepartment()); ps.setString(4, s.getEmail());
        ps.setString(5, s.getPhone()); ps.setInt(6, s.getYearOfStudy());
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(rs.getInt("student_id"), rs.getString("roll_no"),
            rs.getString("full_name"), rs.getString("department"),
            rs.getString("email"), rs.getString("phone"), rs.getInt("year_of_study"));
    }
}
