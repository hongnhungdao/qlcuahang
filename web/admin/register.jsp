<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Đăng ký nhân viên - Vương Hương</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <%-- SỬA: Thêm contextPath để load đúng file CSS từ thư mục gốc --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@600;700;800&display=swap" rel="stylesheet">
    <style>
        body { 
            /* SỬA: Thêm contextPath cho ảnh nền */
            background: linear-gradient(rgba(0,0,0,0.4), rgba(0,0,0,0.4)), 
                        url('${pageContext.request.contextPath}/img/ANH.jpg') no-repeat center center fixed; 
            background-size: cover; font-family: 'Quicksand', sans-serif; 
            display: flex; align-items: center; justify-content: center; 
            min-height: 100vh; margin: 0; 
        }
        .register-card { background: rgba(255, 255, 255, 0.95); padding: 35px 30px; border-radius: 25px; box-shadow: 0 15px 35px rgba(0,0,0,0.5); width: 100%; max-width: 480px; }
        .title-register { color: #2e7d32; font-weight: 800; text-transform: uppercase; text-align: center; margin-bottom: 25px; font-size: 1.3rem; letter-spacing: 1px; }
        .form-group { margin-bottom: 15px; display: flex; align-items: center; }
        .form-label { min-width: 130px; font-weight: 700; color: #555; font-size: 0.8rem; text-align: left; margin: 0; }
        
        .input-wrapper { position: relative; flex: 1; display: flex; align-items: center; }
        .form-control { border-radius: 10px; height: 38px; font-size: 0.85rem; flex: 1; border: 1px solid #ced4da; width: 100%; padding-right: 40px; }
        .form-control:focus { border-color: #33cccc; box-shadow: 0 0 0 0.2rem rgba(51, 204, 204, 0.25); }

        .toggle-password { position: absolute; right: 12px; top: 50%; transform: translateY(-50%); cursor: pointer; color: #888; font-size: 0.95rem; z-index: 10; }
        .btn-register { background-color: #33cccc; color: white; border: none; border-radius: 12px; padding: 12px; width: 100%; font-weight: 700; text-transform: uppercase; margin-top: 15px; transition: 0.3s; }
        .btn-register:hover { background-color: #2bbbb3; transform: translateY(-1px); }
        .back-link { display: block; text-align: center; margin-top: 15px; font-size: 0.85rem; font-weight: 700; color: #0056b3; text-decoration: none; }
        .back-link:hover { text-decoration: underline; }
    </style>
</head>
<body>
    <div class="register-card">
        <h4 class="title-register">ĐĂNG KÝ NHÂN VIÊN</h4>
        <%-- SỬA: Trỏ action về EmployeeServlet với tham số insert --%>
        <form action="${pageContext.request.contextPath}/employee?action=insert" method="POST">
            <div class="form-group">
                <label class="form-label">MÃ NHÂN VIÊN</label>
                <input type="text" name="id" class="form-control" value="${nextID}" readonly style="background-color: #f8f9fa; padding-right: 12px;">
            </div>
            <div class="form-group">
                <label class="form-label">HỌ VÀ TÊN</label>
                <input type="text" name="fullname" class="form-control" placeholder="Nhập họ tên đầy đủ" required>
            </div>
            <div class="form-group">
                <label class="form-label">SỐ ĐIỆN THOẠI</label>
                <input type="text" name="phone" class="form-control" placeholder="Nhập số điện thoại" required>
            </div>
            <div class="form-group">
                <label class="form-label">USERNAME</label>
                <input type="text" name="user" class="form-control" placeholder="Tên đăng nhập" required>
            </div>
            <div class="form-group">
                <label class="form-label">PASSWORD</label>
                <div class="input-wrapper">
                    <input type="password" name="pass" id="password" class="form-control" placeholder="Mật khẩu" required>
                    <i class="fa-solid fa-eye-slash toggle-password" id="togglePassword"></i>
                </div>
            </div>
            <div class="form-group">
                <label class="form-label">PHÂN QUYỀN</label>
                <select name="role" class="form-control">
                    <option value="Nhân viên">Nhân viên</option>
                    <option value="Admin">Admin</option>
                </select>
            </div>
            <c:if test="${not empty error}">
                <p style="color: #ff3333; font-size: 0.8rem; text-align: center; font-weight: 600; margin-top: 10px;">${error}</p>
            </c:if>
            <button type="submit" class="btn-register">Xác nhận đăng ký</button>
            <%-- SỬA: Dùng contextPath để quay về trang chủ chính xác --%>
            <a href="${pageContext.request.contextPath}/home" class="back-link">Quay lại Trang chủ</a>
        </form>
    </div>
    <script>
        const togglePassword = document.querySelector('#togglePassword');
        const passwordInput = document.querySelector('#password');
        togglePassword.addEventListener('click', function () {
            const type = passwordInput.getAttribute('type') === 'password' ? 'text' : 'password';
            passwordInput.setAttribute('type', type);
            this.classList.toggle('fa-eye');
            this.classList.toggle('fa-eye-slash');
        });
    </script>
</body>
</html>