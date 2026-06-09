package app;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExpenseTrackerGUI extends JFrame {

    // ── Colors ───────────────────────────────────────────────────────────────
    private static final Color PURPLE      = new Color(72, 61, 180);
    private static final Color PURPLE_DARK = new Color(46, 38, 120);
    private static final Color PURPLE_SOFT = new Color(235, 233, 255);
    private static final Color BG          = new Color(240, 240, 248);
    private static final Color BORDER_CLR  = new Color(210, 208, 240);
    private static final Color MUTED       = new Color(110, 108, 140);
    private static final Color GREEN       = new Color(15, 110, 86);
    private static final Color GREEN_SOFT  = new Color(220, 248, 238);
    private static final Color RED         = new Color(163, 45, 45);
    private static final Color RED_SOFT    = new Color(252, 235, 235);
    private static final Color BLUE        = new Color(24, 95, 165);
    private static final Color BLUE_SOFT   = new Color(230, 241, 251);

    // ── UI Fields ────────────────────────────────────────────────────────────
    private JComboBox<String> categoryCombo, paymentCombo;
    private JTextField amountField, descriptionField, searchField;
    private JTable expenseTable;
    private DefaultTableModel tableModel;
    private JLabel statusLeft, statusRight;
    private JLabel totalVal, monthVal, countVal, highVal;

    private ExpenseManager manager = new ExpenseManager();

    // ── Constructor ──────────────────────────────────────────────────────────
    public ExpenseTrackerGUI() {
        setTitle("💰 Personal Expense Tracker");
        setSize(1050, 680);
        setMinimumSize(new Dimension(860, 560));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        // Menu bar
        JMenuBar mb = new JMenuBar();
        mb.setBackground(PURPLE_DARK);
        JMenu file = new JMenu("File");
        file.setForeground(Color.BLUE);
        JMenuItem exportItem = new JMenuItem("Export CSV");
        exportItem.addActionListener(e -> exportCSV());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        file.add(exportItem); file.addSeparator(); file.add(exitItem);
        JMenu help = new JMenu("Help");
        help.setForeground(Color.BLUE);
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Expense Tracker v2.0\nCreated by Anzala"));
        help.add(about);
        mb.add(file); mb.add(help);
        setJMenuBar(mb);

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildSidebar(),   BorderLayout.WEST);
        add(buildContent(),   BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    // ── TOP BAR ──────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PURPLE);
        bar.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("💰 Personal Expense Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Track · Analyze · Export");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(200, 195, 245));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        left.add(title); left.add(sub);

        JLabel date = new JLabel(LocalDate.now()
                .format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy")));
        date.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        date.setForeground(new Color(220, 215, 255));
        date.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(255, 255, 255, 60), 1, true),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)));

        bar.add(left, BorderLayout.WEST);
        bar.add(date, BorderLayout.EAST);
        return bar;
    }

    // ── SIDEBAR ──────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(PURPLE_DARK);
        sidebar.setPreferredSize(new Dimension(175, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));

        sidebar.add(sideLabel("Navigation"));
        sidebar.add(navItem("🏠  Dashboard",  true));
        sidebar.add(navItem("➕  Add Expense", false));
        sidebar.add(navItem("📊  Reports",     false));
        sidebar.add(navItem("💾  Export CSV",  false));
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(sideLabel("Quick Filter"));
        sidebar.add(navItem("🍔  Food",        false));
        sidebar.add(navItem("🚌  Transport",   false));
        sidebar.add(navItem("🛍  Shopping",    false));
        sidebar.add(navItem("💡  Bills",       false));
        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JLabel sideLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(new Color(140, 130, 200));
        l.setBorder(BorderFactory.createEmptyBorder(10, 6, 4, 0));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JPanel navItem(String text, boolean active) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setBackground(active ? PURPLE : PURPLE_DARK);
        p.setBorder(active
                ? new LineBorder(new Color(255, 255, 255, 40), 1, true)
                : BorderFactory.createEmptyBorder(1, 1, 1, 1));
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(active ? Color.WHITE : new Color(180, 170, 230));
        p.add(l);
        return p;
    }

    // ── MAIN CONTENT ─────────────────────────────────────────────────────────
    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(buildSummaryCards(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                buildFormPanel(), buildTablePanel());
        split.setResizeWeight(0.38);
        split.setDividerSize(6);
        split.setBorder(null);
        split.setOpaque(false);
        content.add(split, BorderLayout.CENTER);
        return content;
    }

    // ── SUMMARY CARDS ────────────────────────────────────────────────────────
    private JPanel buildSummaryCards() {
        totalVal = new JLabel("Rs 0");
        monthVal = new JLabel("Rs 0");
        countVal = new JLabel("0");
        highVal  = new JLabel("Rs 0");

        JPanel row = new JPanel(new GridLayout(1, 4, 10, 0));
        row.setOpaque(false);
        row.add(card("💰 Total Spent",     totalVal, PURPLE, PURPLE_SOFT));
        row.add(card("📅 This Month",      monthVal, GREEN,  GREEN_SOFT));
        row.add(card("🔢 Transactions",    countVal, BLUE,   BLUE_SOFT));
        row.add(card("⬆ Highest Expense",  highVal,  RED,    RED_SOFT));
        return row;
    }

   


    private JPanel card(String label, JLabel valueLabel, Color accent, Color bg) {
        JPanel c = new JPanel(new GridLayout(2, 1, 0, 4));
        c.setBackground(bg);
        c.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(accent, 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(MUTED);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        valueLabel.setForeground(accent);
        c.add(lbl); c.add(valueLabel);
        return c;
    }

    // ── FORM PANEL ───────────────────────────────────────────────────────────
    private JPanel buildFormPanel() {
        // Input fields
        categoryCombo    = styledCombo("Food","Transport","Shopping","Bills","Health","Education","Entertainment","Other");
        paymentCombo     = styledCombo("Cash","Credit Card","Debit Card","Online Transfer","Other");
        amountField      = styledTextField("e.g. 500");
        descriptionField = styledTextField("Enter description");

        // 2-row, 4-col grid
        JPanel grid = new JPanel(new GridLayout(2, 4, 10, 8));
        grid.setOpaque(false);
        grid.add(labeled("Category",       categoryCombo));
        grid.add(labeled("Amount (Rs)",    amountField));
        grid.add(labeled("Description",    descriptionField));
        grid.add(labeled("Payment Method", paymentCombo));

        // Buttons
        JButton addBtn   = btn("➕ Add Expense",  PURPLE,      Color.BLUE);
        JButton clearBtn = btn("🧹 Clear",         PURPLE_SOFT, PURPLE);
        JButton totalBtn = btn("📊 Show Total",    BLUE_SOFT,   BLUE);
        JButton openBtn  = btn("🔍 Open Details",  GREEN_SOFT,  GREEN);

        addBtn.addActionListener(e   -> handleAdd());
        clearBtn.addActionListener(e -> clearForm());
        totalBtn.addActionListener(e -> JOptionPane.showMessageDialog(this,
                String.format("Total Expenses: Rs %,.2f", manager.getTotalExpenses())));
        openBtn.addActionListener(e  ->
                new ExpenseDetailsGUI(manager.getExpenses(), manager.getTotalExpenses()).setVisible(true));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        btnRow.setOpaque(false);
        btnRow.add(addBtn); btnRow.add(clearBtn);
        btnRow.add(totalBtn); btnRow.add(openBtn);

        // Assemble
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(Color.WHITE);
        outer.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(12, 16, 4, 16)));

        JLabel title = new JLabel("➕ Add New Expense");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(PURPLE);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        outer.add(title,  BorderLayout.NORTH);
        outer.add(grid,   BorderLayout.CENTER);
        outer.add(btnRow, BorderLayout.SOUTH);
        return outer;
    }

    // ── TABLE PANEL ──────────────────────────────────────────────────────────
    private JPanel buildTablePanel() {
        // Table model
        tableModel = new DefaultTableModel(
                new String[]{"#","Category","Amount (Rs)","Description","Payment","Date"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        expenseTable = new JTable(tableModel);
        expenseTable.setRowHeight(30);
        expenseTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        expenseTable.setGridColor(new Color(235, 233, 252));
        expenseTable.setShowHorizontalLines(true);
        expenseTable.setShowVerticalLines(false);
        expenseTable.setSelectionBackground(new Color(210, 205, 255));
        expenseTable.setIntercellSpacing(new Dimension(0, 0));

        // Header style
        JTableHeader header = expenseTable.getTableHeader();
        header.setBackground(PURPLE);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 32));

        expenseTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) {
                    setBackground(new Color(210, 205, 255)); // selected row color
                } else {
                    setBackground(row % 2 == 0 ? new Color(235, 233, 255) : new Color(250, 248, 255));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        });

        // Column widths
        int[] widths = {35, 110, 100, 200, 120, 110};
        for (int i = 0; i < widths.length; i++)
            expenseTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Search + action buttons
        searchField = new JTextField(16);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        searchField.setBackground(new Color(248, 247, 255));

        JButton searchBtn = btn("🔎 Search", PURPLE,     Color.	BLUE);
        JButton exportBtn = btn("💾 Export", GREEN_SOFT, GREEN);
        JButton deleteBtn = btn("❌ Delete", RED_SOFT,   RED);

        searchBtn.addActionListener(e -> handleSearch());
        exportBtn.addActionListener(e -> exportCSV());
        deleteBtn.addActionListener(e -> handleDelete());

        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_CLR),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));

        JLabel tableTitle = new JLabel("Expense List");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableTitle.setForeground(new Color(60, 55, 100));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        right.add(searchField);
        right.add(searchBtn);
      //  right.add(exportBtn); 
        right.add(deleteBtn);

        toolbar.add(tableTitle, BorderLayout.WEST);
        toolbar.add(right,      BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(expenseTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new LineBorder(BORDER_CLR, 1, true));
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scroll,  BorderLayout.CENTER);
        return panel;
    }

    // ── STATUS BAR ───────────────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        statusLeft  = new JLabel("Ready");
        statusRight = new JLabel("Total: Rs 0");
        for (JLabel l : new JLabel[]{statusLeft, statusRight}) {
            l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            l.setForeground(MUTED);
        }
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(232, 230, 248));
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_CLR),
                BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        bar.add(statusLeft,  BorderLayout.WEST);
        bar.add(statusRight, BorderLayout.EAST);
        return bar;
    }

    // ── SHARED HELPERS ───────────────────────────────────────────────────────
    /** Labeled wrapper around any input component */
    private JPanel labeled(String label, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    /** Styled combo box from varargs options */
    private JComboBox<String> styledCombo(String... options) {
        JComboBox<String> cb = new JComboBox<>(options);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBackground(new Color(248, 247, 255));
        cb.setBorder(new LineBorder(BORDER_CLR, 1));
        return cb;
    }

    /** Text field with placeholder + focus clear behavior */
    private JTextField styledTextField(String placeholder) {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(new Color(248, 247, 255));
        f.setForeground(new Color(160, 155, 200));
        f.setText(placeholder);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(placeholder)) { f.setText(""); f.setForeground(Color.BLACK); }
            }
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) { f.setText(placeholder); f.setForeground(new Color(160,155,200)); }
            }
        });
        return f;
    }

    /** Single styled button factory */
    private JButton btn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        return b;
    }

    // ── ACTION HANDLERS ──────────────────────────────────────────────────────
    private void handleAdd() {
        String category = (String) categoryCombo.getSelectedItem();
        String amtText  = amountField.getText().trim();
        String desc     = descriptionField.getText().trim();
        String payment  = (String) paymentCombo.getSelectedItem();

        if (amtText.isEmpty() || amtText.equals("e.g. 500")) { error("Please enter an amount."); return; }
        if (desc.isEmpty()    || desc.equals("Enter description")) { error("Please enter a description."); return; }

        double amount;
        try { amount = Double.parseDouble(amtText); }
        catch (NumberFormatException ex) { error("Amount must be a valid number."); return; }
        if (amount <= 0) { error("Amount must be greater than zero."); return; }

        manager.addExpense(category, amount, LocalDate.now(), desc, payment);
        Expense e = manager.getExpenses().get(manager.getExpenses().size() - 1);

        tableModel.addRow(new Object[]{
            tableModel.getRowCount() + 1, e.getCategory(),
            String.format("%,.2f", e.getAmount()),
            e.getDescription(), e.getPaymentMethod(), e.getDate()
        });

        refreshCards();
        statusLeft.setText("Added: " + category + " — Rs " + String.format("%,.2f", amount));
        clearForm();
    }

    private void handleSearch() {
        String q = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        int i = 1;
        for (Expense e : manager.getExpenses()) {
            if (e.getCategory().toLowerCase().contains(q) || e.getDescription().toLowerCase().contains(q))
                tableModel.addRow(new Object[]{i++, e.getCategory(),
                    String.format("%,.2f", e.getAmount()), e.getDescription(),
                    e.getPaymentMethod(), e.getDate()});
        }
        statusLeft.setText("Search: " + tableModel.getRowCount() + " result(s)");
    }

    private void handleDelete() {
        int row = expenseTable.getSelectedRow();
        if (row < 0) { error("Select a row to delete."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete this expense?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            manager.getExpenses().remove(row);
            tableModel.removeRow(row);
            for (int i = 0; i < tableModel.getRowCount(); i++) tableModel.setValueAt(i + 1, i, 0);
            refreshCards();
            statusLeft.setText("Expense deleted.");
        }
    }

    private void exportCSV() {
        try (java.io.PrintWriter w = new java.io.PrintWriter("expenses.csv")) {
            w.println("ID,Category,Amount,Description,Payment Method,Date");
            for (Expense e : manager.getExpenses())
                w.printf("%s,%s,%.2f,%s,%s,%s%n",
                    e.getId(), e.getCategory(), e.getAmount(),
                    e.getDescription(), e.getPaymentMethod(), e.getDate());
            JOptionPane.showMessageDialog(this, "Exported to expenses.csv ✔");
            statusLeft.setText("CSV exported.");
        } catch (Exception ex) { error("Export failed: " + ex.getMessage()); }
    }

    private void clearForm() {
        amountField.setText("e.g. 500");
        amountField.setForeground(new Color(160, 155, 200));
        descriptionField.setText("Enter description");
        descriptionField.setForeground(new Color(160, 155, 200));
        categoryCombo.setSelectedIndex(0);
        paymentCombo.setSelectedIndex(0);
    }

    private void refreshCards() {
        List<Expense> list = manager.getExpenses();
        double total = list.stream().mapToDouble(Expense::getAmount).sum();
        double month = list.stream()
            .filter(e -> e.getDate().getMonth() == LocalDate.now().getMonth())
            .mapToDouble(Expense::getAmount).sum();
        double max = list.stream().mapToDouble(Expense::getAmount).max().orElse(0);

        totalVal.setText(String.format("Rs %,.0f", total));
        monthVal.setText(String.format("Rs %,.0f", month));
        countVal.setText(String.valueOf(list.size()));
        highVal.setText(String.format("Rs %,.0f", max));
        statusRight.setText(String.format("Total: Rs %,.2f", total));
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new ExpenseTrackerGUI().setVisible(true));
    }
}