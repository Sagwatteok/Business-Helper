package com.bizmate.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.bizmate.model.Expense;
import com.bizmate.util.DbConnection;

public class ExpenseDao {
    public void insert(Expense expense) throws SQLException {
        insertAll(List.of(expense));
    }

    public List<Expense> findAll() throws SQLException {
        String sql = "SELECT expense_id, expense_date, category, description, amount, memo FROM expenses ORDER BY expense_date DESC, expense_id";
        List<Expense> expenses = new ArrayList<>();

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Expense expense = new Expense(result.getString("expense_id"), result.getObject("expense_date", LocalDate.class), result.getString("category"), result.getString("description"), result.getLong("amount"), result.getString("memo"));
                expenses.add(expense);
            }
        }

        return expenses;
    }

    public void insertAll(List<Expense> expenses) throws SQLException {
        writeChanges(expenses, List.of(), new String[0]);
    }

    public void saveChanges(List<Expense> updatedExpenses, String[] deletedExpenseIds) throws SQLException {
        writeChanges(List.of(), updatedExpenses, deletedExpenseIds);
    }

    private static synchronized void writeChanges(List<Expense> newExpenses, List<Expense> updatedExpenses, String[] deletedExpenseIds) throws SQLException {
        String insertSql = "INSERT INTO expenses (expense_date, category, description, amount, expense_id, memo) VALUES (?, ?, ?, ?, ?, ?)";
        String updateSql = "UPDATE expenses SET expense_date = ?, category = ?, description = ?, amount = ? WHERE expense_id = ?";
        String deleteSql = "DELETE FROM expenses WHERE expense_id = ?";

        try (Connection connection = DbConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                try (PreparedStatement insert = connection.prepareStatement(insertSql);
                     PreparedStatement update = connection.prepareStatement(updateSql);
                     PreparedStatement delete = connection.prepareStatement(deleteSql)) {
                    for (Expense expense : newExpenses) {
                        setExpenseValues(insert, expense);
                        insert.setString(6, expense.getMemo());
                        insert.addBatch();
                    }
                    if (!newExpenses.isEmpty()) {
                        insert.executeBatch();
                    }

                    for (Expense expense : updatedExpenses) {
                        setExpenseValues(update, expense);
                        if (update.executeUpdate() != 1) {
                            throw new SQLException("수정할 지출 내역이 없습니다.");
                        }
                    }

                    for (String expenseId : deletedExpenseIds) {
                        delete.setString(1, expenseId);
                        if (delete.executeUpdate() != 1) {
                            throw new SQLException("삭제할 지출 내역이 없습니다.");
                        }
                    }
                }

                checkTotalAmount(connection);
                connection.commit();
            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    private static void setExpenseValues(PreparedStatement statement, Expense expense) throws SQLException {
        statement.setObject(1, expense.getExpenseDate());
        statement.setString(2, expense.getCategory());
        statement.setString(3, expense.getDescription());
        statement.setLong(4, expense.getAmount());
        statement.setString(5, expense.getExpenseId());
    }

    private static void checkTotalAmount(Connection connection) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM expenses";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();

            try {
                result.getBigDecimal(1).longValueExact();
            } catch (ArithmeticException e) {
                throw new SQLException("누적 지출 금액이 처리 가능한 범위를 초과합니다.", "22003", e);
            }
        }
    }
}
