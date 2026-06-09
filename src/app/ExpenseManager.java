package app;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExpenseManager {

    private List<Expense> expenses = new ArrayList<>();
    private int nextId = 1;

    public void addExpense(String category, double amount,
                           LocalDate date, String description, String paymentMethod) {

        if (category == null || category.trim().isEmpty())
            throw new IllegalArgumentException("Category cannot be empty.");
        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be greater than zero.");

        expenses.add(new Expense(nextId++, category, amount, date, description, paymentMethod));
    }

    public double getTotalExpenses() {
        return expenses.stream().mapToDouble(Expense::getAmount).sum();
    }

    public double getCategoryTotal(String category) {
        return expenses.stream()
            .filter(e -> e.getCategory().equalsIgnoreCase(category))
            .mapToDouble(Expense::getAmount).sum();
    }

    public List<Expense> getExpenses() {
        return expenses;
    }
}