package app;

import static org.junit.Assert.*;
import org.junit.Test;
import java.time.LocalDate;

public class ExpenseManagerTest {

    @Test
    public void testAddExpense() {
        ExpenseManager manager = new ExpenseManager();
        manager.addExpense("Food", 100, LocalDate.now(), "Lunch", "Cash");
        assertEquals(100.0, manager.getTotalExpenses(), 0.001);
    }

    @Test
    public void testMultipleExpenses() {
        ExpenseManager manager = new ExpenseManager();
        manager.addExpense("Food",      100, LocalDate.now(), "Lunch",    "Cash");
        manager.addExpense("Transport", 200, LocalDate.now(), "Taxi",     "Card");
        manager.addExpense("Shopping",  300, LocalDate.now(), "Clothes",  "Cash");
        assertEquals(600.0, manager.getTotalExpenses(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidExpenseAmount() {
        ExpenseManager manager = new ExpenseManager();
        manager.addExpense("Transport", -50, LocalDate.now(), "Bus fare", "Card");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testZeroAmount() {
        ExpenseManager manager = new ExpenseManager();
        manager.addExpense("Food", 0, LocalDate.now(), "Free food", "Cash");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEmptyCategory() {
        ExpenseManager manager = new ExpenseManager();
        manager.addExpense("", 50, LocalDate.now(), "Snacks", "Cash");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullCategory() {
        ExpenseManager manager = new ExpenseManager();
        manager.addExpense(null, 50, LocalDate.now(), "Snacks", "Cash");
    }

    @Test
    public void testCategoryTotal() {
        ExpenseManager manager = new ExpenseManager();
        manager.addExpense("Food",      100, LocalDate.now(), "Lunch",  "Cash");
        manager.addExpense("Food",       50, LocalDate.now(), "Snacks", "Card");
        manager.addExpense("Transport", 200, LocalDate.now(), "Taxi",   "Cash");
        assertEquals(150.0, manager.getCategoryTotal("Food"),      0.001);
        assertEquals(200.0, manager.getCategoryTotal("Transport"), 0.001);
    }

    @Test
    public void testGetExpensesSize() {
        ExpenseManager manager = new ExpenseManager();
        manager.addExpense("Food",      100, LocalDate.now(), "Lunch", "Cash");
        manager.addExpense("Transport", 200, LocalDate.now(), "Taxi",  "Card");
        assertEquals(2, manager.getExpenses().size());
    }

    @Test
    public void testEmptyManagerTotal() {
        ExpenseManager manager = new ExpenseManager();
        assertEquals(0.0, manager.getTotalExpenses(), 0.001);
    }
}