/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.vibecafe.controller.admin;

import com.vibecafe.dao.SystemSettingDAO;
import com.vibecafe.model.SystemSetting;
import com.vibecafe.util.ActivityLogUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/admin/settings")
public class SettingServlet extends HttpServlet {

    private SystemSettingDAO dao;

    @Override
    public void init() {
        dao = new SystemSettingDAO();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        java.util.Map<String, String> settingsMap = new java.util.HashMap<>();
        for (SystemSetting s : dao.getAll()) {
            settingsMap.put(s.getSettingKey(), s.getSettingValue());
        }
        request.setAttribute("settingsMap", settingsMap);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/settings/general.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        Integer adminId = null;

        if (session != null) {

            Object user = session.getAttribute("user");

            if (user instanceof com.vibecafe.model.User) {
                adminId = ((com.vibecafe.model.User) user).getId();
            } else if (user instanceof Number) {
                adminId = ((Number) user).intValue();
            }
        }

        List<SystemSetting> settings = new ArrayList<>();

        String[] keys = {
            "site_name",
            "site_email",
            "site_phone",
            "site_address",
            "shipping_fee",
            "maintenance_mode"
        };

        for (String key : keys) {

            String value = request.getParameter(key);

            if (value == null) {
                value = "";
            }

            SystemSetting setting = new SystemSetting();

            setting.setSettingKey(key);
            setting.setSettingValue(value.trim());

            settings.add(setting);
        }

        // Kiểm tra phí vận chuyển
        try {

            String fee = request.getParameter("shipping_fee");

            if (fee == null || fee.isBlank()) {
                throw new IllegalArgumentException();
            }

            double shippingFee = Double.parseDouble(fee);

            if (shippingFee < 0) {
                throw new IllegalArgumentException();
            }

        } catch (Exception e) {

            request.setAttribute(
                    "error",
                    "Phí vận chuyển phải là số không âm."
            );

            java.util.Map<String, String> settingsMap = new java.util.HashMap<>();
            for (SystemSetting s : dao.getAll()) {
                settingsMap.put(s.getSettingKey(), s.getSettingValue());
            }
            request.setAttribute("settingsMap", settingsMap);

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/settings/general.jsp"
            ).forward(request, response);

            return;
        }

        boolean success = dao.updateMany(settings, adminId);

        if (success) {

            ActivityLogUtil.log(
                    request,
                    "UPDATE",
                    "SETTING",
                    "Cập nhật cấu hình website"
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/settings?success=1"
            );

        } else {

            request.setAttribute(
                    "error",
                    "Không thể cập nhật cấu hình."
            );

            java.util.Map<String, String> settingsMap = new java.util.HashMap<>();
            for (SystemSetting s : dao.getAll()) {
                settingsMap.put(s.getSettingKey(), s.getSettingValue());
            }
            request.setAttribute("settingsMap", settingsMap);

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/settings/general.jsp"
            ).forward(request, response);
        }
    }
}
