package ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {

        setTitle("Employee Payroll Management System");
        setSize(1100, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 118, 210));
        header.setPreferredSize(new Dimension(1100, 55));
        JLabel title = new JLabel("   Employee Payroll Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Tabs
        DashboardPanel dashboard = new DashboardPanel();
        EmployeePanel  employees = new EmployeePanel();
        PayrollPanel   payroll   = new PayrollPanel();
        ReportPanel    reports   = new ReportPanel();

        payroll.reloadEmployees();

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.addTab("  Dashboard  ", dashboard);
        tabs.addTab("  Employees  ", employees);
        tabs.addTab("  Payroll    ", payroll);
        tabs.addTab("  Reports    ", reports);

        // Auto-refresh on tab switch
        tabs.addChangeListener(e -> {
            int idx = tabs.getSelectedIndex();
            if (idx == 0) dashboard.refreshStats();
            if (idx == 2) payroll.reloadEmployees();
            if (idx == 3) reports.loadAllPayroll();
        });

        add(tabs, BorderLayout.CENTER);
        setVisible(true);
    }
}