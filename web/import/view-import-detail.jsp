<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>Chi tiết phiếu nhập - ${importMaster.id}</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
    <style>
        :root { --primary-color: #4e73df; --bg-light: #f4f7f6; }
        body { background-color: var(--bg-light); font-family: 'Segoe UI', sans-serif; }
        .main-card {
            background: white;
            border-radius: 12px;
            border: none;
            box-shadow: 0 0.15rem 1.75rem 0 rgba(58, 59, 69, 0.1);
            padding: 30px;
            margin-top: 20px;
        }
        .header-title { color: var(--primary-color); font-weight: 800; }
        .info-box {
            background: #f8fafc;
            border: 1px solid #e3e6f0;
            border-radius: 10px;
            padding: 15px;
            height: 100%;
        }
        .info-label { font-size: 11px; text-transform: uppercase; color: #4e73df; font-weight: 800; margin-bottom: 5px; }
        .info-value { font-size: 15px; font-weight: 600; color: #5a5c69; }
        .table thead { background: #f8f9fc; }
        .table thead th { font-size: 12px; text-transform: uppercase; color: #4e73df; font-weight: 700; }
        .batch-text { font-family: monospace; font-weight: 700; color: #2e59d9; background: #eaecf4; padding: 2px 6px; border-radius: 4px; }
        @media print { .no-print { display: none; } }
    </style>
</head>
<body>
<%@include file="../common/header.jspf" %>

<div class="container mb-5">
    <div class="d-flex justify-content-between align-items-center mt-3 no-print">
        <nav aria-label="breadcrumb">
            <ol class="breadcrumb mb-0">
                <li class="breadcrumb-item"><a href="ProviderServlet?action=history text-decoration-none">Nhập kho</a></li>
                <li class="breadcrumb-item active">Chi tiết phiếu ${importMaster.id}</li>
            </ol>
        </nav>
        <button onclick="window.print()" class="btn btn-sm btn-outline-primary shadow-sm">
            <i class="fas fa-print me-1"></i> In hóa đơn
        </button>
    </div>

    <div class="main-card">
        <div class="row mb-4">
            <div class="col-md-6">
                <h3 class="header-title"><i class="fas fa-receipt me-2"></i>CHI TIẾT PHIẾU NHẬP</h3>
                <p class="text-muted">Mã giao dịch: <strong>${importMaster.id}</strong></p>
            </div>
            <div class="col-md-6 text-md-end">
                <div class="badge bg-success p-2 px-3 mb-2">ĐÃ HOÀN THÀNH</div>
                <p class="small text-muted mb-0">Ngày nhập: <fmt:formatDate value="${importMaster.importDate}" pattern="dd/MM/yyyy HH:mm"/></p>
            </div>
        </div>

        <div class="row g-3 mb-4">
            <div class="col-md-4">
                <div class="info-box">
                    <div class="info-label">Nhà cung cấp</div>
                    <div class="info-value">${importMaster.supplierName}</div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="info-box">
                    <div class="info-label">Người nhập</div>
                    <div class="info-value">Quản trị viên</div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="info-box">
                    <div class="info-label">Tổng thanh toán</div>
                    <div class="info-value text-danger">
                        <fmt:formatNumber value="${importMaster.totalAmount}" type="number"/> ₫
                    </div>
                </div>
            </div>
        </div>

        <div class="table-responsive">
            <table class="table table-bordered align-middle">
                <thead>
                    <tr class="text-center">
                        <th>STT</th>
                        <th class="text-start">Tên sản phẩm</th>
                        <th>Số lô </th>
                        <th>Ngày sản xuất</th>
                        <th>Hạn sử dụng</th>
                        <th>Số lượng</th>
                        <th>Đơn giá</th>
                        <th>Thành tiền</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="d" items="${importDetails}" varStatus="status">
                        <tr>
                            <td class="text-center text-muted small">${status.count}</td>
                            <td>
                                <div class="fw-bold">${d.productName}</div>
                                
                            </td>
                            <td class="text-center">
                                <span class="batch-text">${d.batchId}</span> <%-- Sửa thành batchId --%>
                            </td>
                            <td class="text-center">
                                <fmt:formatDate value="${d.manufacturingDate}" pattern="dd/MM/yyyy"/> <%-- Sửa thành manufacturingDate --%>
                            </td>
                            <td class="text-center">
                                <span class="text-danger fw-bold">
                                    <fmt:formatDate value="${d.expiryDate}" pattern="dd/MM/yyyy"/>
                                </span>
                            </td>
                            <td class="text-center">
                                ${d.quantity} <small class="text-muted">${d.unit}</small>
                            </td>
                            <td class="text-end">
                                <fmt:formatNumber value="${d.importPrice}" type="number"/> <%-- Sửa thành importPrice --%>
                            </td>
                            <td class="text-end fw-bold">
                                <fmt:formatNumber value="${d.totalPrice}" type="number"/>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
                <tfoot>
                    <tr class="table-light">
                        <td colspan="7" class="text-end fw-bold">TỔNG CỘNG:</td>
                        <td class="text-end fw-bold text-danger" style="font-size: 1.1rem;">
                            <fmt:formatNumber value="${importMaster.totalAmount}" type="number"/> ₫
                        </td>
                    </tr>
                </tfoot>
            </table>
        </div>

    </div>
</div>

<%@include file="../common/footer.jspf" %></body>
</html>