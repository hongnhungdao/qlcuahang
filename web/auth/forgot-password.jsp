<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Lấy lại mật khẩu - Vuong Huong Pharmacy</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@400;600;700&display=swap" rel="stylesheet">
    
    <style>
        /* Thiết lập chung để tránh tràn khung */
        * { box-sizing: border-box; }

        body {
            background: linear-gradient(rgba(0, 0, 0, 0.4), rgba(0, 0, 0, 0.4)), 
                        url('${pageContext.request.contextPath}/img/ANH.jpg') no-repeat center center fixed;
            background-size: cover; height: 100vh; display: flex; align-items: center;
            justify-content: center; font-family: 'Quicksand', sans-serif; margin: 0;
        }
        
        .login-card {
            background: rgba(255, 255, 255, 0.95); 
            border-radius: 20px;
            box-shadow: 0 10px 25px rgba(0,0,0,0.3); 
            width: 90%; max-width: 380px; /* Thu hẹp chiều rộng card */
            padding: 25px 30px; 
            text-align: center;
        }

        .logo-box { margin-bottom: 15px; }
        .hv-symbol {
            background: #33cccc; color: white; width: 50px; height: 50px; line-height: 50px;
            border-radius: 50%; display: inline-block; font-weight: 700; font-size: 1.3rem; margin-bottom: 5px;
        }
        .txt-top { color: #0056b3; font-weight: 700; font-size: 0.85rem; text-transform: uppercase; margin: 0; }
        .line-divider { height: 1.5px; background: #eee; width: 100px; margin: 5px auto; }
        .txt-bottom { color: #2e7d32; font-weight: 800; font-size: 1.6rem; text-transform: uppercase; margin: 0; line-height: 1; }

        .page-title { font-size: 0.95rem; font-weight: 700; color: #555; margin: 15px 0 20px 0; text-transform: uppercase; }

        /* Form Layout: Sửa lỗi tràn khung */
        form { width: 100%; }

        .form-group { 
            margin-bottom: 15px; 
            text-align: left; 
            width: 100%;
        }
        
        .form-label { 
            display: block;
            margin-bottom: 4px; 
            color: #666; 
            font-weight: 700; 
            font-size: 0.75rem; 
        }
        
        .form-control { 
            border-radius: 8px; 
            border: 1px solid #ddd; 
            padding: 8px 12px; 
            height: 38px; /* Chiều cao ngắn lại theo ý bạn */
            font-size: 0.85rem; 
            background: #fdfdfd; 
            width: 100%; /* Sẽ không tràn nhờ box-sizing: border-box */
            display: block;
        }
        
        .form-control:focus {
            border-color: #33cccc;
            outline: none;
            background: #fff;
        }

        .btn-submit {
            background-color: #33cccc; border: none; border-radius: 10px; padding: 10px;
            font-weight: 700; color: white; width: 100%; margin-top: 10px; text-transform: uppercase;
            font-size: 0.85rem; cursor: pointer; transition: 0.2s;
        }
        .btn-submit:hover { background-color: #2bbbb3; }

        .back-link { 
            display: block; color: #2e7d32; text-decoration: none; 
            font-size: 0.75rem; margin-top: 15px; font-weight: 600; 
        }
        .back-link:hover { text-decoration: underline; }

        .error-msg { color: #ff3333; font-size: 0.75rem; font-weight: 600; margin-bottom: 10px; }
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

        <h2 class="page-title">Lấy lại mật khẩu</h2>

        <form action="${pageContext.request.contextPath}/auth" method="POST">
            <input type="hidden" name="action" value="forgot">

            <div class="form-group">
                <label class="form-label">USERNAME</label>
                <input type="text" name="user" class="form-control" placeholder="Tên đăng nhập" required>
            </div>

            <div class="form-group">
                <label class="form-label">SỐ ĐIỆN THOẠI</label>
                <input type="text" name="phone" class="form-control" placeholder="Số điện thoại" required>
            </div>

            <c:if test="${not empty error}">
                <div class="error-msg">${error}</div>
            </c:if>

            <button type="submit" class="btn-submit">Xác nhận gửi</button>
            
            <a href="${pageContext.request.contextPath}/auth?action=login" class="back-link">
                Quay lại Đăng nhập
            </a>
        </form>
    </div>

</body>
</html>