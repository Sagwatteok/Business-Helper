package com.bizmate.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.bizmate.dao.ExpenseDao;
import com.bizmate.model.Expense;

@WebServlet("/expense/list")
public class ExpenseListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ExpenseDao expenseDao = new ExpenseDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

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

        request.getRequestDispatcher("/views/expense/expense_list.jsp").forward(request, response);
    }
    
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String expenseDateValue = request.getParameter("expenseDate");
        String category = request.getParameter("category");
        String description = request.getParameter("description");
        String amountValue = request.getParameter("amount");
        String memo = request.getParameter("memo");

        if (description == null || description.trim().isEmpty()) {
            showFormError(request, response, "지출 내용을 입력해 주세요.");
            return;
        }

        List<String> categories = Arrays.asList("재료비", "임대료", "인건비", "공과금", "기타");

        if (!categories.contains(category)) {
            showFormError(request, response, "분류를 확인해 주세요.");
            return;
        }

        if (expenseDateValue == null || expenseDateValue.trim().isEmpty()) {
            showFormError(request, response, "지출일을 입력해 주세요.");
            return;
        }

        LocalDate expenseDate;

        try {
            expenseDate = LocalDate.parse(expenseDateValue.trim());
        } catch (DateTimeParseException e) {
            showFormError(request, response, "지출일을 올바르게 입력해 주세요.");
            return;
        }

        long amount;

        try {
            amount = Long.parseLong(amountValue);

            if (amount < 1) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            showFormError(request, response, "금액은 1 이상의 정수로 입력해 주세요.");
            return;
        }

        memo = memo == null ? "" : memo.trim();

        Expense expense = new Expense(expenseDate, category, description.trim(), amount, memo);

        try {
            expenseDao.insert(expense);
        } catch (SQLException e) {
            if ("22003".equals(e.getSQLState())) {
                showFormError(request, response, "누적 지출 금액이 처리 가능한 범위를 초과합니다.");
            } else {
                log("지출 등록 실패", e);
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                showFormError(request, response, "지출을 저장하지 못했습니다. 다시 시도해 주세요.");
            }
            return;
        }

        response.sendRedirect(request.getContextPath() + "/expense/list");
    }

    private void showFormError(HttpServletRequest request, HttpServletResponse response, String message) throws ServletException, IOException {

        request.setAttribute("errorMessage", message);

        request.getRequestDispatcher("/views/expense/expense_form.jsp") .forward(request, response);
    }
}