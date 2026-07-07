package model;
public class Employee{
private int employeeId;private String name,department,designation,email,phone;private double basicSalary;
public Employee(){}
public Employee(int employeeId,String name,String department,String designation,String email,String phone,double basicSalary){
this.employeeId=employeeId;this.name=name;this.department=department;this.designation=designation;this.email=email;this.phone=phone;this.basicSalary=basicSalary;}
public int getEmployeeId(){return employeeId;} public void setEmployeeId(int v){employeeId=v;}
public String getName(){return name;} public void setName(String v){name=v;}
public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
public String getDesignation(){return designation;} public void setDesignation(String v){designation=v;}
public String getEmail(){return email;} public void setEmail(String v){email=v;}
public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
public double getBasicSalary(){return basicSalary;} public void setBasicSalary(double v){basicSalary=v;}
}