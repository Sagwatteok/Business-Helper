package com.bizmate.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.bizmate.dao.ExpenseDao;
import com.bizmate.dao.SalesDao;
import com.bizmate.dao.StoreDao;
import com.bizmate.model.Expense;
import com.bizmate.model.ProductSalesSummary;
import com.bizmate.model.Sale;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ExpenseDao expenseDao = new ExpenseDao();
    private final SalesDao salesDao = new SalesDao();
    private final StoreDao storeDao = new StoreDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Sale> sales;
        try {
            sales = salesDao.findAll();
        } catch (SQLException e) {
            throw new ServletException("대시보드 매출을 조회하지 못했습니다.", e);
        }

        List<Expense> expenses;
        try {
            expenses = expenseDao.findAll();
        } catch (SQLException e) {
            throw new ServletException("대시보드 지출을 조회하지 못했습니다.", e);
        }

        try {
            request.setAttribute("dashboardStore", storeDao.find());
        } catch (SQLException e) {
            throw new ServletException("대시보드 가게 정보를 조회하지 못했습니다.", e);
        }

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul")); //한국 시간 기준 오늘 날짜

        long todaySalesAmount = 0;
        long todayExpenseAmount = 0;
        long ordersWithoutNumber = 0;
        Set<List<String>> numberedOrders = new HashSet<>();

        for (Sale sale : sales) {
            if (today.equals(sale.getSaleDate().toLocalDate())) {
                todaySalesAmount += sale.getAmount();
                String orderNo = sale.getOrderNo().trim();
                if (orderNo.isEmpty()) {
                    ordersWithoutNumber++;
                } else {
                    numberedOrders.add(List.of(sale.getOrderChannel().trim(), orderNo));
                }
            }
        }

        for (Expense expense : expenses) {
            if (today.equals(expense.getExpenseDate())) {
                todayExpenseAmount += expense.getAmount();
            }
        }

        long todayBalance = todaySalesAmount - todayExpenseAmount;

        String salesPeriod = request.getParameter("period");
        LocalDate salesStartDate;
        String salesPeriodLabel;

        switch (salesPeriod == null ? "7d" : salesPeriod) {
            case "1m":
                salesStartDate = today.minusMonths(1).plusDays(1);
                salesPeriodLabel = "최근 1개월";
                break;
            case "3m":
                salesStartDate = today.minusMonths(3).plusDays(1);
                salesPeriodLabel = "최근 3개월";
                break;
            case "6m":
                salesStartDate = today.minusMonths(6).plusDays(1);
                salesPeriodLabel = "최근 6개월";
                break;
            case "1y":
                salesStartDate = today.minusYears(1).plusDays(1);
                salesPeriodLabel = "최근 1년";
                break;
            default:
                salesPeriod = "7d";
                salesStartDate = today.minusDays(6);
                salesPeriodLabel = "최근 7일";
                break;
        }

        DateTimeFormatter labelFormatter = DateTimeFormatter.ofPattern("MM/dd");
        Map<LocalDate, Long> dailySales = new HashMap<>();

        for (Sale sale : sales) {
            LocalDate saleDate = sale.getSaleDate().toLocalDate();

            if (!saleDate.isBefore(salesStartDate) && !saleDate.isAfter(today)) {
                dailySales.put(saleDate, dailySales.getOrDefault(saleDate, 0L) + sale.getAmount());
            }
        }

        List<String> salesLabels = new ArrayList<>();
        List<Long> salesAmounts = new ArrayList<>();
        long salesTotal = 0;

        for (LocalDate date = salesStartDate; !date.isAfter(today); date = date.plusDays(1)) {
            long dailyAmount = dailySales.getOrDefault(date, 0L);
            salesLabels.add(date.format(labelFormatter));
            salesAmounts.add(dailyAmount);
            salesTotal += dailyAmount;
        }

        String topProductsPeriod = request.getParameter("topPeriod");
        LocalDate topProductsStartDate;
        String topProductsPeriodLabel;

        switch (topProductsPeriod == null ? "weekly" : topProductsPeriod) {
            case "daily":
                topProductsStartDate = today;
                topProductsPeriodLabel = "오늘";
                break;
            case "monthly":
                topProductsStartDate = today.minusMonths(1).plusDays(1);
                topProductsPeriodLabel = "최근 1개월";
                break;
            case "yearly":
                topProductsStartDate = today.minusYears(1).plusDays(1);
                topProductsPeriodLabel = "최근 1년";
                break;
            default:
                topProductsPeriod = "weekly";
                topProductsStartDate = today.minusDays(6);
                topProductsPeriodLabel = "최근 7일";
                break;
        }

        Map<String, ProductSalesSummary> productSummaries = new HashMap<>();

        for (Sale sale : sales) {
            LocalDate saleDate = sale.getSaleDate().toLocalDate();

            if (saleDate.isBefore(topProductsStartDate) || saleDate.isAfter(today)) {
                continue;
            }

            String productName = sale.getProductName();
            ProductSalesSummary summary = productSummaries.get(productName);

            if (summary == null) {
                summary = new ProductSalesSummary(productName, 0, 0);
                productSummaries.put(productName, summary);
            }

            summary.setTotalQuantity(summary.getTotalQuantity() + sale.getQuantity());
            summary.setTotalAmount(summary.getTotalAmount() + sale.getAmount());
        }

        List<ProductSalesSummary> topProducts = new ArrayList<>(productSummaries.values());

        topProducts.sort(
                Comparator.comparingLong(ProductSalesSummary::getTotalQuantity)
                        .reversed()
                        .thenComparing(Comparator.comparingLong(ProductSalesSummary::getTotalAmount).reversed())
                        .thenComparing(ProductSalesSummary::getProductName));

        if (topProducts.size() > 3) {
            topProducts = new ArrayList<>(topProducts.subList(0, 3));
        }
        
        request.setAttribute("dashboardDate", today);
        request.setAttribute("todaySalesAmount", todaySalesAmount);
        request.setAttribute("todayExpenseAmount", todayExpenseAmount);
        request.setAttribute("todayBalance", todayBalance);
        request.setAttribute("todayOrderCount", numberedOrders.size() + ordersWithoutNumber);
        request.setAttribute("salesPeriod", salesPeriod);
        request.setAttribute("salesPeriodLabel", salesPeriodLabel);
        request.setAttribute("salesStartDate", salesStartDate);
        request.setAttribute("salesLabels", salesLabels);
        request.setAttribute("salesAmounts", salesAmounts);
        request.setAttribute("salesTotal", salesTotal);
        request.setAttribute("topProductsPeriod", topProductsPeriod);
        request.setAttribute("topProductsPeriodLabel", topProductsPeriodLabel);
        request.setAttribute("topProductsStartDate", topProductsStartDate);
        request.setAttribute("topProducts", topProducts);
        
        request.getRequestDispatcher("/views/dashboard.jsp").forward(request, response);
    }
}
