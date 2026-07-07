package dao;
import db.DBConnection;import model.Employee;import java.sql.*;import java.util.*;
public class EmployeeDAO{
private final Connection con=DBConnection.getConnection();
public boolean addEmployee(Employee e){try{PreparedStatement ps=con.prepareStatement("INSERT INTO employee(name,department,designation,email,phone,basic_salary) VALUES(?,?,?,?,?,?)");ps.setString(1,e.getName());ps.setString(2,e.getDepartment());ps.setString(3,e.getDesignation());ps.setString(4,e.getEmail());ps.setString(5,e.getPhone());ps.setDouble(6,e.getBasicSalary());return ps.executeUpdate()>0;}catch(Exception ex){ex.printStackTrace();}return false;}
public java.util.List<Employee> getAllEmployees(){List<Employee> l=new ArrayList<>();try{ResultSet rs=con.createStatement().executeQuery("SELECT * FROM employee ORDER BY employee_id");while(rs.next()){Employee e=new Employee();e.setEmployeeId(rs.getInt("employee_id"));e.setName(rs.getString("name"));e.setDepartment(rs.getString("department"));e.setDesignation(rs.getString("designation"));e.setEmail(rs.getString("email"));e.setPhone(rs.getString("phone"));e.setBasicSalary(rs.getDouble("basic_salary"));l.add(e);}}catch(Exception ex){ex.printStackTrace();}return l;}
public boolean updateEmployee(Employee e){try{PreparedStatement ps=con.prepareStatement("UPDATE employee SET name=?,department=?,designation=?,email=?,phone=?,basic_salary=? WHERE employee_id=?");ps.setString(1,e.getName());ps.setString(2,e.getDepartment());ps.setString(3,e.getDesignation());ps.setString(4,e.getEmail());ps.setString(5,e.getPhone());ps.setDouble(6,e.getBasicSalary());ps.setInt(7,e.getEmployeeId());return ps.executeUpdate()>0;}catch(Exception ex){ex.printStackTrace();}return false;}
public boolean deleteEmployee(int id){try{PreparedStatement ps=con.prepareStatement("DELETE FROM employee WHERE employee_id=?");ps.setInt(1,id);return ps.executeUpdate()>0;}catch(Exception ex){ex.printStackTrace();}return false;}
public Employee getEmployeeById(int id){try{PreparedStatement ps=con.prepareStatement("SELECT * FROM employee WHERE employee_id=?");ps.setInt(1,id);ResultSet rs=ps.executeQuery();if(rs.next()){Employee e=new Employee();e.setEmployeeId(rs.getInt("employee_id"));e.setName(rs.getString("name"));e.setDepartment(rs.getString("department"));e.setDesignation(rs.getString("designation"));e.setEmail(rs.getString("email"));e.setPhone(rs.getString("phone"));e.setBasicSalary(rs.getDouble("basic_salary"));return e;}}catch(Exception ex){ex.printStackTrace();}return null;}
public Employee getEmployeeByName(String n){try{PreparedStatement ps=con.prepareStatement("SELECT * FROM employee WHERE name=?");ps.setString(1,n);ResultSet rs=ps.executeQuery();if(rs.next()){Employee e=new Employee();e.setEmployeeId(rs.getInt("employee_id"));e.setName(rs.getString("name"));e.setDepartment(rs.getString("department"));e.setDesignation(rs.getString("designation"));e.setEmail(rs.getString("email"));e.setPhone(rs.getString("phone"));e.setBasicSalary(rs.getDouble("basic_salary"));return e;}}catch(Exception ex){ex.printStackTrace();}return null;}
public List<String> getEmployeeNames() {

    List<String> names = new ArrayList<>();

    String sql = "SELECT name FROM employee ORDER BY employee_id";

    try {

        Statement st = con.createStatement();

        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {

            names.add(rs.getString("name"));

        }

    } catch (Exception e) {

        e.printStackTrace();

    }

    return names;
}
}