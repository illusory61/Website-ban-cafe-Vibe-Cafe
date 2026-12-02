/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.vibecafe.controller.admin;

import com.vibecafe.dao.PermissionDAO;
import com.vibecafe.util.ActivityLogUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/permissions")
public class PermissionServlet extends HttpServlet {

    private PermissionDAO dao;

    @Override
    public void init() {
        dao = new PermissionDAO();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        int roleId;

        try {
            roleId = Integer.parseInt(
                    request.getParameter("roleId")
            );
        } catch (Exception e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Role ID không hợp lệ."
            );
            return;
        }

        request.setAttribute("roleId", roleId);
        request.setAttribute(
                "permissions",
                dao.getByRole(roleId)
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/permissions/list.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        int roleId;

        try {
            roleId = Integer.parseInt(
                    request.getParameter("roleId")
            );
        } catch (Exception e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST
            );
            return;
        }

        String[] rawIds = request.getParameterValues("permissionIds");

        int[] permissionIds = null;

        if (rawIds != null) {

            permissionIds = new int[rawIds.length];

            try {

                for (int i = 0; i < rawIds.length; i++) {
                    permissionIds[i]
                            = Integer.parseInt(rawIds[i]);
                }

            } catch (NumberFormatException e) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Danh sách quyền không hợp lệ."
                );

                return;
            }
        }

        boolean success
                = dao.updateRolePermissions(roleId, permissionIds);

        if (success) {

            ActivityLogUtil.log(
                    request,
                    "UPDATE",
                    "PERMISSION",
                    "Cập nhật quyền cho role ID " + roleId
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/permissions?roleId="
                    + roleId
                    + "&success=1"
            );

        } else {

            request.setAttribute("roleId", roleId);
            request.setAttribute(
                    "permissions",
                    dao.getByRole(roleId)
            );
            request.setAttribute(
                    "error",
                    "Không thể cập nhật quyền."
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/permissions/list.jsp"
            ).forward(request, response);
        }
    }
}
