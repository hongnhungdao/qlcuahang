<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Quên mật khẩu - Vương Hương Pharmacy</title>
    <link rel="stylesheet" href="css/bootstrap.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@600;700&display=swap" rel="stylesheet">
    
    <style>
        body {
            background: linear-gradient(rgba(0,0,0,0.4), rgba(0,0,0,0.4)), 
                        url('${pageContext.request.contextPath}/img/ANH.jpg') no-repeat center center fixed;
            background-size: cover; height: 100vh; display: flex; 
            align-items: center; justify-content: center; 
            font-family: 'Quicksand', sans-serif; margin: 0;
        }

        .forgot-card {
            background: rgba(255, 255, 255, 0.95); 
            padding: 35px 30px; 
            border-radius: 25px;
            box-shadow: 0 15px 35px rgba(0,0,0,0.5); 
            width: 100%;
            max-width: 380px; /* Khung nhỏ gọn theo ý bạn */
            text-align: center;
            box-sizing: border-box; /* Đảm bảo padding không làm tăng chiều rộng */
        }

        .logo-circle {
            background: #33cccc; color: white; width: 55px; height: 55px; 
            line-height: 55px; border-radius: 50%; display: inline-block; 
            font-weight: 700; font-size: 1.4rem; margin-bottom: 15px;
        }

        .title-text {
            color: #2e7d32; font-weight: 800; text-transform: uppercase; 
            margin-bottom: 30px; font-size: 1.15rem;
        }

        /* --- SỬA LỖI TRÀN KHUNG TẠI ĐÂY --- */
        .form-group { 
            margin-bottom: 22px; 
            display: flex; 
            align-items: center; 
            width: 100%;
        }

        .form-label { 
            flex: 0 0 100px; /* Cố định độ rộng nhãn là 100px */
            text-align: left; 
            color: #555; 
            font-weight: 700; 
            font-size: 0.75rem; 
            margin-right: 10px;
        }

        .input-wrapper { 
            flex: 1; /* Ô nhập liệu tự động lấy phần diện tích còn lại, không bao giờ tràn */
        }

        .form-control { 
            border-radius: 10px; 
            height: 38px; 
            font-size: 0.85rem; 
            border: 1px solid #ddd; 
            padding: 0 12px; 
            width: 100%; 
            background: #fdfdfd;
            box-sizing: border-box;
        }

        .btn-submit { 
            background-color: #33cccc; color: white; border: none; 
            border-radius: 10px; padding: 12px; width: 100%; 
            font-weight: 700; text-transform: uppercase; margin-top: 10px; 
            transition: 0.3s; font-size: 0.85rem;
        }

        .btn-submit:hover { 
            background-color: #2bbbb3; 
            transform: translateY(-1px);
        }

        .back-link { 
            display: block; margin-top: 18px; font-size: 0.8rem; 
            font-weight: 600; color: #0056b3; text-decoration: none; 
        }
    </style>
</head>
<body>

    <div class="forgot-card">
        <div class="logo-circle">HV</div>
        <h5 class="title-text">Lấy lại mật khẩu</h5>

        <form action="forgotpassword" method="POST">
            <div class="form-group">
                <label class="form-label">USERNAME</label>
                <div class="input-wrapper">
                    <input type="text" name="user" class="form-control" placeholder="Tên đăng nhập" required>
                </div>
            </div>

            <div class="form-group">
                <label class="form-label">SỐ ĐIỆN THOẠI</label>
                <div class="input-wrapper">
                    <input type="text" name="phone" class="form-control" placeholder="Số điện thoại" required>
                </div>
            </div>

            <c:if test="${not empty error}">
                <div style="color: #ff3333; font-weight: 600; font-size: 0.75rem; margin-bottom: 12px; text-align: center;">
                    ${error}
                </div>
            </c:if>

            <button type="submit" class="btn-submit">Xác nhận cấp lại</button>
            <a href="login.jsp" class="back-link">Quay lại đăng nhập</a>
        </form>
    </div>

</body>
</html>