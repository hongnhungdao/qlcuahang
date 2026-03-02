<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Cấp lại mật khẩu - Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@600;700;800&display=swap" rel="stylesheet">
    <style>
        body {
            background: linear-gradient(rgba(0,0,0,0.4), rgba(0,0,0,0.4)), 
                        url('${pageContext.request.contextPath}/img/ANH.jpg') no-repeat center center fixed;
            background-size: cover; height: 100vh; display: flex; align-items: center;
            justify-content: center; font-family: 'Quicksand', sans-serif;
        }
        .forgot-card { background: white; padding: 40px; border-radius: 20px; width: 400px; }
    </style>
</head>
<body>
    <div class="forgot-card shadow">
        <h4 class="text-center fw-bold mb-4" style="color: #007bff;">QUÊN MẬT KHẨU</h4>
        <p class="text-muted small text-center mb-4">Vui lòng nhập thông tin để cấp lại mật khẩu</p>

        <form action="${pageContext.request.contextPath}/auth?action=forgot" method="POST">
            <div class="mb-3">
                <label class="form-label fw-bold small">TÊN ĐĂNG NHẬP</label>
                <input type="text" name="user" class="form-control" required>
            </div>
            <div class="mb-3">
                <label class="form-label fw-bold small">SỐ ĐIỆN THOẠI</label>
                <input type="text" name="phone" class="form-control" required>
            </div>

            <c:if test="${not empty error}">
                <div class="text-danger small mb-3 text-center fw-bold">${error}</div>
            </c:if>

            <button type="submit" class="btn btn-primary w-100 mb-3 fw-bold">XÁC NHẬN</button>
            <div class="text-center">
                <a href="${pageContext.request.contextPath}/auth?action=login" class="text-decoration-none small">Quay lại Đăng nhập</a>
            </div>
        </form>
    </div>
</body>
</html>