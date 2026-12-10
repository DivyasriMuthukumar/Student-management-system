package com.studentapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class Main extends JFrame {
    private final StudentDAO studentDAO = new StudentDAO();
    private final AcademicDAO academicDAO = new AcademicDAO();
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Roll No", "Name", "Department", "Email", "Phone", "Year"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField search = new JTextField(18);

    public Main() {
        super("Student Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(1000, 620);
        setLocationRelativeTo(null);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Students", studentPanel());
        tabs.addTab("Marks", marksPanel());
        tabs.addTab("Attendance", attendancePanel());
        tabs.addTab("Reports", reportPanel());
        add(tabs);
        refresh("");
    }

    private JPanel studentPanel() {
        JPanel root = new JPanel(new BorderLayout(8,8)); root.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:")); top.add(search);
        JButton find = new JButton("Search"), all = new JButton("Show All");
        top.add(find); top.add(all); root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel actions = new JPanel();
        JButton add = new JButton("Add Student"), edit = new JButton("Edit Selected"), del = new JButton("Delete Selected"), reload = new JButton("Refresh");
        actions.add(add); actions.add(edit); actions.add(del); actions.add(reload); root.add(actions, BorderLayout.SOUTH);
        find.addActionListener(e -> refresh(search.getText().trim()));
        all.addActionListener(e -> { search.setText(""); refresh(""); });
        reload.addActionListener(e -> refresh(search.getText().trim()));
        add.addActionListener(e -> studentDialog(null));
        edit.addActionListener(e -> { Student s = selectedStudent(); if (s != null) studentDialog(s); });
        del.addActionListener(e -> deleteSelected());
        return root;
    }

    private JPanel marksPanel() {
        JPanel p = new JPanel(new GridLayout(0,2,8,8)); p.setBorder(BorderFactory.createEmptyBorder(20,40,20,40));
        JTextField id = new JTextField(), exam = new JTextField(), subject = new JTextField(), marks = new JTextField(), max = new JTextField("100");
        addField(p,"Student ID",id); addField(p,"Exam name",exam); addField(p,"Subject",subject); addField(p,"Marks obtained",marks); addField(p,"Maximum marks",max);
        JButton save = new JButton("Save / Update Marks"); p.add(new JLabel()); p.add(save);
        save.addActionListener(e -> guarded(() -> {
            academicDAO.saveMarks(Integer.parseInt(id.getText().trim()), exam.getText().trim(), subject.getText().trim(),
                Double.parseDouble(marks.getText().trim()), Double.parseDouble(max.getText().trim()));
            info("Marks saved successfully.");
        }));
        return p;
    }

    private JPanel attendancePanel() {
        JPanel p = new JPanel(new GridLayout(0,2,8,8)); p.setBorder(BorderFactory.createEmptyBorder(20,40,20,40));
        JTextField id = new JTextField(), date = new JTextField(LocalDate.now().toString());
        JComboBox<String> status = new JComboBox<>(new String[]{"PRESENT","ABSENT"});
        addField(p,"Student ID",id); addField(p,"Date (YYYY-MM-DD)",date); addField(p,"Status",status);
        JButton save = new JButton("Save Attendance"); p.add(new JLabel()); p.add(save);
        save.addActionListener(e -> guarded(() -> {
            academicDAO.saveAttendance(Integer.parseInt(id.getText().trim()), LocalDate.parse(date.getText().trim()), (String)status.getSelectedItem());
            info("Attendance saved successfully.");
        }));
        return p;
    }

    private JPanel reportPanel() {
        JPanel p = new JPanel(new BorderLayout(8,8)); p.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        JPanel top = new JPanel(); JTextField id = new JTextField(10); JButton show = new JButton("Generate Report");
        top.add(new JLabel("Student ID:")); top.add(id); top.add(show); p.add(top,BorderLayout.NORTH);
        JTextArea output = new JTextArea(); output.setEditable(false); output.setFont(new Font(Font.MONOSPACED,Font.PLAIN,14));
        p.add(new JScrollPane(output),BorderLayout.CENTER);
        show.addActionListener(e -> guarded(() -> output.setText(academicDAO.report(Integer.parseInt(id.getText().trim())))));
        return p;
    }

    private void addField(JPanel p, String label, Component field) { p.add(new JLabel(label)); p.add(field); }

    private void studentDialog(Student existing) {
        JTextField roll = new JTextField(existing == null ? "" : existing.getRollNo());
        JTextField name = new JTextField(existing == null ? "" : existing.getFullName());
        JTextField dept = new JTextField(existing == null ? "" : existing.getDepartment());
        JTextField email = new JTextField(existing == null ? "" : existing.getEmail());
        JTextField phone = new JTextField(existing == null ? "" : existing.getPhone());
        JTextField year = new JTextField(existing == null ? "1" : String.valueOf(existing.getYearOfStudy()));
        JPanel form = new JPanel(new GridLayout(0,2,6,6));
        addField(form,"Roll number *",roll); addField(form,"Full name *",name); addField(form,"Department *",dept);
        addField(form,"Email",email); addField(form,"Phone",phone); addField(form,"Year (1-6)",year);
        int result = JOptionPane.showConfirmDialog(this,form,existing == null ? "Add Student" : "Edit Student",JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            if (roll.getText().isBlank() || name.getText().isBlank() || dept.getText().isBlank()) throw new IllegalArgumentException("Roll number, name and department are required.");
            int y = Integer.parseInt(year.getText().trim());
            if (y < 1 || y > 6) throw new IllegalArgumentException("Year must be between 1 and 6.");
            Student s = new Student(existing == null ? 0 : existing.getId(), roll.getText().trim(), name.getText().trim(),
                dept.getText().trim(), email.getText().trim(), phone.getText().trim(), y);
            if (existing == null) studentDAO.insert(s); else studentDAO.update(existing.getId(),s);
            refresh(search.getText().trim()); info("Student saved successfully.");
        } catch (Exception ex) { error(ex); }
    }

    private Student selectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) { info("Select a student first."); return null; }
        int id = (int)model.getValueAt(row,0);
        try { for (Student s : studentDAO.findAll("")) if (s.getId() == id) return s; }
        catch (SQLException ex) { error(ex); }
        return null;
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { info("Select a student first."); return; }
        int id = (int)model.getValueAt(row,0);
        if (JOptionPane.showConfirmDialog(this,"Delete this student and their marks/attendance?","Confirm",JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
            guarded(() -> { studentDAO.delete(id); refresh(search.getText().trim()); });
    }

    private void refresh(String keyword) {
        model.setRowCount(0);
        try {
            List<Student> list = studentDAO.findAll(keyword);
            for (Student s : list) model.addRow(new Object[]{s.getId(),s.getRollNo(),s.getFullName(),s.getDepartment(),s.getEmail(),s.getPhone(),s.getYearOfStudy()});
        } catch (SQLException ex) { error(ex); }
    }

    private void guarded(SqlTask task) {
        try { task.run(); } catch (Exception ex) { error(ex); }
    }
    private void info(String message) { JOptionPane.showMessageDialog(this,message,"Student Management",JOptionPane.INFORMATION_MESSAGE); }
    private void error(Exception ex) {
        String msg = ex.getMessage();
        if (ex instanceof SQLException && msg != null && msg.contains("Duplicate")) msg = "That roll number or exam-subject entry already exists.";
        JOptionPane.showMessageDialog(this,"Operation failed: " + msg,"Error",JOptionPane.ERROR_MESSAGE);
    }
    @FunctionalInterface private interface SqlTask { void run() throws Exception; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
