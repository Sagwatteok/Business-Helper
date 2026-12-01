package com.bizmate.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.bizmate.dao.ExpenseDao;
import com.bizmate.dao.SalesDao;
import com.bizmate.model.Expense;
import com.bizmate.model.ProductSalesSummary;
import com.bizmate.model.Sale;

@WebServlet("/report")
public class ReportServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final SalesDao salesDao = new SalesDao();
    private final ExpenseDao expenseDao = new ExpenseDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String startValue = request.getParameter("startDate");
        String endValue = request.getParameter("endDate");
        if (startValue == null && endValue == null) {
            YearMonth month = YearMonth.now(ZoneId.of("Asia/Seoul"));
            startValue = month.atDay(1).toString();
            endValue = month.atEndOfMonth().toString();
        }
        request.setAttribute("reportStartDate", startValue == null ? "" : startValue);
        request.setAttribute("reportEndDate", endValue == null ? "" : endValue);

        try {
            LocalDate startDate = LocalDate.parse(startValue == null ? "" : startValue);
            LocalDate endDate = LocalDate.parse(endValue == null ? "" : endValue);
            if (startDate.getYear() < 1 || endDate.getYear() < 1) {
                request.setAttribute("reportError", "시작일과 종료일을 올바르게 입력해 주세요.");
            } else if (endDate.isBefore(startDate)) {
                request.setAttribute("reportError", "종료일은 시작일보다 빠를 수 없습니다.");
            } else {
                loadReport(request, startDate, endDate);
            }
        } catch (DateTimeParseException e) {
            request.setAttribute("reportError", "시작일과 종료일을 올바르게 입력해 주세요.");
        }

        request.getRequestDispatcher("/views/report.jsp").forward(request, response);
    }

    private void loadReport(HttpServletRequest request, LocalDate startDate, LocalDate endDate) throws ServletException {
        long totalSales = 0;
        long totalExpenses = 0;
        Map<String, ProductSalesSummary> products = new HashMap<>();
        Map<String, Long> expenseTotals = new TreeMap<>();

        try {
            for (Sale sale : salesDao.findAll()) {
                LocalDate date = sale.getSaleDate().toLocalDate();
                if (date.isBefore(startDate) || date.isAfter(endDate)) {
                    continue;
                }

                totalSales += sale.getAmount();
                ProductSalesSummary summary = products.computeIfAbsent(sale.getProductName(), name -> new ProductSalesSummary(name, 0, 0));
                summary.setTotalQuantity(summary.getTotalQuantity() + sale.getQuantity());
                summary.setTotalAmount(summary.getTotalAmount() + sale.getAmount());
            }

            for (Expense expense : expenseDao.findAll()) {
                LocalDate date = expense.getExpenseDate();
                if (date.isBefore(startDate) || date.isAfter(endDate)) {
                    continue;
                }

                totalExpenses += expense.getAmount();
                expenseTotals.merge(expense.getCategory(), expense.getAmount(), Long::sum);
            }
        } catch (SQLException e) {
            throw new ServletException("분석 리포트에 필요한 데이터를 조회하지 못했습니다.", e);
        }

        List<ProductSalesSummary> productTotals = new ArrayList<>(products.values());
        productTotals.sort(Comparator.comparingLong(ProductSalesSummary::getTotalQuantity).reversed()
                .thenComparing(Comparator.comparingLong(ProductSalesSummary::getTotalAmount).reversed())
                .thenComparing(ProductSalesSummary::getProductName));

        request.setAttribute("reportSalesTotal", totalSales);
        request.setAttribute("reportExpenseTotal", totalExpenses);
        request.setAttribute("reportBalance", totalSales - totalExpenses);
        request.setAttribute("reportProducts", productTotals);
        request.setAttribute("reportExpenseCategories", expenseTotals);
    }
}
