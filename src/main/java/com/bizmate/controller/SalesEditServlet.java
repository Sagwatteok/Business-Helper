package com.bizmate.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.bizmate.dao.SalesDao;
import com.bizmate.model.Sale;

@WebServlet("/sales/edit")
public class SalesEditServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final SalesDao salesDao = new SalesDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<Sale> sales;
        try {
            sales = salesDao.findAll();
        } catch (SQLException e) {
            throw new ServletException("매출 목록을 조회하지 못했습니다.", e);
        }

        long totalSalesAmount = 0;

        for (Sale sale : sales) {
            totalSalesAmount += sale.getAmount();
        }

        request.setAttribute("sales", sales);
        request.setAttribute("totalSalesAmount", totalSalesAmount);

        request.getRequestDispatcher("/views/sales/sales_edit.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String[] saleIds = getValues(request, "saleId");
        String[] saleDates = getValues(request, "saleDate");
        String[] productNames = getValues(request, "productName");
        String[] quantities = getValues(request, "quantity");
        String[] amounts = getValues(request, "amount");
        String[] orderChannels = getValues(request, "orderChannel");
        String[] deletedSaleIds = getValues(request, "deletedSaleId");

        int count = saleIds.length;

        if (saleDates.length != count || productNames.length != count
                || quantities.length != count || amounts.length != count
                || orderChannels.length != count) {

            showEditError(request, response, "전송된 매출 정보의 개수가 맞지 않습니다.");
            return;
        }

        List<Sale> updatedSales = new ArrayList<>();
        Set<String> checkedIds = new HashSet<>();

        for (int i = 0; i < count; i++) {
            if (!checkedIds.add(saleIds[i])) {
                showEditError(request, response, "같은 매출이 중복 전송되었습니다.");
                return;
            }

            String errorMessage = validateSale(saleDates[i], productNames[i], quantities[i], amounts[i]);

            if (errorMessage != null) {
                showEditError(request, response, (i + 1) + "번째 매출: " + errorMessage);
                return;
            }

            Sale sale = new Sale(LocalDateTime.parse(saleDates[i].trim()), productNames[i].trim(), Integer.parseInt(quantities[i]), Long.parseLong(amounts[i]), "", orderChannels[i].trim());
            sale.setSaleId(saleIds[i]);
            updatedSales.add(sale);
        }

        for (String saleId : deletedSaleIds) {
            if (!checkedIds.add(saleId)) {
                showEditError(request, response, "수정 또는 삭제 대상 매출 ID가 중복되었습니다.");
                return;
            }
        }

        try {
            salesDao.saveChanges(updatedSales, deletedSaleIds);
        } catch (SQLException e) {
            if ("22003".equals(e.getSQLState())) {
                showEditError(request, response, "누적 매출 금액이 처리 가능한 범위를 초과합니다.");
            } else {
                log("매출 수정 및 삭제 실패", e);
                showEditError(request, response, "매출 변경 사항을 저장하지 못했습니다. 목록을 확인한 뒤 다시 시도해 주세요.");
            }
            return;
        }

        //목록으로 이동해 수정된 매출과 합계 표시
        response.sendRedirect(request.getContextPath() + "/sales/list");
    }

    //문제가 있으면 오류 문구 반환, 모두 정상이면 null 반환
    private String validateSale(String saleDateValue, String productName, String quantityValue, String amountValue) {

        if (productName == null || productName.trim().isEmpty()) {
            return "상품명을 입력해 주세요.";
        }

        if (saleDateValue == null || saleDateValue.trim().isEmpty()) {
            return "판매일시를 입력해 주세요.";
        }

        try {
            LocalDateTime.parse(saleDateValue.trim());
        } catch (DateTimeParseException e) {
            return "판매일시를 올바르게 입력해 주세요.";
        }

        try {
            int quantity = Integer.parseInt(quantityValue);
            long amount = Long.parseLong(amountValue);

            if (quantity < 1 || amount < 1) {
                return "수량과 품목 합계는 1 이상의 정수로 입력해 주세요.";
            }
        } catch (NumberFormatException e) {
            return "수량과 품목 합계는 1 이상의 정수로 입력해 주세요.";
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
