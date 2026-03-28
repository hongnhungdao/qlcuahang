<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Thay đổi mật khẩu - Vương Hương</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@600;700;800&display=swap" rel="stylesheet">
    
    <style>
        body { 
            background: linear-gradient(rgba(0,0,0,0.5), rgba(0,0,0,0.5)), 
                        url('${pageContext.request.contextPath}/img/ANH.jpg') no-repeat center center fixed; 
            background-size: cover; 
            font-family: 'Quicksand', sans-serif; 
            display: flex; align-items: center; justify-content: center; min-height: 100vh; margin: 0; 
        }
        .change-card { 
            background: rgba(255, 255, 255, 0.98); padding: 40px; border-radius: 20px; 
            box-shadow: 0 15px 35px rgba(0,0,0,0.3); width: 100%; max-width: 450px; 
        }
        .title-change { color: #2e7d32; font-weight: 800; text-transform: uppercase; text-align: center; margin-bottom: 30px; }
        .form-group { margin-bottom: 20px; }
        .form-label { font-weight: 700; color: #444; font-size: 0.8rem; margin-bottom: 8px; display: block; text-transform: uppercase; }
        .input-wrapper { position: relative; }
        .form-control { border-radius: 10px; height: 45px; font-size: 0.95rem; border: 1px solid #ddd; }
        .form-control:focus { border-color: #33cccc; box-shadow: 0 0 0 0.25rem rgba(51, 204, 204, 0.25); outline: none; }
        
        /* Padding riêng cho ô mật khẩu để không đè vào icon */
        .pass-input { padding-right: 45px; }

        .toggle-password { 
            position: absolute; right: 15px; top: 50%; transform: translateY(-50%); 
            cursor: pointer; color: #999; font-size: 1.1rem; transition: 0.3s; 
        }
        .toggle-password:hover { color: #33cccc; }
        
        .btn-submit { 
            background-color: #33cccc; color: white; border: none; border-radius: 10px; 
            padding: 12px; width: 100%; font-weight: 700; text-transform: uppercase; margin-top: 10px; transition: 0.3s; 
        }
        .btn-submit:hover { background-color: #2bbbb3; transform: translateY(-1px); }
        .back-home { color: #2e7d32; text-decoration: none; font-weight: 700; font-size: 0.9rem; }
    </style>
</head>
<body>

    <div class="change-card">
        <h3 class="title-change">Thay đổi mật khẩu</h3>
        
        <form action="${pageContext.request.contextPath}/employee?action=doChangePass" method="POST">
            
            <%-- 1. Username: LUÔN HIỆN CHỮ, KHÔNG CÓ ICON MẮT --%>
            <div class="form-group">
                <label class="form-label">Tên đăng nhập (Username)</label>
                <div class="input-wrapper">
                    <input type="text" name="userTarget" id="userTarget" 
                           class="form-control" placeholder="Nhập username" required>
                </div>
            </div>

            <%-- 2. Mật khẩu cũ: MẶC ĐỊNH ẨN, ICON MẮT GẠCH CHÉO --%>
            <div class="form-group">
                <label class="form-label">Mật khẩu cũ</label>
                <div class="input-wrapper">
                    <input type="password" name="oldPass" id="oldPass" 
                           class="form-control pass-input" placeholder="Nhập mật khẩu cũ" required>
                    <i class="fa-solid fa-eye-slash toggle-password" onclick="togglePass('oldPass', this)"></i>
                </div>
            </div>

            <%-- 3. Mật khẩu mới: MẶC ĐỊNH ẨN, ICON MẮT GẠCH CHÉO --%>
            <div class="form-group">
                <label class="form-label">Mật khẩu mới</label>
                <div class="input-wrapper">
                    <input type="password" name="newPass" id="newPass" 
                           class="form-control pass-input" placeholder="Nhập mật khẩu mới" required>
                    <i class="fa-solid fa-eye-slash toggle-password" onclick="togglePass('newPass', this)"></i>
                </div>
            </div>

            <%-- 4. Xác nhận mật khẩu mới: MẶC ĐỊNH ẨN, ICON MẮT GẠCH CHÉO --%>
            <div class="form-group">
                <label class="form-label">Xác nhận mật khẩu mới</label>
                <div class="input-wrapper">
                    <input type="password" name="confirmPass" id="confirmPass" 
                           class="form-control pass-input" placeholder="Xác nhận lại" required>
                    <i class="fa-solid fa-eye-slash toggle-password" onclick="togglePass('confirmPass', this)"></i>
                </div>
            </div>

            <%-- Thông báo --%>
            <c:if test="${not empty error}">
                <div class="alert alert-danger py-2 mt-2 text-center" style="font-size: 0.85rem; border-radius: 8px;">
                    ${error}
                </div>
            </c:if>
            <c:if test="${not empty mess}">
                <div class="alert alert-success py-2 mt-2 text-center" style="font-size: 0.85rem; border-radius: 8px;">
                    ${mess}
                </div>
            </c:if>

            <button type="submit" class="btn-submit">Cập nhật mật khẩu</button>
            
            <div class="text-center mt-4">
                <a href="${pageContext.request.contextPath}/home" class="back-home"> Quay lại Trang chủ </a>
            </div>
        </form>
    </div>

    <script>
        function togglePass(inputId, icon) {
            const input = document.getElementById(inputId);
            
            if (input.type === "password") {
                // ĐANG ẨN (dấu chấm) -> HIỆN CHỮ + MỞ MẮT
                input.type = "text";
                icon.classList.remove("fa-eye-slash");
                icon.classList.add("fa-eye");
            } else {
                // ĐANG HIỆN CHỮ -> ẨN DẤU CHẤM + MẮT GẠCH
                input.type = "password";
                icon.classList.remove("fa-eye");
                icon.classList.add("fa-eye-slash");
            }
        }
    </script>
</body>
</html>