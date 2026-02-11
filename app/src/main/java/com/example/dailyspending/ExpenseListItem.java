package com.example.dailyspending;

public abstract class ExpenseListItem {

    // Type indicator for adapter use (optional, can be done via instanceof)
    public static final int TYPE_HEADER = 0;
    public static final int TYPE_EXPENSE = 1;

    public abstract int getType();

    // Category Header subclass
    public static class CategoryHeader extends ExpenseListItem {
        public String category;
        public double totalAmount;

        public CategoryHeader(String category, double totalAmount) {
            this.category = category;
            this.totalAmount = totalAmount;
        }

        @Override
        public int getType() {
            return TYPE_HEADER;
        }
    }

    // Expense Item subclass
    public static class ExpenseItem extends ExpenseListItem {
        public Expense expense;

        public ExpenseItem(Expense expense) {
            this.expense = expense;
        }

        @Override
        public int getType() {
            return TYPE_EXPENSE;
        }
    }
}