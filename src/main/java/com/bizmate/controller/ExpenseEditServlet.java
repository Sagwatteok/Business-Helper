package com.bizmate.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.bizmate.dao.ExpenseDao;
import com.bizmate.model.Expense;

//수정 JSP에 지출 목록과 합계 전달
@WebServlet("/expense/edit")
public class ExpenseEditServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ExpenseDao expenseDao = new ExpenseDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Expense> expenses;
        try {
            expenses = expenseDao.findAll();
        } catch (SQLException e) {
            throw new ServletException("지출 목록을 조회하지 못했습니다.", e);
        }

        long totalExpenseAmount = 0;

        for (Expense expense : expenses) {
            totalExpenseAmount += expense.getAmount();
        }

        request.setAttribute("expenses", expenses);
        request.setAttribute("totalExpenseAmount", totalExpenseAmount);

        request.getRequestDispatcher("/views/expense/expense_edit.jsp").forward(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String[] expenseIds = getValues(request, "expenseId");
        String[] expenseDates = getValues(request, "expenseDate");
        String[] categories = getValues(request, "category");
        String[] descriptions = getValues(request, "description");
        String[] amounts = getValues(request, "amount");
        String[] deletedExpenseIds = getValues(request, "deletedExpenseId");

        int count = expenseIds.length;

        if (expenseDates.length != count || categories.length != count
                || descriptions.length != count || amounts.length != count) {

            showEditError(request, response, "전송된 지출 정보의 개수가 맞지 않습니다.");
            return;
        }

        List<Expense> updatedExpenses = new ArrayList<>();
        Set<String> checkedIds = new HashSet<>();

        for (int i = 0; i < count; i++) {
            if (!checkedIds.add(expenseIds[i])) {
                showEditError(request, response, "같은 지출이 중복 전송되었습니다.");
                return;
            }

            String errorMessage = validateExpense(
                    expenseDates[i], categories[i], descriptions[i], amounts[i]);

            if (errorMessage != null) {
                showEditError(request, response, (i + 1) + "번째 지출: " + errorMessage);
                return;
            }

            updatedExpenses.add(new Expense(expenseIds[i], LocalDate.parse(expenseDates[i].trim()), categories[i], descriptions[i].trim(), Long.parseLong(amounts[i]), null));
        }

        for (String expenseId : deletedExpenseIds) {
            if (!checkedIds.add(expenseId)) {
                showEditError(request, response, "수정 또는 삭제 대상 지출 ID가 중복되었습니다.");
                return;
            }
        }

        try {
            expenseDao.saveChanges(updatedExpenses, deletedExpenseIds);
        } catch (SQLException e) {
            if ("22003".equals(e.getSQLState())) {
                showEditError(request, response, "누적 지출 금액이 처리 가능한 범위를 초과합니다.");
            } else {
                log("지출 수정 및 삭제 실패", e);
                showEditError(request, response, "지출을 저장하지 못했습니다. 다시 시도해 주세요.");
            }
            return;
        }

        response.sendRedirect(request.getContextPath() + "/expense/list");
    }

    private String validateExpense(String expenseDateValue, String category, String description, String amountValue) {

        if (description == null || description.trim().isEmpty()) {
            return "지출 내용을 입력해 주세요.";
        }

        List<String> categories = Arrays.asList("재료비", "임대료", "인건비", "공과금", "기타");

        if (!categories.contains(category)) {
            return "분류를 확인해 주세요.";
        }

        if (expenseDateValue == null || expenseDateValue.trim().isEmpty()) {
            return "지출일을 입력해 주세요.";
        }

        try {
            LocalDate.parse(expenseDateValue.trim());
        } catch (DateTimeParseException e) {
            return "지출일을 올바르게 입력해 주세요.";
        }

        try {
            long amount = Long.parseLong(amountValue);

            if (amount < 1) {
                return "금액은 1 이상의 정수로 입력해 주세요.";
            }
        } catch (NumberFormatException e) {
            return "금액은 1 이상의 정수로 입력해 주세요.";
        }

        return null;
    }

    private void showEditError(HttpServletRequest request, HttpServletResponse response, String message) throws ServletException, IOException {
        request.setAttribute("errorMessage", message);
        doGet(request, response);
    }
    
    private String[] getValues(HttpServletRequest request, String name) {
        String[] values = request.getParameterValues(name);
        return values == null ? new String[0] : values;
    }
}
