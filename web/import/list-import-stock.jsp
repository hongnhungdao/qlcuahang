<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>Lịch sử nhập hàng</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
    <style>
        body { background-color: #f8f9fa; font-family: 'Segoe UI', sans-serif; }
        .page-header { background: white; padding: 20px; border-bottom: 1px solid #dee2e6; margin-bottom: 30px; }
        .card { border: none; border-radius: 12px; box-shadow: 0 5px 15px rgba(0,0,0,0.05); }
        .table thead { background-color: #f1f3f5; color: #495057; text-transform: uppercase; font-size: 0.85rem; letter-spacing: 0.5px; }
        .status-badge { padding: 5px 12px; border-radius: 20px; font-size: 0.8rem; font-weight: 600; background-color: #d1e7dd; color: #0f5132; }
        .ma-phieu { color: #0d6efd; font-weight: 700; font-family: monospace; }
        .text-price { color: #dc3545; font-weight: bold; }
    </style>
</head>
<body>
<%@include file="../common/header.jspf" %>

<div class="page-header">
    <div class="container d-flex justify-content-between align-items-center">
        <div>
            <h4 class="fw-bold mb-0"><i class="fas fa-history me-2 text-success"></i>LỊCH SỬ NHẬP KHO</h4>
            <small class="text-muted">Quản trị hệ thống nhập thuốc</small>
        </div>
        <a href="ProviderServlet?action=prepareImport" class="btn btn-success fw-bold">
            <i class="fas fa-plus me-1"></i> LẬP PHIẾU MỚI
        </a>
    </div>
</div>

<div class="container mb-5">
    <div class="card p-4">
        <div class="table-responsive">
            <table class="table table-hover align-middle">
                <thead>
                    <tr>
                        <th class="ps-3">Mã Phiếu</th>
                        <th>Nhà cung cấp</th>
                        <th>Ngày nhập</th>
                        <th>Người thực hiện</th>
                        <th class="text-end">Tổng tiền</th>
                        <th class="text-center">Trạng thái</th>
                        <th class="text-center">Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${importHistory}">
                        <tr>
                            <td class="ps-3"><span class="ma-phieu">${p.id}</span></td>
                            <td><div class="fw-bold">${p.supplierName}</div></td>
                            <td><fmt:formatDate value="${p.importDate}" pattern="dd/MM/yyyy HH:mm"/></td>
                            <td><span class="badge bg-light text-dark border">Admin</span></td> 
                            <td class="text-end fw-bold text-price">
                                <fmt:formatNumber value="${p.totalAmount}" type="number" groupingUsed="true"/> đ
                            </td>
                            <td class="text-center">
                                <span class="status-badge"><i class="fas fa-check-circle me-1"></i> Hoàn thành</span>
                            </td>
                            <td class="text-center">
                                <a href="ProviderServlet?action=viewDetail&id=${p.id}" class="btn btn-sm btn-outline-primary">
                                    <i class="fas fa-eye me-1"></i> Chi tiết
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty importHistory}">
                        <tr>
                            <td colspan="7" class="text-center py-5 text-muted">
                                <i class="fas fa-box-open fa-3x mb-3 d-block"></i> Chưa có dữ liệu phiếu nhập.
                            </td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@include file="../common/footer.jspf" %>
</body>
</html>