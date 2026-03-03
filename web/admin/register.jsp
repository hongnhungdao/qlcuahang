<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Đăng ký nhân viên - Vương Hương</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@600;700;800&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    
    <style>
        body { 
            background: linear-gradient(rgba(0,0,0,0.5), rgba(0,0,0,0.5)), 
                        url('${pageContext.request.contextPath}/img/ANH.jpg') no-repeat center center fixed; 
            background-size: cover; 
            font-family: 'Quicksand', sans-serif; 
            display: flex; align-items: center; justify-content: center; 
            min-height: 100vh; margin: 0; 
        }
        .register-card { 
            background: rgba(255, 255, 255, 0.95); 
            padding: 35px 30px; 
            border-radius: 25px; 
            box-shadow: 0 15px 35px rgba(0,0,0,0.5); 
            width: 100%; 
            max-width: 480px; 
        }
        .title-register { 
            color: #2e7d32; 
            font-weight: 800; 
            text-transform: uppercase; 
            text-align: center; 
            margin-bottom: 25px; 
            font-size: 1.3rem; 
            letter-spacing: 1px; 
        }
        .form-group { margin-bottom: 15px; display: flex; align-items: center; }
        .form-label { 
            min-width: 130px; 
            font-weight: 700; 
            color: #555; 
            font-size: 0.8rem; 
            text-align: left; 
            margin: 0; 
            text-transform: uppercase;
        }
        
        .input-wrapper { position: relative; flex: 1; display: flex; align-items: center; }
        .form-control { 
            border-radius: 10px; 
            height: 40px; 
            font-size: 0.85rem; 
            flex: 1; 
            border: 1px solid #ced4da; 
            width: 100%; 
        }
        .form-control:focus { 
            border-color: #33cccc; 
            box-shadow: 0 0 0 0.2rem rgba(51, 204, 204, 0.25); 
            outline: none;
        }

        .toggle-password { 
            position: absolute; 
            right: 12px; 
            top: 50%; 
            transform: translateY(-50%); 
            cursor: pointer; 
            color: #888; 
            font-size: 0.95rem; 
            z-index: 10; 
        }
        .toggle-password:hover { color: #33cccc; }
        
        .btn-register { 
            background-color: #33cccc; 
            color: white; 
            border: none; 
            border-radius: 12px; 
            padding: 12px; 
            width: 100%; 
            font-weight: 700; 
            text-transform: uppercase; 
            margin-top: 15px; 
            transition: 0.3s; 
        }
        .btn-register:hover { 
            background-color: #2bbbb3; 
            transform: translateY(-1px); 
            box-shadow: 0 5px 15px rgba(51, 204, 204, 0.3);
        }
        .back-link { 
            display: block; 
            text-align: center; 
            margin-top: 15px; 
            font-size: 0.85rem; 
            font-weight: 700; 
            color: #2e7d32; 
            text-decoration: none; 
        }
        .back-link:hover { text-decoration: underline; color: #1b5e20; }
        
        .error-msg {
            color: #ff3333; 
            font-size: 0.8rem; 
            text-align: center; 
            font-weight: 600; 
            margin-top: 10px;
        }
    </style>
</head>
<body>

    <div class="register-card">
        <h4 class="title-register"><i class="fa-solid fa-user-plus"></i> Đăng ký nhân viên</h4>
        
        <%-- ĐÃ SỬA: Action trỏ chính xác về Servlet và truyền action=insert --%>
        <form action="${pageContext.request.contextPath}/employee?action=insert" method="POST">
            
            <div class="form-group">
                <label class="form-label">Mã nhân viên</label>
                <input type="text" name="id" class="form-control" value="${nextID}" readonly >
            </div>

            <div class="form-group">
                <label class="form-label">Họ và tên</label>
                <input type="text" name="fullname" class="form-control" placeholder="Nhập họ tên đầy đủ" required>
            </div>

            <div class="form-group">
                <label class="form-label">Số điện thoại</label>
                <input type="text" name="phone" class="form-control" placeholder="Nhập số điện thoại" required>
            </div>

            <div class="form-group">
                <label class="form-label">Username</label>
                <input type="text" name="user" class="form-control" placeholder="Tên đăng nhập" required>
            </div>

            <div class="form-group">
                <label class="form-label">Password</label>
                <div class="input-wrapper">
                    <input type="password" name="pass" id="password" class="form-control" placeholder="Mật khẩu" required>
                    <i class="fa-solid fa-eye-slash toggle-password" id="togglePassword"></i>
                </div>
            </div>

            <div class="form-group">
                <label class="form-label">Phân quyền</label>
                <select name="role" class="form-control">
                    <option value="Nhân viên">Nhân viên</option>
                    <option value="Admin">Admin</option>
                </select>
            </div>

            <%-- Hiển thị thông báo lỗi nếu Servlet trả về (ví dụ: trùng username) --%>
            <c:if test="${not empty error}">
                <p class="error-msg"><i class="fa-solid fa-circle-exclamation"></i> ${error}</p>
            </c:if>

            <button type="submit" class="btn-register">Xác nhận đăng ký</button>
            
            <a href="${pageContext.request.contextPath}/home" class="back-link">Quay lại Trang chủ   </a>
        </form>
    </div>

    <script>
        const togglePassword = document.querySelector('#togglePassword');
        const passwordInput = document.querySelector('#password');

        togglePassword.addEventListener('click', function () {
            // Chuyển đổi qua lại giữa 'password' và 'text'
            const type = passwordInput.getAttribute('type') === 'password' ? 'text' : 'password';
            passwordInput.setAttribute('type', type);
            
            // Đổi icon mắt
            this.classList.toggle('fa-eye');
            this.classList.toggle('fa-eye-slash');
        });
    </script>
</body>
</html>