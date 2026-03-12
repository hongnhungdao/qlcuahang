<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Tra cứu hóa đơn - Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/select2@4.1.0-rc.0/dist/css/select2.min.css" rel="stylesheet" />
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    
    <style>
        .clickable-id { cursor: pointer; color: #0d6efd; font-weight: bold; transition: 0.2s; }
        .clickable-id:hover { text-decoration: underline; color: #0a58ca; }
        .modal-header { background-color: #33cccc; color: white; }
        .table-responsive { min-height: 300px; }
    </style>
</head>
<body class="bg-light">

    <%-- GỌI HEADER TỪ FILE CHUNG --%>
    <%@include file="../common/header.jspf" %>
    
    <div class="container mt-4 mb-5">
        <div class="card shadow-sm border-0">
            <div class="card-header bg-white py-3 border-bottom">
                <h5 class="fw-bold text-primary mb-0">
                    <i class="bi bi-search"></i> TRA CỨU LỊCH SỬ ĐƠN HÀNG
                </h5>
            </div>
            <div class="card-body">
                <%-- Form lọc dữ liệu --%>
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
                        <button type="submit" class="btn btn-primary w-100">
                            <i class="bi bi-filter"></i> Lọc
                        </button>
                    </div>
                </form>

                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead class="table-light">
                            <tr>
                                <th>Mã Hóa Đơn</th>
                                <th>Thời Gian</th>
                                <th>Khách Hàng</th>
                                <th class="text-end">Tổng Tiền</th>
                                <th class="text-center">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="o" items="${history}">
                                <tr>
                                    <td>
                                        <span class="clickable-id" onclick="loadDetail('${o.orderId}')">
                                            ${o.orderId}
                                        </span>
                                    </td>
                                    <td>
                                        <fmt:formatDate value="${o.orderDate}" pattern="dd/MM/yyyy HH:mm:ss"/>
                                    </td>
                                    <td>${o.customerName}</td>
                                    <td class="text-end fw-bold text-danger">
                                        <fmt:formatNumber value="${o.totalAmount}" pattern="#,###"/> VND
                                    </td>
                                    <td class="text-center">
                                        <a href="${pageContext.request.contextPath}/admin/orders?action=export&maHD=${o.orderId}" 
                                           target="_blank" class="btn btn-sm btn-outline-danger">
                                            <i class="bi bi-file-earmark-pdf"></i> Xuất PDF
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty history}">
                                <tr>
                                    <td colspan="5" class="text-center text-muted py-4">Không tìm thấy hóa đơn nào trong khoảng thời gian này.</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <%-- Modal chi tiết đơn hàng --%>
    <div class="modal fade" id="modalDetail" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-lg">
            <div class="modal-content border-0 shadow">
                <div class="modal-header">
                    <h5 class="modal-title fw-bold">CHI TIẾT ĐƠN HÀNG: <span id="mdMaHD"></span></h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4">
                    <table class="table table-bordered align-middle">
                        <thead class="table-light">
                            <tr>
                                <th>Tên thuốc</th>
                                <th class="text-center">Số lượng</th>
                                <th class="text-center">Đơn vị</th>
                                <th class="text-end">Đơn giá</th>
                                <th class="text-end">Thành tiền</th>
                            </tr>
                        </thead>
                        <tbody id="mdBody"></tbody>
                    </table>
                    <div class="text-end mt-3">
                        <span class="h5 fw-bold text-danger">TỔNG CỘNG: <span id="mdTotal">0</span> VND</span>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <%-- GỌI FOOTER TỪ FILE CHUNG --%>
    <%@include file="../common/footer.jspf" %>

    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    
    <script>
        function loadDetail(maHD) {
            document.getElementById('mdMaHD').innerText = maHD;
            document.getElementById('mdBody').innerHTML = '<tr><td colspan="3" class="text-center"><div class="spinner-border spinner-border-sm text-primary"></div> Đang tải...</td></tr>';
            
            // Sử dụng contextPath để đảm bảo đường dẫn luôn đúng
            const url = '${pageContext.request.contextPath}/admin/orders?action=detail&maHD=' + maHD;
            
            fetch(url)
                .then(response => {
                    if (!response.ok) throw new Error('Không thể kết nối đến máy chủ');
                    return response.json();
                })
                .then(data => {
                    let html = '', total = 0;
                    data.forEach(item => {
                        let subTotal = item.totalPrice || 0;
                        let unitPrice = item.price || 0; // Lấy đơn giá từ Object
                        total += subTotal;

                        html += `<tr>
                            <td>\${item.productName}</td>
                            <td class="text-center">\${item.quantity}</td>
                            <td class="text-center"><span class="badge bg-info">\${item.unit || ''}</span></td>
                            <td class="text-end">\${Math.round(unitPrice).toLocaleString('vi-VN')}</td>
                            <td class="text-end fw-bold text-primary">\${Math.round(subTotal).toLocaleString('vi-VN')}</td>
                        </tr>`;
                    });

                    document.getElementById('mdBody').innerHTML = html;
                    document.getElementById('mdTotal').innerText = Math.round(total).toLocaleString('vi-VN');

                    var myModal = new bootstrap.Modal(document.getElementById('modalDetail'));
                    myModal.show();
                })
                .catch(error => {
                    alert('Lỗi: ' + error.message);
                });
        }
    </script>
</body>
</html>