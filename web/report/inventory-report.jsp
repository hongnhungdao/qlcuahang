<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Thống Kê Tồn Kho - Nhà thuốc Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <style>
        .card-stat { border-left: 5px solid #33cccc; }
        .low-stock { background-color: #fff5f5; color: #dc3545; font-weight: bold; }
        .badge-low { background-color: #dc3545; }
        .badge-ok { background-color: #28a745; }
    </style>
</head>
<body class="bg-light">

    <%-- INCLUDE HEADER CHUNG CỦA BẠN --%>
    <%@include file="../common/header.jspf" %>

    <div class="container mt-4 mb-5">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h4 class="fw-bold text-dark"><i class="bi bi-box-seam me-2"></i>Thống Kê Tồn Kho Thực Tế</h4>
            <button class="btn btn-success shadow-sm" onclick="window.print()">
                <i class="bi bi-printer me-1"></i> Xuất báo cáo (PDF)
            </button>
        </div>

        <div class="row g-3 mb-4">
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-3 card-stat">
                    <div class="text-muted small uppercase fw-bold">Tổng mặt hàng</div>
                    <div class="fs-3 fw-bold">120</div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-3" style="border-left: 5px solid #ffc107;">
                    <div class="text-muted small uppercase fw-bold">Sắp hết hàng (< 10)</div>
                    <div class="fs-3 fw-bold text-warning">08</div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-3" style="border-left: 5px solid #dc3545;">
                    <div class="text-muted small uppercase fw-bold">Đã hết hàng</div>
                    <div class="fs-3 fw-bold text-danger">02</div>
                </div>
            </div>
        </div>

        <div class="card shadow-sm border-0">
            <div class="card-body p-0">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th class="ps-3">Mã Thuốc</th>
                            <th>Tên Thuốc</th>
                            <th>Danh Mục</th>
                            <th class="text-center">Số Lượng Tồn</th>
                            <th>Đơn Vị</th>
                            <th>Trạng Thái</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${inventoryList}">
                            <tr class="${item.stockQuantity <= 10 ? 'low-stock' : ''}">
                                <td class="ps-3 fw-bold">${item.productId}</td>
                                <td>${item.productName}</td>
                                <td><span class="text-muted">${item.categoryName}</span></td>
                                <td class="text-center fs-5">${item.stockQuantity}</td>
                                <td>${item.unit}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${item.stockQuantity <= 10}">
                                            <span class="badge badge-low text-white p-2">
                                                <i class="bi bi-exclamation-triangle me-1"></i>Cần nhập thêm
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-ok text-white p-2">Ổn định</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <%@include file="../common/footer.jspf" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>