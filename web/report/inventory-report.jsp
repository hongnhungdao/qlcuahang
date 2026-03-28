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
        .low-stock { background-color: #fff5f5 !important; color: #dc3545; font-weight: bold; }
        .badge-low { background-color: #dc3545; }
        .badge-ok { background-color: #28a745; }
        /* Ẩn các nút khi in PDF */
        @media print {
            .btn, .main-header, .sub-menu-bar, footer { display: none !important; }
            .container { max-width: 100% !important; width: 100% !important; margin: 0 !important; padding: 0 !important; }
            .shadow-sm { box-shadow: none !important; }
        }
    </style>
</head>
<body class="bg-light">

    <%-- Đảm bảo đường dẫn này đúng với cấu trúc: lùi 1 cấp rồi vào common --%>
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
                    <div class="fs-3 fw-bold">${inventoryList.size()}</div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-3" style="border-left: 5px solid #ffc107;">
                    <div class="text-muted small uppercase fw-bold">Sắp hết hàng (< 10)</div>
                    <div class="fs-3 fw-bold text-warning">
                        <c:set var="countLow" value="0" />
                        <c:forEach var="i" items="${inventoryList}">
                            <c:if test="${i.stockQuantity <= 10 && i.stockQuantity > 0}"><c:set var="countLow" value="${countLow + 1}" /></c:if>
                        </c:forEach>
                        ${countLow}
                    </div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-3" style="border-left: 5px solid #dc3545;">
                    <div class="text-muted small uppercase fw-bold">Đã hết hàng</div>
                    <div class="fs-3 fw-bold text-danger">
                        <c:set var="countEmpty" value="0" />
                        <c:forEach var="i" items="${inventoryList}">
                            <c:if test="${i.stockQuantity <= 0}"><c:set var="countEmpty" value="${countEmpty + 1}" /></c:if>
                        </c:forEach>
                        ${countEmpty}
                    </div>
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
                                <td><span class="badge bg-light text-dark border">${item.unit}</span></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${item.stockQuantity <= 0}">
                                            <span class="badge bg-dark text-white p-2">Hết hàng</span>
                                        </c:when>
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
</body>
</html>
