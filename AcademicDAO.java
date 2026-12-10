package com.studentapp;

import java.sql.*;
import java.time.LocalDate;

public class AcademicDAO {
    public void saveMarks(int studentId, String exam, String subject, double marks, double max) throws SQLException {
        if (marks < 0 || max <= 0 || marks > max) throw new IllegalArgumentException("Marks must be between 0 and maximum marks.");
        String sql = "INSERT INTO marks(student_id,exam_name,subject,marks_obtained,max_marks) VALUES(?,?,?,?,?) " +
                     "ON DUPLICATE KEY UPDATE marks_obtained=VALUES(marks_obtained), max_marks=VALUES(max_marks)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, studentId); p.setString(2, exam); p.setString(3, subject);
            p.setDouble(4, marks); p.setDouble(5, max); p.executeUpdate();
        }
    }

    public void saveAttendance(int studentId, LocalDate date, String status) throws SQLException {
        String sql = "INSERT INTO attendance(student_id,attendance_date,status) VALUES(?,?,?) " +
                     "ON DUPLICATE KEY UPDATE status=VALUES(status)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, studentId); p.setDate(2, Date.valueOf(date)); p.setString(3, status); p.executeUpdate();
        }
    }

    public String report(int studentId) throws SQLException {
        StringBuilder out = new StringBuilder();
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement p = c.prepareStatement(
                    "SELECT exam_name,subject,marks_obtained,max_marks FROM marks WHERE student_id=? ORDER BY exam_name,subject")) {
                p.setInt(1, studentId);
                try (ResultSet r = p.executeQuery()) {
                    out.append("MARKS\n");
                    while (r.next()) out.append(String.format("%s | %s | %.2f / %.2f%n",
                        r.getString(1), r.getString(2), r.getDouble(3), r.getDouble(4)));
                }
            }
            try (PreparedStatement p = c.prepareStatement(
                    "SELECT COUNT(*) total, SUM(status='PRESENT') present FROM attendance WHERE student_id=?")) {
                p.setInt(1, studentId);
                try (ResultSet r = p.executeQuery()) {
                    if (r.next()) {
                        int total = r.getInt("total"), present = r.getInt("present");
                        double pct = total == 0 ? 0 : present * 100.0 / total;
                        out.append(String.format("%nATTENDANCE: %d/%d days (%.2f%%)%n", present, total, pct));
                    }
                }
            }
        }
        return out.toString();
    }
}
