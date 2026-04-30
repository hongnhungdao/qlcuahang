<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Thùng Rác - Quản Lý Thuốc</title>
    <!-- Nhớ trỏ đúng đường dẫn CSS/Bootstrap giống trang admin-product.jsp của bạn -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
    <style>
        /* Khung trắng bo góc giống thiết kế của bạn */
        .content-box {
            background: #fff;
            border-radius: 10px;
            padding: 20px;
            box-shadow: 0 4px 8px rgba(0,0,0,0.1);
            margin-top: 30px;
        }
        .table th {
            background-color: #212529;
            color: #fff;
            text-align: center;
        }
        .table td {
            vertical-align: middle;
            text-align: center;
        }
        .img-thumb { 
        width: 45px; 
        height: 45px; 
        object-fit: cover; 
        border-radius: 6px; 
        border: 1px solid #eee; 
        }

       
        .table td {
            font-size: 0.85rem;
            vertical-align: middle;
        }
    </style>
</head>
<body style="background-color: #f4f7f6;">

    <%@include file="../common/header.jspf" %>

    <div class="container">
        <!-- Khu vực thông báo (Message) -->
        <c:if test="${not empty sessionScope.message}">
            <div class="alert alert-${sessionScope.msgType} alert-dismissible fade show mt-3" role="alert">
                ${sessionScope.message}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
            <c:remove var="message" scope="session" />
            <c:remove var="msgType" scope="session" />
        </c:if>

        <!-- Box nội dung chính -->
        <div class="content-box">
            <h3 class="text-center text-danger mb-4 fw-bold">THÙNG RÁC - THUỐC ĐÃ XÓA</h3>
            
            <div class="d-flex justify-content-between mb-3">
                <!-- Nút quay lại danh sách -->
                <a href="${pageContext.request.contextPath}/product-manager?action=list" class="btn btn-secondary text-white fw-bold">
                    <i class="fas fa-arrow-left"></i> Quay lại danh sách
                </a>
            </div>

            <!-- Bảng danh sách thuốc trong thùng rác -->
            <div class="table-responsive">
                <table class="table table-hover table-bordered">
                    <thead>
                        <tr>
                            <th>MÃ</th>
                            <th>ẢNH</th>
                            <th>TÊN THUỐC</th>
                            <th>ĐƠN GIÁ</th>
                            <th>ĐƠN VỊ</th>
                            <th>HÀNH ĐỘNG</th>
                        </tr>
                    </thead>
                    <tbody>
                        <!-- Kiểm tra nếu thùng rác rỗng -->
                        <c:if test="${empty productList}">
                            <tr>
                                <td colspan="6" class="text-center text-muted fst-italic">
                                    <br>Thùng rác trống. Không có thuốc nào bị xóa.<br><br>
                                </td>
                            </tr>
                        </c:if>

                        <!-- Duyệt danh sách thuốc đã xóa -->
                        <c:forEach items="${productList}" var="item">
                            <tr>
                                <td class="fw-bold">${item.id}</td>
                                <td>
                                    <img src="${pageContext.request.contextPath}/img/${item.image}" class="img-thumb" 
                                         onerror="this.src='https://placehold.co/50x50?text=No+Image';">
                                </td>
                                <td>${item.name}</td>
                                <td class="text-danger fw-bold">
                                    <fmt:formatNumber value="${item.price}" pattern="#,###"/> VNĐ
                                </td>
                                <td><span class="badge bg-light text-dark border">${item.unit}</span></td>
                                <td>
                                    <!-- Nút Khôi phục -->
                                    <a href="${pageContext.request.contextPath}/product-manager?action=restore&id=${item.id}" 
                                       class="btn btn-success btn-sm fw-bold"
                                       onclick="return confirm('Bạn có chắc chắn muốn khôi phục thuốc [ ${item.name} ] không?');">
                                        <i class="fas fa-undo"></i> Khôi phục
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            
        </div> <!-- End content-box -->
    </div> <!-- End container -->
    <%@include file="../common/footer.jspf" %>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>