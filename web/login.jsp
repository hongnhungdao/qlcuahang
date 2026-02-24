<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login - Vuong Huong Pharmacy</title>
    <link rel="stylesheet" href="css/bootstrap.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@400;600;700&display=swap" rel="stylesheet">
    
    <style>
        body {
            background: linear-gradient(rgba(0, 0, 0, 0.4), rgba(0, 0, 0, 0.4)), 
                        url('${pageContext.request.contextPath}/img/ANH.jpg') no-repeat center center fixed;
            background-size: cover;
            height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            font-family: 'Quicksand', sans-serif;
            margin: 0;
        }

        .login-card {
            background: rgba(255, 255, 255, 0.95);
            border: none;
            border-radius: 25px;
            box-shadow: 0 15px 35px rgba(0,0,0,0.5);
            width: 100%;
            max-width: 450px;
            min-height: 520px;
            display: flex;
            flex-direction: column;
        }

        .card-body {
            display: flex;
            flex-direction: column;
            justify-content: center;
            padding: 40px !important;
            /* Đảm bảo mọi thứ bên trong card-body đều được căn giữa */
            text-align: center; 
        }

        /* Logo Section */
        .logo-box { margin-bottom: 30px; }
        .hv-symbol {
            background: #33cccc;
            color: white;
            width: 60px; height: 60px; line-height: 60px;
            border-radius: 50%; display: inline-block;
            font-weight: 700; font-size: 1.6rem; margin-bottom: 12px;
        }
        .txt-top { color: #0056b3; font-weight: 800; font-size: 1.2rem; text-transform: uppercase; margin: 0; }
        .line-divider { height: 2px; background: #eee; width: 180px; margin: 8px auto; }
        .txt-bottom { color: #2e7d32; font-weight: 800; font-size: 2.4rem; text-transform: uppercase; margin: 0; line-height: 1; }

        /* Form Group Alignment */
        .form-group {
            margin-bottom: 20px;
            display: flex;
            flex-direction: row; 
            align-items: center;
            justify-content: center; 
        }

        .form-label {
            min-width: 100px; 
            margin-bottom: 0;
            margin-right: 10px;
            text-align: right; 
            color: #555;
            font-weight: 700;
        }

        .form-control {
            border-radius: 12px;
            padding: 10px 15px;
            border: 1px solid #ddd;
            background: #fdfdfd;
            max-width: 250px; 
        }

        /* Nút Đăng nhập */
        .btn-signin {
            background-color: #33cccc;
            border: none;
            border-radius: 12px;
            padding: 14px;
            font-weight: 700;
            color: white;
            transition: 0.3s;
            width: 100%;
            max-width: 360px; 
            margin: 10px auto;
            text-transform: uppercase;
        }

        .btn-signin:hover { background-color: #2bbbb3; transform: translateY(-2px); }

        /* Định dạng các liên kết dưới nút bấm */
        .forgot-link {
            display: block;
            color: #2e7d32;
            text-decoration: none;
            font-size: 0.85rem;
            font-weight: 600;
            margin-top: 15px; /* Tạo khoảng cách với nút phía trên */
            margin-bottom: 5px;
        }

        .register-link {
            display: block;
            color: #0056b3;
            text-decoration: none;
            font-size: 0.95rem;
            font-weight: 600;
        }

        .forgot-link:hover, .register-link:hover { text-decoration: underline; }
    </style>
</head>
<body>

    <div class="card login-card">
        <div class="card-body">
            <div class="logo-box">
                <div class="hv-symbol">HV</div>
                <p class="txt-top">Nhà thuốc</p>
                <div class="line-divider"></div>
                <p class="txt-bottom">Vương Hương</p>
            </div>

            <form action="login" method="POST">
                <div class="form-group">
                    <label class="form-label small">USERNAME</label>
                    <input type="text" name="username" class="form-control" placeholder="Nhập tên đăng nhập" required>
                </div>
                
                <div class="form-group">
                    <label class="form-label small">PASSWORD</label>
                    <input type="password" name="password" class="form-control" placeholder="••••••••" required>
                </div>
                <c:if test="${not empty mess}">
                    <div style="color: #ff3333; font-weight: 600; text-align: center; margin-bottom: 10px;">
                        ${mess}
                    </div>
                </c:if>
                <button type="submit" class="btn btn-primary btn-signin">Đăng Nhập</button>

                <a href="forgot-password.jsp" class="forgot-link">Quên mật khẩu?</a>
                <a href="register.jsp" class="register-link">Chưa có tài khoản? Đăng ký ngay</a>
            </form>
        </div>
    </div>

</body>
</html>