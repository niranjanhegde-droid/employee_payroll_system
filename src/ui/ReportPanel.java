package ui;

import dao.EmployeeDAO;
import dao.PayrollDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.util.List;

public class ReportPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> cmbEmployee;
    private JComboBox<String> cmbMonth;
    private JLabel lblRecordCount, lblTotalNet;

    private PayrollDAO  payrollDAO  = new PayrollDAO();
    private EmployeeDAO employeeDAO = new EmployeeDAO();

    private static final String[] COLUMNS = {
        "#", "Employee Name", "Month",
        "Basic (Rs.)", "HRA (Rs.)", "DA (Rs.)",
        "PF (Rs.)", "Tax (Rs.)", "Net Salary (Rs.)"
    };
    private static final String[] MONTHS = {
        "All Months","January","February","March","April","May","June",
        "July","August","September","October","November","December"
    };

    public ReportPanel() {

        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));

        // ── North wrapper (header + toolbar) ───────────────────
        JPanel northWrapper = new JPanel(new BorderLayout());

        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(new Color(25, 118, 210));
        headerBar.setPreferredSize(new Dimension(1100, 60));
        JLabel heading = new JLabel("   Payroll Reports");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(Color.WHITE);
        headerBar.add(heading, BorderLayout.WEST);
        northWrapper.add(headerBar, BorderLayout.NORTH);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));

        cmbEmployee = new JComboBox<>();
        cmbEmployee.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbEmployee.setPreferredSize(new Dimension(160, 30));

        cmbMonth = new JComboBox<>(MONTHS);
        cmbMonth.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbMonth.setPreferredSize(new Dimension(120, 30));

        JButton btnFilter  = tbtn("Apply Filter",  new Color(25, 118, 210));
        JButton btnRefresh = tbtn("Refresh",        new Color(56, 142, 60));
        JButton btnDelete  = tbtn("Delete Record",  new Color(211, 47, 47));
        JButton btnExport  = tbtn("Export CSV",     new Color(245, 124, 0));

        toolbar.add(lbl("Employee:")); toolbar.add(cmbEmployee);
        toolbar.add(lbl("  Month:")); toolbar.add(cmbMonth);
        toolbar.add(btnFilter); toolbar.add(btnRefresh);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(btnDelete); toolbar.add(btnExport);
        northWrapper.add(toolbar, BorderLayout.SOUTH);

        add(northWrapper, BorderLayout.NORTH);

        // ── Table ──────────────────────────────────────────────
        model = new DefaultTableModel(COLUMNS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(25, 118, 210));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(187, 222, 251));
        table.setGridColor(new Color(220, 220, 220));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 248, 255));
                setHorizontalAlignment(col >= 3 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        });
        int[] widths = {40, 140, 90, 100, 90, 80, 80, 80, 110};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);

        // ── Summary bar ────────────────────────────────────────
        JPanel summaryBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 8));
        summaryBar.setBackground(Color.WHITE);
        summaryBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));
        lblRecordCount = new JLabel("Records: 0");
        lblRecordCount.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotalNet = new JLabel("Total Net Salary: Rs. 0.00");
        lblTotalNet.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotalNet.setForeground(new Color(25, 118, 210));
        summaryBar.add(lblRecordCount);
        summaryBar.add(new JSeparator(SwingConstants.VERTICAL) {{ setPreferredSize(new Dimension(2, 20)); }});
        summaryBar.add(lblTotalNet);
        add(summaryBar, BorderLayout.SOUTH);

        // ── Listeners ──────────────────────────────────────────
        btnFilter.addActionListener(e  -> applyFilter());
        btnRefresh.addActionListener(e -> loadAllPayroll());
        btnDelete.addActionListener(e  -> deleteSelected());
        btnExport.addActionListener(e  -> exportCSV());

        loadAllPayroll();
    }

    // Called by MainFrame on tab switch
    public void loadAllPayroll() {
        // Refresh employee filter dropdown
        String prevEmp = (String) cmbEmployee.getSelectedItem();
        cmbEmployee.removeAllItems();
        cmbEmployee.addItem("All Employees");
        for (String n : employeeDAO.getEmployeeNames()) cmbEmployee.addItem(n);
        if (prevEmp != null) cmbEmployee.setSelectedItem(prevEmp);

        model.setRowCount(0);
        List<Object[]> data = payrollDAO.getAllPayrollWithEmployee();
        double total = 0;
        for (Object[] row : data) { model.addRow(fmt(row)); total += (Double) row[8]; }
        summary(data.size(), total);
    }

    private void applyFilter() {
        String emp   = (String) cmbEmployee.getSelectedItem();
        String month = (String) cmbMonth.getSelectedItem();
        model.setRowCount(0);
        List<Object[]> all = payrollDAO.getAllPayrollWithEmployee();
        double total = 0; int count = 0;
        for (Object[] row : all) {
            boolean em = emp   == null || emp.equals("All Employees")  || row[1].toString().equals(emp);
            boolean mm = month == null || month.equals("All Months")   || row[2].toString().equals(month);
            if (em && mm) { model.addRow(fmt(row)); total += (Double) row[8]; count++; }
        }
        summary(count, total);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a record to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        String emp = model.getValueAt(row, 1).toString();
        String mon = model.getValueAt(row, 2).toString();
        int opt = JOptionPane.showConfirmDialog(this,
                "Delete payroll record #" + id + "  |  " + emp + "  -  " + mon + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opt == JOptionPane.YES_OPTION) { payrollDAO.deletePayroll(id); loadAllPayroll(); }
    }

    private void exportCSV() {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No data to export.", "Warning", JOptionPane.WARNING_MESSAGE); return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("payroll_report.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (FileWriter fw = new FileWriter(chooser.getSelectedFile())) {
            for (int c = 0; c < COLUMNS.length; c++) { fw.write(COLUMNS[c]); if (c < COLUMNS.length-1) fw.write(","); }
            fw.write("\n");
            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    fw.write(model.getValueAt(r, c).toString()); if (c < model.getColumnCount()-1) fw.write(",");
                }
                fw.write("\n");
            }
            JOptionPane.showMessageDialog(this, "Exported to:\n" + chooser.getSelectedFile().getAbsolutePath(),
                    "Export Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Object[] fmt(Object[] r) {
        return new Object[]{ r[0], r[1], r[2],
            String.format("%,.2f", r[3]), String.format("%,.2f", r[4]),
            String.format("%,.2f", r[5]), String.format("%,.2f", r[6]),
            String.format("%,.2f", r[7]), String.format("%,.2f", r[8]) };
    }
    private void summary(int count, double total) {
        lblRecordCount.setText("Records: " + count);
        lblTotalNet.setText("Total Net Salary: Rs. " + String.format("%,.2f", total));
    }
    private JButton tbtn(String text, Color bg) {
        JButton b = new JButton(text); b.setFont(new Font("Segoe UI",Font.BOLD,12));
        b.setBackground(bg); b.setForeground(Color.WHITE); b.setFocusPainted(false);
        b.setBorderPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(120, 30)); return b;
    }
    private JLabel lbl(String t) {
        JLabel l = new JLabel(t); l.setFont(new Font("Segoe UI",Font.BOLD,13)); return l;
    }
}
