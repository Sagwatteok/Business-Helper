package com.bizmate.controller;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.bizmate.dao.StoreDao;
import com.bizmate.model.Store;

@WebServlet("/settings/store")
public class StoreSettingsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final StoreDao storeDao = new StoreDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Store store;
        try {
            store = storeDao.find();
        } catch (SQLException e) {
            throw new ServletException("가게 정보를 조회하지 못했습니다.", e);
        }

        HttpSession session = request.getSession(false);
        if (session != null && Boolean.TRUE.equals(session.getAttribute("storeSaved"))) {
            request.setAttribute("storeSaved", true);
            session.removeAttribute("storeSaved");
        }
        showSettings(request, response, store == null ? new Store("", "") : store);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String name = request.getParameter("storeName");
        String businessType = request.getParameter("businessType");
        name = name == null ? "" : name.strip();
        businessType = businessType == null ? "" : businessType.strip();
        Store store = new Store(name, businessType);

        if (name.isEmpty() || name.length() > 80 || businessType.length() > 60) {
            request.setAttribute("storeError", "가게 이름은 1~80자, 업종은 60자 이내로 입력해 주세요.");
            showSettings(request, response, store);
            return;
        }

        try {
            storeDao.save(store);
        } catch (SQLException e) {
            log("가게 정보 저장 실패", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute("storeError", "가게 정보를 저장하지 못했습니다. 다시 시도해 주세요.");
            showSettings(request, response, store);
            return;
        }

        request.getSession().setAttribute("storeSaved", true);
        response.sendRedirect(request.getContextPath() + "/settings/store");
    }

    private void showSettings(HttpServletRequest request, HttpServletResponse response, Store store) throws ServletException, IOException {
        request.setAttribute("storeSettings", store);
        request.getRequestDispatcher("/views/store_settings.jsp").forward(request, response);
    }
}
