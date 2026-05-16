<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Tra cứu hóa đơn - Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    
    <style>
        :root { --primary-color: #33cccc; }
        .clickable-id { cursor: pointer; color: #0d6efd; font-weight: bold; transition: 0.2s; display: inline-block; }
        .clickable-id:hover { color: #0a58ca; text-decoration: underline; }
        
        .modal-header { background-color: var(--primary-color); color: white; }
        .table-responsive { min-height: 350px; }
        .table thead th { background-color: #f8f9fa; text-transform: uppercase; font-size: 0.85rem; letter-spacing: 0.5px; }
        .badge-unit { font-weight: 500; font-size: 0.75rem; }
        .info-label { color: #6c757d; font-size: 0.9rem; margin-bottom: 2px; }
        .info-value { font-weight: 600; color: #333; }
    </style>
</head>
<body class="bg-light">

    <%@include file="../common/header.jspf" %>
    
    <div class="container mt-4 mb-5">
        <div class="card shadow-sm border-0">
            <div class="card-header bg-white py-3 border-bottom d-flex justify-content-between align-items-center">
                <h5 class="fw-bold text-primary mb-0">
                    <i class="bi bi-clock-history"></i> LỊCH SỬ ĐƠN HÀNG
                </h5>
                <span class="badge bg-secondary text-white">${history.size()} hóa đơn</span>
            </div>
            <div class="card-body">
                <form action="${pageContext.request.contextPath}/admin/orders" method="get" class="row g-3 mb-4">
                    <input type="hidden" name="action" value="history">
                    <div class="col-md-3">
                        <label class="form-label small fw-bold text-secondary">Từ ngày</label>
                        <input type="date" name="startDate" class="form-control" value="${startDate}">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-bold text-secondary">Đến ngày</label>
                        <input type="date" name="endDate" class="form-control" value="${endDate}">
                    </div>
                    <div class="col-md-2 d-flex align-items-end">
                        <button type="submit" class="btn btn-primary w-100 shadow-sm">
                            <i class="bi bi-filter"></i> Lọc dữ liệu
                        </button>
                    </div>
                </form>

                <div class="table-responsive">
                    <table class="table table-hover align-middle border">
                        <thead>
                            <tr class="text-secondary">
                                <th width="15%">Mã Hóa Đơn</th>
                                <th width="20%">Thời Gian</th>
                                <th width="25%">Khách Hàng</th>
                                <th width="20%" class="text-end">Tổng Tiền</th>
                                <th width="20%" class="text-center">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="o" items="${history}">
                                <tr>
                                    <td>
                                        <span class="clickable-id" onclick="loadDetail('${o.orderId}')">
                                            <i class="bi bi-eye me-1"></i>${o.orderId}
                                        </span>
                                    </td>
                                    <td>
                                        <div class="small fw-bold text-dark">
                                            <fmt:formatDate value="${o.orderDate}" pattern="dd/MM/yyyy"/>
                                        </div>
                                        <div class="small text-muted">
                                            <fmt:formatDate value="${o.orderDate}" pattern="HH:mm:ss"/>
                                        </div>
                                    </td>
                                    <td>
                                        <i class="bi bi-person-circle text-secondary me-1"></i>
                                        <c:out value="${o.customerName}" default="Khách vãng lai"/>
                                    </td>
                                    <td class="text-end fw-bold text-danger">
                                        <fmt:formatNumber value="${o.totalAmount}" pattern="#,###"/> <small>VND</small>
                                    </td>
                                    <td class="text-center">
                                        <div class="btn-group">
                                            <button type="button" class="btn btn-sm btn-outline-primary" onclick="loadDetail('${o.orderId}')">
                                                <i class="bi bi-info-circle"></i> Chi tiết
                                            </button>
                                            <a href="${pageContext.request.contextPath}/admin/orders?action=exportPDF&orderId=${o.orderId}" 
                                               class="btn btn-sm btn-outline-danger" title="Tải PDF hóa đơn">
                                                <i class="bi bi-file-earmark-pdf"></i> Xuất PDF
                                            </a>                                                
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty history}">
                                <tr><td colspan="5" class="text-center py-5 text-muted">Không có dữ liệu.</td></tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <div class="modal fade" id="modalDetail" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-lg modal-dialog-centered">
            <div class="modal-content border-0 shadow-lg">
                <div class="modal-header">
                    <h5 class="modal-title fw-bold">
                        <i class="bi bi-receipt"></i> HÓA ĐƠN: <span id="mdMaHD" class="text-warning"></span>
                    </h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body p-4">
                    <div class="row mb-4 pb-3 border-bottom">
                        <div class="col-md-3">
                            <div class="info-label"><i class="bi bi-person"></i> Khách hàng</div>
                            <div class="info-value" id="mdTenKH">---</div>
                        </div>
                        <div class="col-md-3">
                            <div class="info-label"><i class="bi bi-person-badge"></i> Nhân viên bán</div>
                            <div class="info-value" id="mdTenNV">---</div>
                        </div>
                        <div class="col-md-3">
                            <div class="info-label"><i class="bi bi-gift"></i> Khuyến mãi</div>
                            <div class="info-value text-dark" id="mdQuaTang">Không có</div>
                        </div>
                        <div class="col-md-3">
                            <div class="info-label"><i class="bi bi-credit-card"></i> Thanh toán</div>
                            <div class="info-value text-dark" id="mdPaymentMethod">Đang tải...</div>
                        </div>
                    </div>

                    <div class="table-responsive" style="min-height: auto;">
                        <table class="table table-sm table-bordered align-middle">
                            <thead class="table-light">
                                <tr class="text-center small">
                                    <th>Tên thuốc / Sản phẩm</th>
                                    <th width="12%">Số lượng</th>
                                    <th width="15%">Đơn vị</th>
                                    <th width="20%">Đơn giá</th>
                                    <th width="20%">Thành tiền</th>
                                </tr>
                            </thead>
                            <tbody id="mdBody"></tbody>
                        </table>
                    </div>
                    <div class="d-flex justify-content-end align-items-center mt-3 border-top pt-3">
                        <div class="text-end">
                            <p class="mb-0 text-secondary small">Tổng thanh toán:</p>
                            <span class="h4 fw-bold text-danger"><span id="mdTotal">0</span> <small>VND</small></span>
                        </div>
                    </div>
                </div>
                <div class="modal-footer bg-light">
                    <button type="button" class="btn btn-secondary px-4" data-bs-dismiss="modal">Đóng</button>
                </div>
            </div>
        </div>
    </div>

    <%@include file="../common/footer.jspf" %>

    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

    <script>
        const modalEl = document.getElementById('modalDetail');
        const bootstrapModal = new bootstrap.Modal(modalEl);

        function loadDetail(maHD) {
            document.getElementById('mdMaHD').innerText = maHD;
            document.getElementById('mdBody').innerHTML = `
                <tr>
                    <td colspan="5" class="text-center py-4">
                        <div class="spinner-border spinner-border-sm text-primary"></div> 
                        <span class="ms-2">Đang tải dữ liệu...</span>
                    </td>
                </tr>`;

            const url = `${pageContext.request.contextPath}/admin/orders?action=detail&orderId=` + maHD;

            fetch(url)
                .then(response => {
                    if (!response.ok) throw new Error('Lỗi mạng hoặc server (Mã: ' + response.status + ')');
                    return response.json();
                })
                .then(data => {
                    const order = data.order;
                    const details = data.details || [];

                    if (!order) {
                        alert("Không tìm thấy thông tin đơn hàng!");
                        return;
                    }

                    // 1. Đổ thông tin Header
                    document.getElementById('mdTenKH').innerText = order.customerName || "Khách vãng lai";
                    document.getElementById('mdTenNV').innerText = order.employeeName || "Chưa xác định";
                    document.getElementById('mdQuaTang').innerText = order.promoGift || "Không có";

                    // 2. Xử lý hiển thị Phương thức thanh toán (Tiền mặt/Chuyển khoản) - Đã sửa thành chữ đen
                    const payMethod = order.paymentMethod || "Tiền mặt";
                    let payHtml = '';
                    if (payMethod === 'Chuyển khoản') {
                        payHtml = `Chuyển khoản`;
                    } else {
                        payHtml = `Tiền mặt`;
                    }
                    document.getElementById('mdPaymentMethod').innerHTML = payHtml;

                    // 3. Đổ danh sách sản phẩm
                    let html = '', total = 0;
                    details.forEach(item => {
                        const subTotal = item.totalPrice || 0;
                        total += subTotal;
                        html += `
                            <tr>
                                <td class="fw-medium">\${item.productName}</td>
                                <td class="text-center">\${item.quantity}</td>
                                <td class="text-center">
                                    <span class="badge border text-dark badge-unit bg-light">\${item.unit || ''}</span>
                                </td>
                                <td class="text-end">\${Math.round(item.price || 0).toLocaleString('vi-VN')}</td>
                                <td class="text-end fw-bold text-primary">\${Math.round(subTotal).toLocaleString('vi-VN')}</td>
                            </tr>`;
                    });

                    document.getElementById('mdBody').innerHTML = html;
                    document.getElementById('mdTotal').innerText = Math.round(total).toLocaleString('vi-VN');

                    bootstrapModal.show();
                })
                .catch(error => {
                    console.error('Error:', error);
                    alert('Lỗi hệ thống: ' + error.message);
                    document.getElementById('mdBody').innerHTML = '<tr><td colspan="5" class="text-center text-danger">Không thể tải dữ liệu.</td></tr>';
                });
        }
    </script>
</body>
</html>