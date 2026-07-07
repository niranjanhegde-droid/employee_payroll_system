package ui;

import dao.EmployeeDAO;
import dao.PayrollDAO;
import model.Employee;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private JLabel lblEmployeeCount;
    private JLabel lblPayrollCount;
    private JLabel lblHighestSalary;
    private JLabel lblTotalPayroll;

    private EmployeeDAO employeeDAO = new EmployeeDAO();
    private PayrollDAO  payrollDAO  = new PayrollDAO();

    public DashboardPanel() {

        setBackground(new Color(240, 242, 245));
        setLayout(null);

        // ── Header bar ─────────────────────────────────────────
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBounds(0, 0, 1100, 70);
        headerBar.setBackground(new Color(25, 118, 210));

        JLabel title = new JLabel("     Dashboard Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        headerBar.add(title, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setOpaque(true);
        btnRefresh.setBackground(new Color(21, 101, 192));
        btnRefresh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRefresh.setPreferredSize(new Dimension(130, 40));
        btnRefresh.addActionListener(e -> refreshStats());

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        rightHeader.setOpaque(false);
        rightHeader.add(btnRefresh);
        headerBar.add(rightHeader, BorderLayout.EAST);
        add(headerBar);

        // ── Section label ──────────────────────────────────────
        JLabel section = new JLabel("Key Metrics");
        section.setBounds(40, 88, 200, 28);
        section.setFont(new Font("Segoe UI", Font.BOLD, 16));
        section.setForeground(new Color(80, 80, 80));
        add(section);

        // ── 4 stat cards ───────────────────────────────────────
        int cardY = 124;

        JPanel c1 = buildCard("Total Employees", "0",
                new Color(25, 118, 210), new Color(227, 242, 253), 40, cardY);
        lblEmployeeCount = extractValueLabel(c1);

        JPanel c2 = buildCard("Payroll Records", "0",
                new Color(56, 142, 60), new Color(232, 245, 233), 310, cardY);
        lblPayrollCount = extractValueLabel(c2);

        JPanel c3 = buildCard("Highest Salary", "Rs.0",
                new Color(245, 124, 0), new Color(255, 243, 224), 580, cardY);
        lblHighestSalary = extractValueLabel(c3);

        JPanel c4 = buildCard("Total Payroll Paid", "Rs.0",
                new Color(123, 31, 162), new Color(243, 229, 245), 850, cardY);
        lblTotalPayroll = extractValueLabel(c4);

        add(c1); add(c2); add(c3); add(c4);

        // ── Divider ────────────────────────────────────────────
        JSeparator sep = new JSeparator();
        sep.setBounds(40, 310, 1020, 2);
        sep.setForeground(new Color(210, 210, 210));
        add(sep);

        // ── Section label 2 ────────────────────────────────────
        JLabel infoTitle = new JLabel("System Information");
        infoTitle.setBounds(40, 325, 250, 28);
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        infoTitle.setForeground(new Color(80, 80, 80));
        add(infoTitle);

        JPanel infoPanel = buildInfoPanel();
        infoPanel.setBounds(40, 360, 480, 165);
        add(infoPanel);

        // ── Quick tips panel ───────────────────────────────────
        JPanel tipsPanel = buildTipsPanel();
        tipsPanel.setBounds(560, 325, 500, 205);
        add(tipsPanel);

        refreshStats();
    }

    // ── Refresh all stats from DB ──────────────────────────────
    public void refreshStats() {

        List<Employee> employees = employeeDAO.getAllEmployees();
        int empCount = employees.size();

        double highest = 0;
        for (Employee e : employees) {
            if (e.getBasicSalary() > highest) highest = e.getBasicSalary();
        }

        int payCount = payrollDAO.getPayrollCount();

        double total = 0;
        List<Object[]> payrolls = payrollDAO.getAllPayrollWithEmployee();
        for (Object[] row : payrolls) total += (Double) row[8];

        lblEmployeeCount.setText(String.valueOf(empCount));
        lblPayrollCount.setText(String.valueOf(payCount));
        lblHighestSalary.setText("Rs." + String.format("%,.0f", highest));
        lblTotalPayroll.setText("Rs." + String.format("%,.0f", total));
    }

    // ── Build a stat card ──────────────────────────────────────
    private JPanel buildCard(String title, String value,
                             Color accent, Color bg, int x, int y) {

        JPanel card = new JPanel(null);
        card.setBounds(x, y, 250, 160);
        card.setBackground(bg);
        card.setBorder(BorderFactory.createLineBorder(accent, 2));

        // accent top strip
        JPanel strip = new JPanel();
        strip.setBackground(accent);
        strip.setBounds(0, 0, 250, 7);
        card.add(strip);

        // title
        JLabel lTitle = new JLabel(title, SwingConstants.CENTER);
        lTitle.setBounds(10, 20, 230, 35);
        lTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lTitle.setForeground(new Color(60, 60, 60));
        card.add(lTitle);

        // value — marked for extraction
        JLabel lValue = new JLabel(value, SwingConstants.CENTER);
        lValue.setBounds(10, 72, 230, 55);
        lValue.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lValue.setForeground(accent);
        lValue.setName("VALUE");
        card.add(lValue);

        return card;
    }

    // ── Extract value JLabel by name ──────────────────────────
    private JLabel extractValueLabel(JPanel card) {
        for (Component c : card.getComponents()) {
            if (c instanceof JLabel && "VALUE".equals(c.getName())) {
                return (JLabel) c;
            }
        }
        return new JLabel();
    }

    // ── System info panel ──────────────────────────────────────
    private JPanel buildInfoPanel() {

        JPanel p = new JPanel(null);
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));

        String[][] rows = {
            {"Application",  "Employee Payroll Management System"},
            {"Database",     "SQLite  -  payroll.db"},
            {"Framework",    "Java Swing"},
            {"Version",      "1.0.0"},
            {"Developer",    "JAVA PROJECT2"}
        };

        int y = 10;
        for (String[] row : rows) {
            JLabel key = new JLabel(row[0] + " :");
            key.setFont(new Font("Segoe UI", Font.BOLD, 13));
            key.setForeground(new Color(100, 100, 100));
            key.setBounds(0, y, 120, 24);
            p.add(key);

            JLabel val = new JLabel(row[1]);
            val.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            val.setForeground(new Color(30, 30, 30));
            val.setBounds(125, y, 330, 24);
            p.add(val);

            y += 28;
        }

        return p;
    }

    // ── Quick tips panel ───────────────────────────────────────
    private JPanel buildTipsPanel() {

        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(new Color(255, 253, 231));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(245, 200, 0), 2),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));

        JLabel heading = new JLabel("Quick Guide");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 15));
        heading.setForeground(new Color(130, 100, 0));
        p.add(heading, BorderLayout.NORTH);

        String[] tips = {
            "1.  Employees tab  ->  Add employees first",
            "2.  Payroll tab    ->  Select employee -> Calculate -> Save",
            "3.  Reports tab    ->  View all payroll records",
            "4.  Use Export CSV in Reports to download data",
            "5.  Click Refresh on Dashboard to update all stats"
        };

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        for (String tip : tips) {
            JLabel l = new JLabel(tip);
            l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            l.setForeground(new Color(80, 60, 0));
            l.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            list.add(l);
        }

        p.add(list, BorderLayout.CENTER);
        return p;
    }
}