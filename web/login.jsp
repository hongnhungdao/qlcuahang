<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login - Vuong Huong Pharmacy</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <link rel="stylesheet" href="css/bootstrap.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@400;600;700&display=swap" rel="stylesheet">
    
    <style>
        body {
            background: linear-gradient(rgba(0, 0, 0, 0.4), rgba(0, 0, 0, 0.4)), 
                        url('${pageContext.request.contextPath}/img/ANH.jpg') no-repeat center center fixed;
            background-size: cover; height: 100vh; display: flex; align-items: center;
            justify-content: center; font-family: 'Quicksand', sans-serif; margin: 0;
        }
        
        /* 1. Rút ngắn vùng đệm của thân Card */
        .card-body { 
            padding: 40px 40px 10px 40px !important; /* Giảm padding-bottom xuống còn 10px */
            text-align: center; 
        }

        /* 2. Bỏ chiều cao tối thiểu để Card tự co theo nội dung */
        .login-card {
            background: rgba(255, 255, 255, 0.95); 
            border: none; 
            border-radius: 25px;
            box-shadow: 0 15px 35px rgba(0,0,0,0.5); 
            width: 100%; 
            max-width: 450px;
            min-height: auto; /* Đổi từ 520px thành auto để khung tự co ngắn lại */
            display: flex; 
            flex-direction: column;
        }

        /* 3. Xóa bỏ hoàn toàn lề thừa của chữ Quên mật khẩu */
        .forgot-link { 
            display: block; 
            color: #2e7d32; 
            text-decoration: none; 
            font-size: 0.85rem; 
            font-weight: 600; 
            margin-top: 15px; 
            margin-bottom: 20px; /* Không để lề dưới */
            line-height: 1; /* Thu hẹp chiều cao dòng chữ */
        }
        
        /* Logo Section */
        .logo-box { margin-bottom: 25px; }
        .hv-symbol {
            background: #33cccc; color: white; width: 60px; height: 60px; line-height: 60px;
            border-radius: 50%; display: inline-block; font-weight: 700; font-size: 1.6rem; margin-bottom: 12px;
        }
        .txt-top { color: #0056b3; font-weight: 800; font-size: 1.1rem; text-transform: uppercase; margin: 0; }
        .line-divider { height: 2px; background: #eee; width: 150px; margin: 8px auto; }
        .txt-bottom { color: #2e7d32; font-weight: 800; font-size: 2.2rem; text-transform: uppercase; margin: 0; line-height: 1; }

           /* --- Căn chỉnh Form Group nằm ngang --- */
            .form-group {
                margin-bottom: 15px;
                display: flex; /* Ép label và input-wrapper nằm ngang */
                flex-direction: row; 
                align-items: center; /* Căn giữa theo chiều dọc */
                justify-content: center; 
                width: 100%;
            }

            .form-label {
                min-width: 100px; /* Độ rộng cũ của bạn */
                margin-right: 15px;
                margin-bottom: 0 !important; /* Xóa margin-bottom để không bị lệch */
                text-align: right; 
                color: #555;
                font-weight: 700; /* Độ đậm cũ */
                font-size: 0.85rem;
            }

            /* --- Wrapper cố định độ dài và chứa icon --- */
            .input-wrapper {
                position: relative;
                width: 225px; /* Độ dài cố định bạn muốn cho cả 2 ô */
                display: flex;
                align-items: center;
            }

            .form-control {
                border-radius: 10px;
                padding: 6px 12px;
                padding-right: 40px; /* Chừa chỗ cho mắt icon */
                border: 1px solid #ddd;
                background: #fdfdfd;
                width: 100%; 
                height: 34px; /* Chiều cao cố định */
            }

            /* --- Icon mắt nằm trong ô input --- */
            .toggle-password {
                position: absolute;
                right: 10px;
                cursor: pointer;
                color: #888;
                font-size: 0.9rem;
                z-index: 10;
                line-height: 36px; /* Đảm bảo icon luôn nằm giữa theo chiều dọc */
}

        .btn-signin {
            background-color: #33cccc; border: none; border-radius: 12px; padding: 12px;
            font-weight: 700; color: white; transition: 0.3s; width: 100%; max-width: 360px;
            margin: 15px auto 5px; text-transform: uppercase;
        }
        .btn-signin:hover { background-color: #2bbbb3; transform: translateY(-1px); }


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
                    <label class="form-label">USERNAME</label>
                    <div class="input-wrapper"> <input type="text" name="username" class="form-control" placeholder="Nhập tên đăng nhập" required>
                    </div>
                </div>

                <div class="form-group">
                    <label class="form-label">PASSWORD</label>
                    <div class="input-wrapper">
                        <input type="password" name="password" id="password" class="form-control" placeholder="•••••" required>
                        <i class="fa-solid fa-eye-slash toggle-password" id="togglePassword"></i>
                    </div>
                </div>

                <c:if test="${not empty mess}">
                    <div style="color: #ff3333; font-weight: 600; text-align: center; margin-bottom: 10px; font-size: 0.85rem;">
                        ${mess}
                    </div>
                </c:if>

                <button type="submit" class="btn btn-primary btn-signin">Đăng Nhập</button>

                <a href="forgot-password.jsp" class="forgot-link">Quên mật khẩu?</a>
            </form>
        </div>
    </div>

    <script>
        const togglePassword = document.querySelector('#togglePassword');
        const passwordInput = document.querySelector('#password');

        togglePassword.addEventListener('click', function () {
            // Chuyển đổi type input
            const type = passwordInput.getAttribute('type') === 'password' ? 'text' : 'password';
            passwordInput.setAttribute('type', type);
            
            // Đổi icon mắt
            this.classList.toggle('fa-eye');
            this.classList.toggle('fa-eye-slash');
        });
    </script>
</body>
</html>