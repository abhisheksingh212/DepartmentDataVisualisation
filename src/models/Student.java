package models;

public class Student extends Person {
    private String department;
    private double grade;

    public Student(String id, String name, String department, double grade){
        super(id, name);
        this.department = department;
        this.grade = grade;
    }

    public String getDepartment(){ return department; }
    public double getGrade(){ return grade; }
}
