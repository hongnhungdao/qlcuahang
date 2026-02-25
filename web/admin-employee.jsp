<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Quản Lý Nhân Viên - Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <style>
        body { background-color: #f8f9fa; }
        .main-container { padding: 30px; background: white; border-radius: 15px; box-shadow: 0 0 15px rgba(0,0,0,0.05); margin-top: 20px; }
    </style>
</head>
<body>
    <%@include file="header.jspf" %>

    <div class="container">
        <div class="main-container">
            <h3 class="text-center text-success fw-bold mb-4">DANH SÁCH NHÂN VIÊN</h3>
            
            <table class="table table-hover align-middle">
                <thead class="table-dark">
                    <tr>
                        <th>Mã NV</th>
                        <th>Họ Tên</th>
                        <th>Số Điện Thoại</th>
                        <th>Tên Đăng Nhập</th>
                        <th>Quyền</th>
                        <th>Hành Động</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="e" items="${listE}">
                        <tr>
                            <td>${e.employeeId}</td>
                            <td>${e.fullName}</td>
                            <td>${e.phone}</td> <td>${e.username}</td>
                            <td><span class="badge bg-info">${e.role}</span></td>
                            <td>
                                <a href="edit?id=${e.employeeId}" class="btn btn-warning btn-sm">Sửa</a>
                                <a href="delete?id=${e.employeeId}" class="btn btn-danger btn-sm" onclick="return confirm('Bạn có chắc muốn xóa?')">Xóa</a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <%@include file="footer.jspf" %>
</body>
</html>