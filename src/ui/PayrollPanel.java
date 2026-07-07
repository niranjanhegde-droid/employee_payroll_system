package ui;

import dao.EmployeeDAO;
import dao.PayrollDAO;
import model.Employee;
import model.Payroll;

import javax.swing.*;
import java.awt.*;

public class PayrollPanel extends JPanel {

    private JComboBox<String> cmbEmployee;
    private JComboBox<String> cmbMonth;
    private JLabel lblBasicSalary, lblHRA, lblDA, lblPF, lblTax, lblNetSalary;

    private EmployeeDAO employeeDAO = new EmployeeDAO();
    private PayrollDAO  payrollDAO  = new PayrollDAO();

    private double basicSalary, hra, da, pf, tax, netSalary;

    private static final String[] MONTHS = {
        "January","February","March","April","May","June",
        "July","August","September","October","November","December"
    };

    public PayrollPanel() {

        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));

        // ── Header bar ─────────────────────────────────────────
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(new Color(25, 118, 210));
        headerBar.setPreferredSize(new Dimension(1100, 60));
        JLabel heading = new JLabel("   Payroll Processing");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(Color.WHITE);
        headerBar.add(heading, BorderLayout.WEST);
        add(headerBar, BorderLayout.NORTH);

        // ── Content: two columns ───────────────────────────────
        JPanel content = new JPanel(new GridLayout(1, 2, 15, 0));
        content.setBackground(new Color(240, 242, 245));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ── LEFT card ──────────────────────────────────────────
        JPanel formCard = new JPanel(new BorderLayout(0, 14));
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)));

        JLabel formTitle = new JLabel("Generate Payroll");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(new Color(25, 118, 210));
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));

        cmbEmployee = new JComboBox<>();
        cmbMonth    = new JComboBox<>(MONTHS);
        styleCombo(cmbEmployee);
        styleCombo(cmbMonth);

        lblBasicSalary = val("Rs. 0.00"); lblHRA = val("Rs. 0.00"); lblDA  = val("Rs. 0.00");
        lblPF          = val("Rs. 0.00"); lblTax = val("Rs. 0.00");
        lblNetSalary   = val("Rs. 0.00");
        lblNetSalary.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblNetSalary.setForeground(new Color(25, 118, 210));

        rows.add(cmbRow("Employee", cmbEmployee));     rows.add(gap());
        rows.add(cmbRow("Month", cmbMonth));           rows.add(gap());
        rows.add(sectionDivider("EARNINGS", new Color(56, 142, 60)));  rows.add(gap());
        rows.add(dataRow("Basic Salary",  lblBasicSalary, Color.DARK_GRAY));  rows.add(gap());
        rows.add(dataRow("HRA  (40%)",    lblHRA, new Color(56, 142, 60)));   rows.add(gap());
        rows.add(dataRow("DA   (20%)",    lblDA,  new Color(56, 142, 60)));   rows.add(gap());
        rows.add(sectionDivider("DEDUCTIONS", new Color(211, 47, 47)));rows.add(gap());
        rows.add(dataRow("PF   (12%)",    lblPF,  new Color(211, 47, 47)));   rows.add(gap());
        rows.add(dataRow("Tax  (10%)",    lblTax, new Color(211, 47, 47)));   rows.add(gap());

        // Net salary row
        JPanel netRow = new JPanel(new BorderLayout());
        netRow.setOpaque(false);
        netRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        netRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 0, 0, 0)));
        JLabel netLbl = new JLabel("NET SALARY");
        netLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        netLbl.setForeground(new Color(25, 118, 210));
        netRow.add(netLbl, BorderLayout.WEST);
        netRow.add(lblNetSalary, BorderLayout.EAST);
        rows.add(netRow);

        formCard.add(rows, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new GridLayout(1, 3, 10, 0));
        btnRow.setOpaque(false);
        JButton btnCalc  = btn("Calculate",    new Color(245, 124, 0));
        JButton btnSave  = btn("Save Payroll", new Color(56, 142, 60));
        JButton btnClear = btn("Clear",        new Color(120, 120, 120));
        btnRow.add(btnCalc); btnRow.add(btnSave); btnRow.add(btnClear);
        formCard.add(btnRow, BorderLayout.SOUTH);
        content.add(formCard);

        // ── RIGHT card: formula ────────────────────────────────
        JPanel rightCard = new JPanel(null);
        rightCard.setBackground(Color.WHITE);
        rightCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)));

        JLabel rTitle = new JLabel("Salary Formula");
        rTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        rTitle.setForeground(new Color(25, 118, 210));
        rTitle.setBounds(0, 10, 350, 28);
        rightCard.add(rTitle);

        String[][] fmls = {
            {"Basic Salary", "From Employee Record",         "606060"},
            {"HRA",          "40% of Basic  (+ Earning)",   "388E3C"},
            {"DA",           "20% of Basic  (+ Earning)",   "388E3C"},
            {"PF",           "12% of Basic  (- Deduction)", "D32F2F"},
            {"Tax",          "10% of Basic  (- Deduction)", "D32F2F"},
        };
        int fy = 50;
        for (String[] f : fmls) {
            JLabel k = new JLabel(f[0]); k.setFont(new Font("Monospaced", Font.BOLD, 13));
            k.setForeground(Color.DARK_GRAY); k.setBounds(0, fy, 110, 24); rightCard.add(k);
            JLabel v = new JLabel("->  " + f[1]); v.setFont(new Font("Monospaced", Font.PLAIN, 13));
            v.setForeground(Color.decode("#" + f[2])); v.setBounds(120, fy, 350, 24); rightCard.add(v);
            fy += 30;
        }
        JSeparator sep = new JSeparator(); sep.setBounds(0, fy + 5, 430, 2); rightCard.add(sep);
        JLabel netF = new JLabel("Net = Basic + HRA + DA - PF - Tax");
        netF.setFont(new Font("Monospaced", Font.BOLD, 13));
        netF.setForeground(new Color(25, 118, 210)); netF.setBounds(0, fy + 14, 430, 26);
        rightCard.add(netF);

        content.add(rightCard);
        add(content, BorderLayout.CENTER);

        // ── Listeners ──────────────────────────────────────────
        cmbEmployee.addActionListener(e -> loadBasicSalary());
        btnCalc.addActionListener(e  -> calculateSalary());
        btnSave.addActionListener(e  -> savePayroll());
        btnClear.addActionListener(e -> clearFields());
    }

    // Called by MainFrame on tab switch — refreshes employee list
    public void reloadEmployees() {
        String prev = (String) cmbEmployee.getSelectedItem();
        cmbEmployee.removeAllItems();
        for (String n : employeeDAO.getEmployeeNames()) cmbEmployee.addItem(n);
        if (prev != null) cmbEmployee.setSelectedItem(prev);
        loadBasicSalary();
    }

    private void loadBasicSalary() {
        String name = (String) cmbEmployee.getSelectedItem();
        if (name == null) return;
        Employee emp = employeeDAO.getEmployeeByName(name);
        if (emp != null) {
            basicSalary = emp.getBasicSalary();
            lblBasicSalary.setText("Rs. " + String.format("%,.2f", basicSalary));
        }
        resetCalc();
    }

    private void calculateSalary() {
        if (basicSalary <= 0) {
            JOptionPane.showMessageDialog(this, "No employee selected or salary is 0.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        hra = basicSalary * 0.40; da = basicSalary * 0.20;
        pf  = basicSalary * 0.12; tax = basicSalary * 0.10;
        netSalary = basicSalary + hra + da - pf - tax;
        lblHRA.setText("Rs. " + String.format("%,.2f", hra));
        lblDA.setText("Rs. "  + String.format("%,.2f", da));
        lblPF.setText("Rs. "  + String.format("%,.2f", pf));
        lblTax.setText("Rs. " + String.format("%,.2f", tax));
        lblNetSalary.setText("Rs. " + String.format("%,.2f", netSalary));
    }

    private void savePayroll() {
        if (netSalary <= 0) {
            JOptionPane.showMessageDialog(this, "Please click Calculate first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String empName = (String) cmbEmployee.getSelectedItem();
        if (empName == null) return;
        Employee emp = employeeDAO.getEmployeeByName(empName);
        if (emp == null) return;
        String month = (String) cmbMonth.getSelectedItem();

        // Duplicate check
        if (payrollDAO.existsPayroll(emp.getEmployeeId(), month)) {
            int opt = JOptionPane.showConfirmDialog(this,
                    "Payroll for " + empName + " - " + month + " already exists.\nSave anyway?",
                    "Duplicate Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (opt != JOptionPane.YES_OPTION) return;
        }

        Payroll p = new Payroll();
        p.setEmployeeId(emp.getEmployeeId()); p.setMonth(month);
        p.setHra(hra); p.setDa(da); p.setPf(pf); p.setTax(tax); p.setNetSalary(netSalary);

        if (payrollDAO.savePayroll(p)) {
            showPayslip(empName, month, emp.getDesignation(), emp.getDepartment());
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save payroll.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showPayslip(String name, String month, String designation, String dept) {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Payroll Slip", true);
        d.setSize(460, 500); d.setLocationRelativeTo(this); d.setLayout(new BorderLayout());

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(new Color(25, 118, 210));
        hdr.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel t1 = new JLabel("PAYROLL SLIP");
        t1.setFont(new Font("Segoe UI", Font.BOLD, 22)); t1.setForeground(Color.WHITE);
        JLabel t2 = new JLabel("Employee Payroll Management System");
        t2.setFont(new Font("Segoe UI", Font.PLAIN, 12)); t2.setForeground(new Color(200, 230, 255));
        hdr.add(t1, BorderLayout.NORTH); hdr.add(t2, BorderLayout.SOUTH);
        d.add(hdr, BorderLayout.NORTH);

        JPanel body = new JPanel(null);
        body.setBackground(Color.WHITE);
        body.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        int y = 15;
        y = slipRow(body, "Employee",   name,        y, Color.DARK_GRAY);
        y = slipRow(body, "Designation",designation, y, Color.DARK_GRAY);
        y = slipRow(body, "Department", dept,        y, Color.DARK_GRAY);
        y = slipRow(body, "Pay Month",  month,       y, Color.DARK_GRAY);
        JSeparator s1 = new JSeparator(); s1.setBounds(0, y+4, 410, 2); body.add(s1); y += 16;
        y = slipRow(body, "Basic Salary", "Rs. " + String.format("%,.2f", basicSalary), y, Color.DARK_GRAY);
        y = slipRow(body, "+ HRA (40%)", "Rs. " + String.format("%,.2f", hra), y, new Color(56,142,60));
        y = slipRow(body, "+ DA  (20%)", "Rs. " + String.format("%,.2f", da),  y, new Color(56,142,60));
        y = slipRow(body, "- PF  (12%)", "Rs. " + String.format("%,.2f", pf),  y, new Color(211,47,47));
        y = slipRow(body, "- Tax (10%)", "Rs. " + String.format("%,.2f", tax), y, new Color(211,47,47));
        JSeparator s2 = new JSeparator(); s2.setBounds(0, y+4, 410, 2); body.add(s2); y += 16;
        JLabel nk = new JLabel("NET SALARY"); nk.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nk.setBounds(0, y, 200, 30); body.add(nk);
        JLabel nv = new JLabel("Rs. " + String.format("%,.2f", netSalary));
        nv.setFont(new Font("Segoe UI", Font.BOLD, 18)); nv.setForeground(new Color(25,118,210));
        nv.setHorizontalAlignment(SwingConstants.RIGHT); nv.setBounds(200, y, 210, 30); body.add(nv);
        d.add(body, BorderLayout.CENTER);

        JPanel foot = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        foot.setBackground(new Color(245,245,245));
        JButton close = btn("Close", new Color(120,120,120));
        close.setPreferredSize(new Dimension(120, 34));
        close.addActionListener(e -> d.dispose());
        foot.add(close);
        d.add(foot, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private int slipRow(JPanel p, String key, String val, int y, Color vc) {
        JLabel k = new JLabel(key); k.setFont(new Font("Segoe UI",Font.PLAIN,13));
        k.setForeground(new Color(100,100,100)); k.setBounds(0, y, 190, 25); p.add(k);
        JLabel v = new JLabel(val); v.setFont(new Font("Segoe UI",Font.BOLD,13));
        v.setForeground(vc); v.setHorizontalAlignment(SwingConstants.RIGHT);
        v.setBounds(190, y, 220, 25); p.add(v);
        return y + 27;
    }

    private void clearFields() {
        if (cmbEmployee.getItemCount() > 0) cmbEmployee.setSelectedIndex(0);
        cmbMonth.setSelectedIndex(0);
        resetCalc(); loadBasicSalary();
    }

    private void resetCalc() {
        lblHRA.setText("Rs. 0.00"); lblDA.setText("Rs. 0.00");
        lblPF.setText("Rs. 0.00");  lblTax.setText("Rs. 0.00");
        lblNetSalary.setText("Rs. 0.00");
        hra = da = pf = tax = netSalary = 0;
    }

    // ── UI helpers ─────────────────────────────────────────────
    private JPanel cmbRow(String label, JComboBox<?> c) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false); row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        JLabel lbl = new JLabel(label); lbl.setFont(new Font("Segoe UI",Font.BOLD,12));
        lbl.setForeground(new Color(80,80,80));
        row.add(lbl, BorderLayout.NORTH); row.add(c, BorderLayout.CENTER); return row;
    }
    private JPanel dataRow(String label, JLabel value, Color lc) {
        JPanel row = new JPanel(new BorderLayout()); row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel lbl = new JLabel(label); lbl.setFont(new Font("Segoe UI",Font.PLAIN,13));
        lbl.setForeground(lc);
        row.add(lbl, BorderLayout.WEST); row.add(value, BorderLayout.EAST); return row;
    }
    private JPanel sectionDivider(String text, Color color) {
        JPanel row = new JPanel(new BorderLayout(8, 0)); row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        row.setBorder(BorderFactory.createEmptyBorder(4, 0, 2, 0));
        JLabel lbl = new JLabel(text); lbl.setFont(new Font("Segoe UI",Font.BOLD,11));
        lbl.setForeground(color);
        JSeparator sep = new JSeparator(); sep.setForeground(color);
        row.add(lbl, BorderLayout.WEST); row.add(sep, BorderLayout.CENTER); return row;
    }
    private JLabel val(String t) {
        JLabel l = new JLabel(t); l.setFont(new Font("Segoe UI",Font.BOLD,13));
        l.setForeground(new Color(40,40,40)); return l;
    }
    private void styleCombo(JComboBox<?> c) { c.setFont(new Font("Segoe UI",Font.PLAIN,13)); }
    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text); b.setFont(new Font("Segoe UI",Font.BOLD,13));
        b.setBackground(bg); b.setForeground(Color.WHITE); b.setFocusPainted(false);
        b.setBorderPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(0, 35)); return b;
    }
    private Component gap() { return Box.createVerticalStrut(8); }
}