<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Đăng nhập - Vương Hương Pharmacy</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body {
            background: linear-gradient(rgba(0,0,0,0.5), rgba(0,0,0,0.5)), 
                        url('${pageContext.request.contextPath}/img/ANH.jpg') no-repeat center center fixed;
            background-size: cover; height: 100vh; display: flex; align-items: center; justify-content: center;
        }
        .card { background: white; padding: 30px; border-radius: 15px; width: 350px; }
    </style>
</head>
<body>
    <div class="card shadow">
        <h4 class="text-center fw-bold mb-4">ĐĂNG NHẬP</h4>
        <form action="${pageContext.request.contextPath}/auth?action=login" method="POST">
            <div class="mb-3">
                <label class="small fw-bold">USERNAME</label>
                <input type="text" name="user" class="form-control" required>
            </div>
            <div class="mb-3">
                <label class="small fw-bold">PASSWORD</label>
                <input type="password" name="pass" class="form-control" required>
            </div>
            <c:if test="${not empty error}">
                <p class="text-danger small">${error}</p>
            </c:if>
            <button type="submit" class="btn btn-info w-100 text-white">ĐĂNG NHẬP</button>
            <div class="text-center mt-3">
                <a href="${pageContext.request.contextPath}/auth?action=forgot" class="small text-muted text-decoration-none">Quên mật khẩu?</a>
            </div>
        </form>
    </div>
</body>
</html>