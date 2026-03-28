<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Login - Vuong Huong Pharmacy</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@400;600;700&display=swap" rel="stylesheet">
    
    <style>
        body {
            background: linear-gradient(rgba(0, 0, 0, 0.4), rgba(0, 0, 0, 0.4)), 
                        url('${pageContext.request.contextPath}/img/ANH.jpg') no-repeat center center fixed;
            background-size: cover; height: 100vh; display: flex; align-items: center;
            justify-content: center; font-family: 'Quicksand', sans-serif; margin: 0;
        }
        
        .login-card {
            background: rgba(255, 255, 255, 0.95); 
            border: none; border-radius: 20px;
            box-shadow: 0 10px 25px rgba(0,0,0,0.3); 
            width: 90%; max-width: 400px; /* Thêm width 90% để an toàn trên di động */
            padding: 30px 25px;
            text-align: center;
            box-sizing: border-box; /* Đảm bảo padding không làm tăng chiều rộng card */
        }

        .logo-box { margin-bottom: 20px; }
        .hv-symbol {
            background: #33cccc; color: white; width: 55px; height: 55px; line-height: 55px;
            border-radius: 50%; display: inline-block; font-weight: 700; font-size: 1.4rem; margin-bottom: 8px;
        }
        .txt-top { color: #0056b3; font-weight: 700; font-size: 0.9rem; text-transform: uppercase; margin: 0; }
        .line-divider { height: 1.5px; background: #ddd; width: 100px; margin: 5px auto; }
        .txt-bottom { color: #2e7d32; font-weight: 800; font-size: 1.8rem; text-transform: uppercase; margin: 0; line-height: 1; }

        .form-group { 
            margin-bottom: 12px; 
            display: flex; 
            align-items: center; 
            width: 100%; /* Ép form-group luôn nằm trong card */
        }
        
        .form-label { 
            min-width: 90px; 
            margin-right: 10px; 
            text-align: right; 
            color: #555; 
            font-weight: 700; 
            font-size: 0.75rem; 
            margin-bottom: 0; 
        }
        
        .input-wrapper { 
            position: relative; 
            flex: 1; 
            min-width: 0; /* Quan trọng: giúp flex item không bị tràn */
        }
        
        .form-control { 
            border-radius: 8px; border: 1px solid #ddd; 
            padding: 5px 35px 5px 10px; 
            height: 35px; font-size: 0.85rem; background: #fdfdfd; 
            width: 100%; /* Đảm bảo input luôn đầy wrapper */
            box-sizing: border-box; /* Đảm bảo padding không đẩy rộng input */
        }

        .toggle-password { 
            position: absolute; 
            right: 10px; 
            top: 50%; 
            transform: translateY(-50%); 
            cursor: pointer; 
            color: #888; 
            font-size: 0.85rem; 
            z-index: 10;
        }

        .btn-signin {
            background-color: #33cccc; border: none; border-radius: 10px; padding: 10px;
            font-weight: 700; color: white; width: 100%; margin-top: 10px; text-transform: uppercase;
            font-size: 0.9rem; transition: 0.3s;
        }
        .btn-signin:hover { background-color: #2bbbb3; transform: translateY(-1px); }

        .forgot-link { 
            display: block; color: #2e7d32; text-decoration: none; 
            font-size: 0.8rem; margin-top: 20px; font-weight: 600; 
        }
        .forgot-link:hover { text-decoration: underline; }

        .error-msg { color: #ff3333; font-size: 0.75rem; font-weight: 600; margin-top: 5px; }
    </style>
</head>
<body>

    <div class="login-card">
        <div class="logo-box">
            <div class="hv-symbol">HV</div>
            <p class="txt-top">Nhà thuốc</p>
            <div class="line-divider"></div>
            <p class="txt-bottom">Vương Hương</p>
        </div>

        <form action="${pageContext.request.contextPath}/auth" method="POST">
            <input type="hidden" name="action" value="login">

            <div class="form-group">
                <label class="form-label">USERNAME</label>
                <div class="input-wrapper"> 
                    <input type="text" name="user" class="form-control" placeholder="Tên đăng nhập" required>
                </div>
            </div>

            <div class="form-group">
                <label class="form-label">PASSWORD</label>
                <div class="input-wrapper">
                    <input type="password" name="pass" id="password" class="form-control" placeholder="•••••" required>
                    <i class="fa-solid fa-eye-slash toggle-password" id="togglePassword"></i>
                </div>
            </div>

            <c:if test="${not empty error}">
                <div class="error-msg">${error}</div>
            </c:if>
            
            <c:if test="${not empty mess}">
                <div class="error-msg" style="color: green;">${mess}</div>
            </c:if>

            <button type="submit" class="btn-signin">Đăng Nhập</button>
            <a href="${pageContext.request.contextPath}/auth?action=forgot" class="forgot-link">Quên mật khẩu?</a>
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