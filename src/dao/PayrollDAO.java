package dao;

import db.DBConnection;
import model.Payroll;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PayrollDAO {

    private Connection con = DBConnection.getConnection();

    public boolean savePayroll(Payroll payroll) {
        String sql = "INSERT INTO payroll(employee_id,month,hra,da,pf,tax,net_salary) VALUES(?,?,?,?,?,?,?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, payroll.getEmployeeId());
            ps.setString(2, payroll.getMonth());
            ps.setDouble(3, payroll.getHra());
            ps.setDouble(4, payroll.getDa());
            ps.setDouble(5, payroll.getPf());
            ps.setDouble(6, payroll.getTax());
            ps.setDouble(7, payroll.getNetSalary());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    public int getPayrollCount() {
        try {
            ResultSet rs = con.prepareStatement("SELECT COUNT(*) FROM payroll").executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    // Check duplicate: same employee + same month
    public boolean existsPayroll(int employeeId, String month) {
        try {
            PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM payroll WHERE employee_id=? AND month=?");
            ps.setInt(1, employeeId);
            ps.setString(2, month);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // Delete payroll record by id
    public boolean deletePayroll(int payrollId) {
        try {
            PreparedStatement ps = con.prepareStatement("DELETE FROM payroll WHERE payroll_id=?");
            ps.setInt(1, payrollId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // All payroll with employee name via JOIN
    public List<Object[]> getAllPayrollWithEmployee() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT p.payroll_id, e.name, p.month, e.basic_salary, " +
                     "p.hra, p.da, p.pf, p.tax, p.net_salary " +
                     "FROM payroll p JOIN employee e ON p.employee_id = e.employee_id " +
                     "ORDER BY p.payroll_id DESC";
        try {
            ResultSet rs = con.createStatement().executeQuery(sql);
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("payroll_id"), rs.getString("name"), rs.getString("month"),
                    rs.getDouble("basic_salary"), rs.getDouble("hra"), rs.getDouble("da"),
                    rs.getDouble("pf"), rs.getDouble("tax"), rs.getDouble("net_salary")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}