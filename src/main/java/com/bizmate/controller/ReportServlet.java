package com.bizmate.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.bizmate.dao.ExpenseDao;
import com.bizmate.dao.ProductDao;
import com.bizmate.dao.SalesDao;
import com.bizmate.model.Expense;
import com.bizmate.model.Product;
import com.bizmate.model.ProductSalesSummary;
import com.bizmate.model.ReportProductSummary;
import com.bizmate.model.ReportSalesActivity;
import com.bizmate.model.Sale;

@WebServlet("/report")
public class ReportServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final SalesDao salesDao = new SalesDao();
    private final ExpenseDao expenseDao = new ExpenseDao();
    private final ProductDao productDao = new ProductDao();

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
        LocalDate previousStart = startDate.minusDays(ChronoUnit.DAYS.between(startDate, endDate) + 1);
        LocalDate previousEnd = startDate.minusDays(1);
        long totalSales = 0;
        long totalExpenses = 0;
        long previousSales = 0;
        long previousExpenses = 0;
        Map<String, ProductSalesSummary> products = new HashMap<>();
        List<Sale> selectedSales = new ArrayList<>();
        Map<String, Long> expenseTotals = new TreeMap<>();
        Map<String, Long> previousExpenseTotals = new TreeMap<>();
        Map<String, List<Product>> productsByName;

        try {
            for (Sale sale : salesDao.findAll()) {
                LocalDate date = sale.getSaleDate().toLocalDate();
                if (date.isBefore(previousStart) || date.isAfter(endDate)) {
                    continue;
                }
                if (date.isBefore(startDate)) {
                    previousSales += sale.getAmount();
                    continue;
                }

                totalSales += sale.getAmount();
                selectedSales.add(sale);
                ProductSalesSummary summary = products.computeIfAbsent(sale.getProductName(), name -> new ProductSalesSummary(name, 0, 0));
                summary.setTotalQuantity(summary.getTotalQuantity() + sale.getQuantity());
                summary.setTotalAmount(summary.getTotalAmount() + sale.getAmount());
            }

            for (Expense expense : expenseDao.findAll()) {
                LocalDate date = expense.getExpenseDate();
                if (date.isBefore(previousStart) || date.isAfter(endDate)) {
                    continue;
                }
                if (date.isBefore(startDate)) {
                    previousExpenses += expense.getAmount();
                    previousExpenseTotals.merge(expense.getCategory(), expense.getAmount(), Long::sum);
                    continue;
                }

                totalExpenses += expense.getAmount();
                expenseTotals.merge(expense.getCategory(), expense.getAmount(), Long::sum);
            }
            productsByName = productDao.findAll().stream().collect(Collectors.groupingBy(Product::getProductName));
        } catch (SQLException e) {
            throw new ServletException("분석 리포트에 필요한 데이터를 조회하지 못했습니다.", e);
        }

        List<ReportProductSummary> productTotals = new ArrayList<>();
        for (ProductSalesSummary sales : products.values()) {
            List<Product> matches = productsByName.getOrDefault(sales.getProductName(), List.of());
            Long estimatedUnitCost = matches.size() == 1 ? matches.get(0).getEstimatedCost() : null;
            productTotals.add(new ReportProductSummary(sales, estimatedUnitCost));
        }
        productTotals.sort(Comparator.comparing(ReportProductSummary::getEstimatedGrossProfit, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(Comparator.comparingLong((ReportProductSummary row) -> row.getSales().getTotalAmount()).reversed())
                .thenComparing(row -> row.getSales().getProductName()));

        Map<String, Long> expenseChanges = new TreeMap<>(expenseTotals);
        previousExpenseTotals.forEach((category, amount) -> expenseChanges.merge(category, -amount, Long::sum));
        Map.Entry<String, Long> largestExpenseIncrease = expenseChanges.entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .max(Map.Entry.comparingByValue())
                .orElse(null);
        long balance = totalSales - totalExpenses;
        long previousBalance = previousSales - previousExpenses;

        request.setAttribute("reportSalesTotal", totalSales);
        request.setAttribute("reportExpenseTotal", totalExpenses);
        request.setAttribute("reportBalance", balance);
        request.setAttribute("reportPreviousStart", previousStart);
        request.setAttribute("reportPreviousEnd", previousEnd);
        request.setAttribute("reportPreviousSales", previousSales);
        request.setAttribute("reportPreviousExpenses", previousExpenses);
        request.setAttribute("reportPreviousBalance", previousBalance);
        request.setAttribute("reportSalesChange", totalSales - previousSales);
        request.setAttribute("reportExpenseChange", totalExpenses - previousExpenses);
        request.setAttribute("reportBalanceChange", BigDecimal.valueOf(balance).subtract(BigDecimal.valueOf(previousBalance)));
        request.setAttribute("reportProducts", productTotals);
        request.setAttribute("reportExpenseCategories", expenseTotals);
        request.setAttribute("reportPreviousExpenseCategories", previousExpenseTotals);
        request.setAttribute("reportExpenseChanges", expenseChanges);
        request.setAttribute("reportLargestExpenseIncrease", largestExpenseIncrease);
        request.setAttribute("reportSalesActivity", new ReportSalesActivity(selectedSales, startDate, endDate));
    }
}
