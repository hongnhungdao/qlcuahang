<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Quản Lý Nhân Viên - Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <style>
        body { background-color: #f8f9fa; }
        .main-container { 
            padding: 30px; 
            background: white; 
            border-radius: 15px; 
            box-shadow: 0 0 15px rgba(0,0,0,0.05); 
            margin-top: 10px; 
        }
        .table thead { background-color: #33cccc; color: white; }
        .badge-role { font-size: 0.85rem; padding: 5px 10px; }
        
        /* CSS cho thanh tìm kiếm nằm ngoài */
        .search-outer-wrapper { 
            max-width: 700px; 
            margin: 30px auto 20px; 
        }
        .search-bar {
            background: white;
            border-radius: 50px; /* Bo tròn hoàn toàn cho hiện đại */
            padding: 5px 10px;
            border: 1px solid #33cccc;
        }
        .search-input { border: none !important; box-shadow: none !important; }
        .input-group-text { background: transparent !important; border: none !important; }
        .btn-search { 
            border-radius: 40px !important; 
            background-color: #33cccc !important; 
            border: none !important;
            padding: 8px 25px !important;
        }
    </style>
</head>
<body>
    <%@include file="../common/header.jspf" %>

    <div class="container">
        <%-- THANH TÌM KIẾM NẰM NGOÀI, TRÊN TIÊU ĐỀ --%>
        <div class="search-outer-wrapper">
            <form action="${pageContext.request.contextPath}/employee?action=search" method="POST">
                <div class="input-group search-bar shadow-sm">
                    <span class="input-group-text">
                        <i class="fa-solid fa-magnifying-glass text-muted"></i>
                    </span>
                    <input type="text" name="txtSearch" class="form-control search-input" 
                           placeholder="Tìm nhanh theo tên hoặc số điện thoại..." 
                           value="${lastSearch}">
                    
                    <button class="btn btn-success btn-search fw-bold text-white" type="submit">Tìm kiếm</button>
                    
                    <c:if test="${not empty lastSearch}">
                        <a href="${pageContext.request.contextPath}/employee?action=list" class="btn btn-link text-muted text-decoration-none">Hủy</a>
                    </c:if>
                </div>
            </form>
        </div>

        <div class="main-container">
            <%-- TIÊU ĐỀ NẰM TRONG KHUNG DANH SÁCH --%>
            <h3 class="text-center text-success fw-bold mb-4">DANH SÁCH NHÂN VIÊN</h3>
            
            <c:if test="${not empty mess}">
                <div class="alert alert-success alert-dismissible fade show text-center fw-bold" role="alert">
                    <i class="fa-solid fa-circle-check"></i> ${mess}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>
            
            <c:if test="${not empty error}">
                <div class="alert alert-danger alert-dismissible fade show text-center fw-bold" role="alert">
                    <i class="fa-solid fa-triangle-exclamation"></i> ${error}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <table class="table table-hover align-middle shadow-sm">
                <thead class="table-dark">
                    <tr>
                        <th>Mã NV</th>
                        <th>Họ Tên</th>
                        <th>Số Điện Thoại</th>
                        <th>Tên Đăng Nhập</th>
                        <th>Quyền</th>
                        <th class="text-center">Hành Động</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="e" items="${listE}">
                        <tr>
                            <td class="fw-bold text-primary">${e.employeeId}</td>
                            <td>${e.fullName}</td>
                            <td>${e.phone}</td> 
                            <td>${e.username}</td>
                            <td>
                                <span class="badge ${e.role == 'Admin' ? 'bg-danger' : 'bg-info'} badge-role">
                                    ${e.role}
                                </span>
                            </td>
                            <td class="text-center">
                                <a href="${pageContext.request.contextPath}/employee?action=edit&id=${e.employeeId}" 
                                   class="btn btn-warning btn-sm shadow-sm">
                                    <i class="fa-solid fa-user-pen"></i> Sửa
                                </a>
                                <a href="${pageContext.request.contextPath}/employee?action=delete&id=${e.employeeId}" 
                                   class="btn btn-danger btn-sm shadow-sm" 
                                   onclick="return confirm('Bạn có chắc muốn xóa nhân viên này?')">
                                    <i class="fa-solid fa-trash-can"></i> Xóa
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty listE}">
                        <tr>
                            <td colspan="6" class="text-center text-muted py-4">Không tìm thấy nhân viên nào phù hợp.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <%@include file="../common/footer.jspf" %>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>