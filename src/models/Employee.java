package models;

public class Employee extends Person {
    private String role;
    private double salary;
    private String department;

    public Employee(String id, String name, String role, double salary, String department){
        super(id, name);
        this.role = role;
        this.salary = salary;
        this.department = department;
    }

    public String getRole(){ return role; }
    public double getSalary(){ return salary; }
    public String getDepartment(){ return department; }
}
