package ui;

import dao.EmployeeDAO;
import model.Employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EmployeePanel extends JPanel {

    private JTextField txtName, txtDepartment, txtDesignation;
    private JTextField txtEmail, txtPhone, txtSalary, txtSearch;
    private JTable table;
    private DefaultTableModel model;
    private EmployeeDAO dao = new EmployeeDAO();
    private int selectedEmployeeId = -1;

    public EmployeePanel() {

        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));

        // ── Header bar ─────────────────────────────────────────
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(new Color(25, 118, 210));
        headerBar.setPreferredSize(new Dimension(1100, 60));
        JLabel heading = new JLabel("   Employee Management");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(Color.WHITE);
        headerBar.add(heading, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        searchPanel.setOpaque(false);
        txtSearch = new JTextField(16);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JButton btnSearch = makeButton("Search", new Color(21, 101, 192));
        searchPanel.add(new JLabel("Search:") {{ setForeground(Color.WHITE); setFont(new Font("Segoe UI", Font.BOLD, 13)); }});
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        headerBar.add(searchPanel, BorderLayout.EAST);
        add(headerBar, BorderLayout.NORTH);

        // ── Left: Form card ────────────────────────────────────
        JPanel formCard = new JPanel(new BorderLayout(0, 12));
        formCard.setBackground(Color.WHITE);
        formCard.setPreferredSize(new Dimension(310, 0));
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(20, 20, 15, 20)));

        JLabel formTitle = new JLabel("Employee Details");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        formTitle.setForeground(new Color(25, 118, 210));
        formCard.add(formTitle, BorderLayout.NORTH);

        // Fields using BoxLayout — fixed height, no stretching
        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setOpaque(false);

        txtName        = new JTextField();
        txtDepartment  = new JTextField();
        txtDesignation = new JTextField();
        txtEmail       = new JTextField();
        txtPhone       = new JTextField();
        txtSalary      = new JTextField();

        fields.add(fieldRow("Employee Name",     txtName));
        fields.add(Box.createVerticalStrut(8));
        fields.add(fieldRow("Department",        txtDepartment));
        fields.add(Box.createVerticalStrut(8));
        fields.add(fieldRow("Designation",       txtDesignation));
        fields.add(Box.createVerticalStrut(8));
        fields.add(fieldRow("Email",             txtEmail));
        fields.add(Box.createVerticalStrut(8));
        fields.add(fieldRow("Phone",             txtPhone));
        fields.add(Box.createVerticalStrut(8));
        fields.add(fieldRow("Basic Salary (Rs.)",txtSalary));

        formCard.add(fields, BorderLayout.CENTER);

        // Buttons — 2x2 grid
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        JButton btnAdd    = makeButton("Add",    new Color(25, 118, 210));
        JButton btnUpdate = makeButton("Update", new Color(56, 142, 60));
        JButton btnDelete = makeButton("Delete", new Color(211, 47, 47));
        JButton btnClear  = makeButton("Clear",  new Color(120, 120, 120));
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete); btnPanel.add(btnClear);
        formCard.add(btnPanel, BorderLayout.SOUTH);

        add(formCard, BorderLayout.WEST);

        // ── Right: Table ───────────────────────────────────────
        model = new DefaultTableModel(
            new String[]{"ID","Name","Department","Designation","Email","Phone","Salary"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(25, 118, 210));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(187, 222, 251));
        table.setGridColor(new Color(220, 220, 220));
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 248, 255));
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);

        loadEmployees();

        // ── Listeners ──────────────────────────────────────────
        btnAdd.addActionListener(e    -> addEmployee());
        btnUpdate.addActionListener(e -> updateEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnClear.addActionListener(e  -> clearFields());
        btnSearch.addActionListener(e -> searchEmployee());
        txtSearch.addActionListener(e -> searchEmployee());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedEmployeeId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
                txtDepartment.setText(model.getValueAt(row, 2).toString());
                txtDesignation.setText(model.getValueAt(row, 3).toString());
                txtEmail.setText(model.getValueAt(row, 4).toString());
                txtPhone.setText(model.getValueAt(row, 5).toString());
                txtSalary.setText(model.getValueAt(row, 6).toString());
            }
        });
    }

    private JPanel fieldRow(String label, JTextField field) {
        JPanel row = new JPanel(new BorderLayout(0, 3));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(80, 80, 80));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(0, 30));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        row.add(lbl, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(0, 33));
        return b;
    }

    private void addEmployee() {
        try {
            if (txtName.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Employee name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dao.addEmployee(buildFromForm())) {
                JOptionPane.showMessageDialog(this, "Employee added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadEmployees(); clearFields();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Basic Salary must be a valid number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateEmployee() {
        if (selectedEmployeeId == -1) { JOptionPane.showMessageDialog(this, "Please select an employee to update."); return; }
        try {
            Employee emp = buildFromForm();
            emp.setEmployeeId(selectedEmployeeId);
            dao.updateEmployee(emp);
            JOptionPane.showMessageDialog(this, "Employee updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadEmployees(); clearFields();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Basic Salary must be a valid number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteEmployee() {
        if (selectedEmployeeId == -1) { JOptionPane.showMessageDialog(this, "Please select an employee to delete."); return; }
        int opt = JOptionPane.showConfirmDialog(this,
                "Delete '" + txtName.getText() + "'?\nRelated payroll records will be orphaned.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opt == JOptionPane.YES_OPTION) { dao.deleteEmployee(selectedEmployeeId); loadEmployees(); clearFields(); }
    }

    private Employee buildFromForm() {
        Employee emp = new Employee();
        emp.setName(txtName.getText().trim());
        emp.setDepartment(txtDepartment.getText().trim());
        emp.setDesignation(txtDesignation.getText().trim());
        emp.setEmail(txtEmail.getText().trim());
        emp.setPhone(txtPhone.getText().trim());
        emp.setBasicSalary(Double.parseDouble(txtSalary.getText().trim()));
        return emp;
    }

    private void loadEmployees() {
        model.setRowCount(0);
        for (Employee emp : dao.getAllEmployees()) {
            model.addRow(new Object[]{
                emp.getEmployeeId(), emp.getName(), emp.getDepartment(),
                emp.getDesignation(), emp.getEmail(), emp.getPhone(),
                String.format("%.2f", emp.getBasicSalary())
            });
        }
    }

    private void searchEmployee() {
        String key = txtSearch.getText().trim().toLowerCase();
        if (key.isEmpty()) { loadEmployees(); return; }
        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 1).toString().toLowerCase().contains(key)) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "No employee found: " + txtSearch.getText());
    }

    private void clearFields() {
        txtName.setText(""); txtDepartment.setText(""); txtDesignation.setText("");
        txtEmail.setText(""); txtPhone.setText(""); txtSalary.setText(""); txtSearch.setText("");
        selectedEmployeeId = -1;
        table.clearSelection();
    }
}
