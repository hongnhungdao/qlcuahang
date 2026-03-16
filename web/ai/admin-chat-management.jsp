<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Quản lý Tư vấn AI - Admin</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css">
</head>

<body class="bg-light">
    <%@include file="../common/header.jspf" %>
    <div class="container mt-5">
        <div class="card shadow">
            <div class="card-header bg-dark text-white d-flex justify-content-between align-items-center">
                <h4 class="mb-0"><i class="bi bi-robot"></i> Lịch sử tư vấn AI</h4>
                <a href="ConsultationServlet?action=cleanup" class="btn btn-outline-warning btn-sm" 
                   onclick="return confirm('Bạn có muốn xóa dữ liệu cũ để giải phóng bộ nhớ?')">
                   <i class="bi bi-trash3"></i> Dọn dẹp dữ liệu cũ
                </a>
            </div>
            <div class="card-body">
                <table class="table table-hover align-middle">
                    <thead class="table-light">
                        <tr>
                            <th>Mã TV</th>
                            <th>Mã NV</th>
                            <th>Câu hỏi</th>
                            <th style="width: 30%;">AI Trả lời</th>
                            <th>Ngày tạo</th>
                            <th class="text-center">Hành động</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${consultations}" var="item">
                            <tr>
                                <td><span class="badge bg-secondary">${item.id}</span></td>
                                <td>${item.employeeId}</td>
                                <td>${item.question}</td>
                                <td><small class="text-muted">${item.answer}</small></td>
                                <td>${item.createdAt}</td>
                                <td class="text-center">
                                    <div class="btn-group">
                                        <a href="ConsultationServlet?action=delete&id=${item.id}" 
                                           class="btn btn-outline-danger btn-sm"
                                           onclick="return confirm('Xóa bản ghi này?')">
                                           <i class="bi bi-x-circle"></i> Xóa
                                        </a>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
                
                <c:if test="${empty consultations}">
                    <div class="text-center py-4">
                        <p class="text-muted">Chưa có lịch sử tư vấn nào.</p>
                    </div>
                </c:if>
            </div>
        </div>
    </div>
   <%@include file="../common/footer.jspf" %>
</body>
</html>
