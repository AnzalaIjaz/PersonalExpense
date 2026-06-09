package app;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class ExpenseDetailsGUI extends JFrame {

    private JTable detailsTable;
    private DefaultTableModel tableModel;
    private List<Expense> allExpenses;

    public ExpenseDetailsGUI(List<Expense> expenses, double total) {
        this.allExpenses = expenses;

        setTitle("📊 Expense Details");
        setSize(850, 620);
        setMinimumSize(new Dimension(700, 500));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 247, 252));

        // ── HEADER ──────────────────────────────────────────────────────────
        JPanel headerPanel = createHeaderPanel(total, expenses);
        add(headerPanel, BorderLayout.NORTH);

        // ── CENTER: summary cards + table ───────────────────────────────────
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        centerPanel.add(createSummaryCards(expenses, total), BorderLayout.NORTH);
        centerPanel.add(createTablePanel(expenses), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // ── FOOTER ──────────────────────────────────────────────────────────
        add(createFooter(), BorderLayout.SOUTH);
    }

    // ── HEADER ──────────────────────────────────────────────────────────────
    private JPanel createHeaderPanel(double total, List<Expense> expenses) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(72, 61, 180));
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("💰 Expense Report");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(expenses.size() + " transactions recorded");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(200, 195, 240));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        JLabel totalLabel = new JLabel("Total: Rs " + String.format("%,.2f", total));
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalLabel.setForeground(new Color(255, 220, 100));
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(totalLabel, BorderLayout.EAST);
        return header;
    }

    // ── SUMMARY CARDS ────────────────────────────────────────────────────────
    private JPanel createSummaryCards(List<Expense> expenses, double total) {
        JPanel cards = new JPanel(new GridLayout(1, 4, 10, 0));
        cards.setOpaque(false);
        cards.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Highest expense
        double max = expenses.stream().mapToDouble(Expense::getAmount).max().orElse(0);
        // Average expense
        double avg = expenses.isEmpty() ? 0 : total / expenses.size();
        // Most used category
        String topCat = expenses.stream()
            .collect(Collectors.groupingBy(Expense::getCategory, Collectors.counting()))
            .entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey).orElse("N/A");

        cards.add(makeCard("Total Spent",    String.format("Rs %,.0f", total),         new Color(72, 61, 180),  new Color(235, 233, 255)));
        cards.add(makeCard("Transactions",   String.valueOf(expenses.size()),            new Color(16, 130, 100), new Color(220, 248, 238)));
        cards.add(makeCard("Highest",        String.format("Rs %,.0f", max),            new Color(200, 80, 40),  new Color(255, 237, 228)));
        cards.add(makeCard("Avg per Entry",  String.format("Rs %,.0f", avg),            new Color(50, 120, 200), new Color(225, 238, 255)));

        return cards;
    }

    private JPanel makeCard(String label, String value, Color accent, Color bg) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 4));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(accent, 1, true),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(100, 100, 120));

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 17));
        val.setForeground(accent);

        card.add(lbl);
        card.add(val);
        return card;
    }

    // ── TABLE PANEL ──────────────────────────────────────────────────────────
    private JPanel createTablePanel(List<Expense> expenses) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterBar.setOpaque(false);

        JLabel filterLbl = new JLabel("Filter by Category:");
        filterLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        Set<String> categories = expenses.stream()
            .map(Expense::getCategory)
            .collect(Collectors.toCollection(LinkedHashSet::new));
        String[] catOptions = new String[categories.size() + 1];
        catOptions[0] = "All Categories";
        int i = 1;
        for (String c : categories) catOptions[i++] = c;

        JComboBox<String> categoryFilter = new JComboBox<>(catOptions);
        categoryFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel sortLbl = new JLabel("  Sort:");
        sortLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JComboBox<String> sortBox = new JComboBox<>(
            new String[]{"Date (newest)", "Date (oldest)", "Amount (high)", "Amount (low)"}
        );
        sortBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        filterBar.add(filterLbl);
        filterBar.add(categoryFilter);
        filterBar.add(sortLbl);
        filterBar.add(sortBox);

        // Table
        String[] columns = {"#", "Category", "Amount (Rs)", "Description", "Payment", "Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        detailsTable = new JTable(tableModel);
        styleTable();
        populateTable(expenses);

        JScrollPane scroll = new JScrollPane(detailsTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 225)));
        scroll.getViewport().setBackground(Color.WHITE);

        panel.add(filterBar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        // Wire up filter + sort
        ActionListener refresh = e -> {
            String selCat = (String) categoryFilter.getSelectedItem();
            String selSort = (String) sortBox.getSelectedItem();

            List<Expense> filtered = expenses.stream()
                .filter(ex -> selCat.equals("All Categories") || ex.getCategory().equals(selCat))
                .collect(Collectors.toList());

            switch (Objects.requireNonNull(selSort)) {
                case "Amount (high)" -> filtered.sort((a, b) -> Double.compare(b.getAmount(), a.getAmount()));
                case "Amount (low)"  -> filtered.sort(Comparator.comparingDouble(Expense::getAmount));
                case "Date (oldest)" -> filtered.sort(Comparator.comparing(Expense::getDate));
                default              -> filtered.sort((a, b) -> b.getDate().compareTo(a.getDate()));
            }
            populateTable(filtered);
        };
        categoryFilter.addActionListener(refresh);
        sortBox.addActionListener(refresh);

        return panel;
    }

    private void styleTable() {
        detailsTable.setRowHeight(30);
        detailsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailsTable.setGridColor(new Color(230, 230, 240));
        detailsTable.setShowHorizontalLines(true);
        detailsTable.setShowVerticalLines(false);
        detailsTable.setSelectionBackground(new Color(210, 205, 255));
        detailsTable.setSelectionForeground(Color.BLACK);
        detailsTable.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = detailsTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(72, 61, 180));
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) header.getDefaultRenderer())
            .setHorizontalAlignment(SwingConstants.LEFT);

        // Column widths
        int[] widths = {35, 110, 100, 180, 100, 100};
        for (int i = 0; i < widths.length; i++)
            detailsTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Alternating row colors
        detailsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 247, 255));
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
    }

    private void populateTable(List<Expense> list) {
        tableModel.setRowCount(0);
        int idx = 1;
        for (Expense exp : list) {
            tableModel.addRow(new Object[]{
                idx++,
                exp.getCategory(),
                String.format("%,.2f", exp.getAmount()),
                exp.getDescription(),
                exp.getPaymentMethod(),
                exp.getDate()
            });
        }
    }

    // ── FOOTER ───────────────────────────────────────────────────────────────
    private JPanel createFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        footer.setBackground(new Color(235, 235, 245));
        footer.setBorder(new MatteBorder(1, 0, 0, 0, new Color(210, 210, 225)));

        JButton closeBtn = new JButton("Close");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        closeBtn.setBackground(new Color(72, 61, 180));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> dispose());

        footer.add(closeBtn);
        return footer;
    }
}