<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Thay đổi mật khẩu - Vương Hương</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@600;700;800&display=swap" rel="stylesheet">
    
    <style>
        body { 
            background: linear-gradient(rgba(0,0,0,0.4), rgba(0,0,0,0.4)), 
                        url('${pageContext.request.contextPath}/img/ANH.jpg') no-repeat center center fixed; 
            background-size: cover; font-family: 'Quicksand', sans-serif; 
            display: flex; align-items: center; justify-content: center; min-height: 100vh; margin: 0; 
        }
        .change-card { 
            background: rgba(255, 255, 255, 0.95); padding: 35px 30px; border-radius: 25px; 
            box-shadow: 0 15px 35px rgba(0,0,0,0.5); width: 100%; max-width: 500px; 
        }
        .title-change { color: #2e7d32; font-weight: 900; text-transform: uppercase; text-align: center; margin-bottom: 25px; }
        .form-group { margin-bottom: 15px; position: relative; }
        .form-label { font-weight: 700; color: #555; font-size: 0.85rem; margin-bottom: 5px; display: block; }
        .input-wrapper { position: relative; }
        .form-control { border-radius: 10px; padding-right: 40px; height: 42px; font-size: 0.9rem; }
        
        /* CSS cho icon mắt - đổi màu teal cho đồng bộ */
        .toggle-password { 
            position: absolute; right: 12px; top: 50%; transform: translateY(-50%); 
            cursor: pointer; color: #888; transition: 0.3s; 
        }
        .toggle-password:hover { color: #33cccc; }
        
        .btn-submit { background-color: #33cccc; color: white; border: none; border-radius: 12px; padding: 12px; width: 100%; font-weight: 700; text-transform: uppercase; margin-top: 20px; transition: 0.3s; }
        .btn-submit:hover { background-color: #2bbbb3; transform: translateY(-2px); }
    </style>
</head>
<body>
    <div class="change-card">
        <h4 class="title-change">THAY ĐỔI MẬT KHẨU</h4>
        <form action="${pageContext.request.contextPath}/auth?action=changepass" method="POST">
            
            <%-- 1. THÊM MỚI: Ô USERNAME CÓ ICON MẮT --%>
            <div class="form-group">
                <label class="form-label">TÊN ĐĂNG NHẬP (USERNAME)</label>
                <div class="input-wrapper">
                    <input type="text" name="userTarget" id="userTarget" class="form-control" placeholder="Nhập username cần đổi" required>
                    <i class="fa-solid fa-eye toggle-password" onclick="togglePass('userTarget', this)"></i>
                </div>
            </div>

            <%-- 2. MẬT KHẨU CŨ --%>
            <div class="form-group">
                <label class="form-label">MẬT KHẨU CŨ CỦA BẠN</label>
                <div class="input-wrapper">
                    <input type="password" name="oldPass" id="oldPass" class="form-control" required>
                    <i class="fa-solid fa-eye-slash toggle-password" onclick="togglePass('oldPass', this)"></i>
                </div>
            </div>

            <%-- 3. MẬT KHẨU MỚI --%>
            <div class="form-group">
                <label class="form-label">MẬT KHẨU MỚI</label>
                <div class="input-wrapper">
                    <input type="password" name="newPass" id="newPass" class="form-control" required>
                    <i class="fa-solid fa-eye-slash toggle-password" onclick="togglePass('newPass', this)"></i>
                </div>
            </div>

            <%-- 4. XÁC NHẬN MẬT KHẨU MỚI --%>
            <div class="form-group">
                <label class="form-label">XÁC NHẬN MẬT KHẨU MỚI</label>
                <div class="input-wrapper">
                    <input type="password" name="confirmPass" id="confirmPass" class="form-control" required>
                    <i class="fa-solid fa-eye-slash toggle-password" onclick="togglePass('confirmPass', this)"></i>
                </div>
            </div>

            <%-- Hiển thị thông báo --%>
            <c:if test="${not empty error}">
                <div class="alert alert-danger py-2 mt-2 text-center" style="font-size: 0.8rem; border-radius: 10px;">
                    <i class="fa-solid fa-triangle-exclamation"></i> ${error}
                </div>
            </c:if>
            <c:if test="${not empty mess}">
                <div class="alert alert-success py-2 mt-2 text-center" style="font-size: 0.8rem; border-radius: 10px;">
                    <i class="fa-solid fa-check"></i> ${mess}
                </div>
            </c:if>

            <button type="submit" class="btn-submit">Cập nhật mật khẩu</button>
            <div class="text-center mt-3">
                <a href="${pageContext.request.contextPath}/home" class="text-decoration-none fw-bold text-success small"> Quay lại Trang chủ</a>
            </div>
        </form>
    </div>

    <script>
        function togglePass(inputId, icon) {
            const input = document.getElementById(inputId);
            if (input.type === "password" || (inputId === 'userTarget' && input.type === "text" && icon.classList.contains('fa-eye-slash'))) {
                input.type = (inputId === 'userTarget') ? "text" : "text"; // Username luôn là text nhưng thay đổi icon
                if(inputId !== 'userTarget') input.type = "text";
                
                // Logic đổi icon cho tất cả các ô
                icon.classList.remove("fa-eye-slash");
                icon.classList.add("fa-eye");
            } else {
                if(inputId === 'userTarget') {
                    // Đối với Username, ta dùng icon để báo hiệu "ẩn" nhưng không đổi type input thành password 
                    // (Trừ khi bạn muốn giấu luôn username như mật khẩu)
                    icon.classList.remove("fa-eye");
                    icon.classList.add("fa-eye-slash");
                } else {
                    input.type = "password";
                    icon.classList.remove("fa-eye");
                    icon.classList.add("fa-eye-slash");
                }
            }
        }
    </script>
</body>
</html>