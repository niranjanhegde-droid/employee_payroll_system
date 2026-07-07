package model;

public class Payroll {

    private int payrollId;

    private int employeeId;

    private String month;

    private double hra;

    private double da;

    private double pf;

    private double tax;

    private double netSalary;

    public Payroll() {
    }

    public Payroll(int payrollId,
                   int employeeId,
                   String month,
                   double hra,
                   double da,
                   double pf,
                   double tax,
                   double netSalary) {

        this.payrollId = payrollId;
        this.employeeId = employeeId;
        this.month = month;
        this.hra = hra;
        this.da = da;
        this.pf = pf;
        this.tax = tax;
        this.netSalary = netSalary;

    }

    public int getPayrollId() {
        return payrollId;
    }

    public void setPayrollId(int payrollId) {
        this.payrollId = payrollId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public double getHra() {
        return hra;
    }

    public void setHra(double hra) {
        this.hra = hra;
    }

    public double getDa() {
        return da;
    }

    public void setDa(double da) {
        this.da = da;
    }

    public double getPf() {
        return pf;
    }

    public void setPf(double pf) {
        this.pf = pf;
    }

    public double getTax() {
        return tax;
    }

    public void setTax(double tax) {
        this.tax = tax;
    }

    public double getNetSalary() {
        return netSalary;
    }

    public void setNetSalary(double netSalary) {
        this.netSalary = netSalary;
    }

}