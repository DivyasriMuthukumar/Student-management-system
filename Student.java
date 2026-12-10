package com.studentapp;

public class Student {
    private int id;
    private String rollNo, fullName, department, email, phone;
    private int yearOfStudy;

    public Student(int id, String rollNo, String fullName, String department,
                   String email, String phone, int yearOfStudy) {
        this.id = id; this.rollNo = rollNo; this.fullName = fullName;
        this.department = department; this.email = email; this.phone = phone;
        this.yearOfStudy = yearOfStudy;
    }
    public int getId() { return id; }
    public String getRollNo() { return rollNo; }
    public String getFullName() { return fullName; }
    public String getDepartment() { return department; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public int getYearOfStudy() { return yearOfStudy; }
}
