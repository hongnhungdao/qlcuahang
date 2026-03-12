<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Chi Tiết Phiếu Nhập Hàng</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body { background-color: #f8f9fa; }
        /* Màu xanh lá cây đồng bộ với danh sách khách hàng */
        .bg-success-custom { background-color: #198754 !important; }
        .text-success-custom { color: #198754 !important; }
        .border-success-custom { border-color: #198754 !important; }
        
        .card { border-radius: 10px; overflow: hidden; }
        .card-header { border-bottom: 2px solid #198754; }
        
        /* Định dạng bảng */
        .table thead { background-color: #198754; color: white; }
        .table-hover tbody tr:hover { background-color: #f1f8f5; }
        
        .info-label { color: #6c757d; font-size: 0.9rem; margin-bottom: 2px; }
        .info-value { font-weight: 600; color: #333; }
        
        @media print {
            .btn, .no-print { display: none !important; }
            .card { border: none !important; box-shadow: none !important; }
        }
        /* Màu xanh lá cây đậm cho tiêu đề bảng */
        .table-custom-header thead {
            background-color: #198754 !important; /* Mã màu Success của Bootstrap */
            color: white !important;
        }

        /* Kẻ viền cho bảng thêm sắc nét */
        .table-custom-header th, .table-custom-header td {
            border: 1px solid #dee2e6;
        }
    </style>
</head>
<body>

<%@include file="../common/header.jspf" %>
<div class="container py-5">
    <div class="d-flex justify-content-between align-items-center mb-4 no-print">
        <a href="ProviderServlet?action=history" class="btn btn-outline-secondary">
            <i class="fas fa-chevron-left me-1"></i> Quay lại lịch sử
        </a>
        <button onclick="window.print()" class="btn btn-success">
            <i class="fas fa-print me-1"></i> In phiếu nhập
        </button>
    </div>

    <div class="card shadow-sm">
        <div class="card-header bg-white py-3">
            <div class="row align-items-center">
                <div class="col-md-6">
                    <h3 class="mb-0 text-success-custom fw-bold">
                        <i class="fas fa-file-invoice-dollar me-2"></i>CHI TIẾT PHIẾU NHẬP
                    </h3>
                    <p class="text-muted mb-0 mt-1">Mã số: <span class="fw-bold text-dark">${importMaster.id}</span></p>
                </div>
                <div class="col-md-6 text-md-end">
                    <span class="badge bg-success fs-6">Trạng thái: Đã nhập kho</span>
                </div>
            </div>
        </div>

        <div class="card-body p-4">
            <div class="row mb-4 pb-3 border-bottom">
                <div class="col-md-4 mb-3 mb-md-0">
                    <div class="info-label">Nhà cung cấp</div>
                    <div class="info-value fs-5">${importMaster.supplierName}</div>
                </div>
                <div class="col-md-4 mb-3 mb-md-0 border-start ps-4">
                    <div class="info-label">Ngày nhập hàng</div>
                    <div class="info-value">
                        <fmt:formatDate value="${importMaster.importDate}" pattern="dd/MM/yyyy HH:mm:ss"/>
                    </div>
                </div>
<!--                <div class="col-md-4 border-start ps-4">
                    <div class="info-label">Nhân viên thực hiện</div>
                    
                </div>-->
            </div>

            <div class="table-responsive">
                <table class="table table-bordered table-hover align-middle table-custom-header">
                    <thead class="text-center">
                        
                        <tr>
                            <th width="5%">#</th>
                            <th width="30%">Tên sản phẩm/Thuốc</th>
                            <th width="15%">Số lô</th>
                            <th width="10%">Số lượng</th>
                            <th width="10%">Đơn vị</th>
                            <th width="15%" class="text-end">Đơn giá nhập</th>
                            <th width="15%" class="text-end">Thành tiền</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${importDetails}" varStatus="status">
                            <tr>
                                <td class="text-center">${status.index + 1}</td>
                                <td>
                                    <div class="fw-bold text-dark">${item.productName}</div>
<!--                                    <small class="text-muted">Mã thuốc: ${item.productId}</small>-->
                                </td>
                                <td class="text-center"><span class="badge border text-dark">${item.batchId}</span></td>
                                <td class="text-center">${item.quantity}</td>
                                <td class="text-center">${item.unit}</td>
                                <td class="text-end">
                                    <fmt:formatNumber value="${item.importPrice}" type="number"/> đ
                                </td>
                                <td class="text-end fw-bold">
                                    <fmt:formatNumber value="${item.totalPrice}" type="number"/> đ
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                    <tfoot>
                        <tr class="table-light">
                            <td colspan="6" class="text-end fw-bold py-3 fs-5">TỔNG CỘNG THANH TOÁN:</td>
                            <td class="text-end fw-bold py-3 fs-5 text-danger">
                                <fmt:formatNumber value="${importMaster.totalAmount}" type="number"/> VNĐ
                            </td>
                        </tr>
                    </tfoot>
                </table>
            </div>

            <div class="mt-4 row">
                <div class="col-6 text-center">
                    <p class="mb-5">Người lập phiếu</p>
                    <div class="mt-4"><i>(Ký và ghi rõ họ tên)</i></div>
                </div>
                <div class="col-6 text-center">
                    <p class="mb-5">Người giao hàng</p>
                    <div class="mt-4"><i>(Ký và ghi rõ họ tên)</i></div>
                </div>
            </div>
        </div>
    </div>
</div>
<%@include file="../common/footer.jspf" %>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>