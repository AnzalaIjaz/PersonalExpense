package app;

import java.time.LocalDate;

public class Expense {
    private int id;
    private String category;
    private double amount;
    private LocalDate date;
    private String description;
    private String paymentMethod;

    public Expense(int id, String category, double amount, LocalDate date, String description, String paymentMethod) {
        this.id = id;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.description = description;
        this.paymentMethod = paymentMethod;
    }

    public int getId() { return id; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
    public String getPaymentMethod() { return paymentMethod; }

    @Override
    public String toString() {
        return id + ". " + category + " - " + amount + " (" + description + ", " + paymentMethod + ", " + date + ")";
    }
}
