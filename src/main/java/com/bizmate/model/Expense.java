package com.bizmate.model;

import java.time.LocalDate;
import java.util.UUID;

public class Expense {
    private final String expenseId;
    private LocalDate expenseDate;
    private String category;
    private String description;
    private long amount;
    private String memo;

    public Expense() {
        this(null, null, null, 0, null);
    }

    public Expense(LocalDate expenseDate, String category,
                   String description, long amount, String memo) {
        this(UUID.randomUUID().toString(), expenseDate, category, description, amount, memo);
    }

    public Expense(String expenseId, LocalDate expenseDate, String category, String description, long amount, String memo) {
        this.expenseId = expenseId;
        this.expenseDate = expenseDate;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.memo = memo;
    }

    public String getExpenseId() {
        return expenseId;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getAmount() {
        return amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }
}
