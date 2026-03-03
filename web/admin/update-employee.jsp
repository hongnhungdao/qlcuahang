<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Chỉnh sửa nhân viên - Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@600;700;800&display=swap" rel="stylesheet">
    <style>
        body { background-color: #f4f7f6; font-family: 'Quicksand', sans-serif; }
        .update-container { 
            max-width: 600px; margin: 40px auto; background: white; 
            padding: 35px; border-radius: 20px; box-shadow: 0 10px 30px rgba(0,0,0,0.08); 
        }
        .form-label { font-weight: 700; color: #444; font-size: 0.9rem; }
        .btn-update { 
            background-color: #33cccc; color: white; border: none; font-weight: 700; 
            padding: 12px; border-radius: 12px; transition: 0.3s; 
        }
        .btn-update:hover { background-color: #2bbbb3; transform: translateY(-2px); }
        .input-readonly { background-color: #e9ecef !important; font-weight: 700; color: #666; }
    </style>
</head>
<body>
    <%@include file="../common/header.jspf" %>

    <div class="container">
        <div class="update-container">
            <h4 class="text-center fw-bold text-success mb-4">
                <i class="fa-solid fa-user-pen"></i> CHỈNH SỬA THÔNG TIN
            </h4>

            <%-- Action chuyển về /employee, tham số action=update đưa vào input hidden --%>
            <form action="${pageContext.request.contextPath}/employee" method="POST">
                <input type="hidden" name="action" value="update">

                <div class="mb-3">
                    <label class="form-label">MÃ NHÂN VIÊN</label>
                    <%-- QUAN TRỌNG: name phải là employeeId --%>
                    <input type="text" name="employeeId" class="form-control input-readonly" value="${emp.employeeId}" readonly>
                </div>

                <div class="mb-3">
                    <label class="form-label">HỌ VÀ TÊN</label>
                    <input type="text" name="fullname" class="form-control" value="${emp.fullName}" required>
                </div>

                <div class="mb-3">
                    <label class="form-label">SỐ ĐIỆN THOẠI</label>
                    <input type="text" name="phone" class="form-control" value="${emp.phone}" required>
                </div>

                <div class="mb-3">
                    <label class="form-label">TÊN ĐĂNG NHẬP (User)</label>
                    <%-- QUAN TRỌNG: name phải là username --%>
                    <input type="text" name="username" class="form-control" value="${emp.username}" required>
                </div>

                <div class="mb-4">
                    <label class="form-label">PHÂN QUYỀN</label>
                    <select name="role" class="form-select">
                        <option value="Admin" ${emp.role == 'Admin' ? 'selected' : ''}>Quản trị viên (Admin)</option>
                        <option value="Nhân viên" ${emp.role == 'Nhân viên' ? 'selected' : ''}>Nhân viên</option>
                    </select>
                </div>

                <div class="d-grid gap-2">
                    <button type="submit" class="btn-update shadow-sm">LƯU THAY ĐỔI</button>
                    <a href="${pageContext.request.contextPath}/employee?action=list" class="btn btn-light fw-bold text-muted" style="border-radius: 12px;">Hủy bỏ</a>
                </div>
            </form>
        </div>
    </div>

    <%@include file="../common/footer.jspf" %>
</body>
</html>