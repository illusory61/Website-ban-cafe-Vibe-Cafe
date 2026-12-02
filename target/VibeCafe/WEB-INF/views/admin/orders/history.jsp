<%-- 
    Document   : history
    Created on : Nov 30, 2026, 5:00:47 PM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">

    <head>

        <meta charset="UTF-8">

        <title>Lịch sử đơn hàng | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/order-admin.css">

    </head>

    <body>

        <div class="admin-layout">

            <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />

            <div class="admin-main">

                <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

                <main class="order-content">

                    <div class="page-header">

                        <div>

                            <h1>Lịch sử đơn hàng</h1>

                            <p>
                                Mã đơn:
                                <strong>
                                    <c:out value="${order.orderCode}"/>
                                </strong>
                            </p>

                        </div>

                        <a class="btn-secondary"
                           href="${pageContext.request.contextPath}/admin/orders?action=detail&id=${order.id}">

                            Quay lại chi tiết

                        </a>

                    </div>

                    <section class="order-panel">

                        <div class="timeline">

                            <c:forEach var="h"
                                       items="${order.histories}">

                                <div class="timeline-item">

                                    <div class="timeline-dot"></div>

                                    <div class="timeline-content">

                                        <h3>
                                            <c:out value="${h.newStatus}"/>
                                        </h3>

                                        <p>
                                            <c:out value="${h.note}"/>
                                        </p>

                                        <div class="sub-text">

                                            Người cập nhật:
                                            <c:out value="${h.changedByName}"/>

                                        </div>

                                        <div class="sub-text">

                                            <fmt:formatDate
                                                value="${h.createdAt}"
                                                pattern="dd/MM/yyyy HH:mm:ss"/>

                                        </div>

                                        <div class="status-change">

                                            <c:choose>

                                                <c:when test="${empty h.oldStatus}">
                                                    Tạo đơn hàng
                                                </c:when>

                                                <c:otherwise>
                                                    <c:out value="${h.oldStatus}"/>
                                                    →
                                                    <c:out value="${h.newStatus}"/>
                                                </c:otherwise>

                                            </c:choose>

                                        </div>

                                    </div>

                                </div>

                            </c:forEach>

                            <c:if test="${empty order.histories}">

                                <div class="empty-row">
                                    Chưa có lịch sử cập nhật.
                                </div>

                            </c:if>

                        </div>

                    </section>

                </main>

                <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

            </div>

        </div>

    </body>
</html>