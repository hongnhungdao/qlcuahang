<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>Lịch sử nhập kho - Hệ thống Quản lý</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
    <style>
        :root {
            --primary-color: #4e73df;
            --success-color: #1cc88a;
            --bg-light: #f8f9fc;
        }

        body { background-color: #f4f7f6; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        
        /* Header đơn giản giống Lịch sử đơn hàng */
        .page-header { background: #fff; padding: 25px 0; border-bottom: 1px solid #e3e6f0; margin-bottom: 30px; }
        
        /* Thẻ thống kê tối giản */
        .stat-card-simple {
            background: white;
            border-radius: 10px;
            padding: 20px;
            border-left: 4px solid var(--primary-color);
            box-shadow: 0 0.15rem 1.75rem 0 rgba(58, 59, 69, 0.1);
        }
        .stat-card-success { border-left-color: var(--success-color); }
        
        .stat-label { font-size: 0.7rem; font-weight: 700; color: var(--primary-color); text-transform: uppercase; margin-bottom: 5px; }
        .stat-value { font-size: 1.25rem; font-weight: 700; color: #5a5c69; }

        /* Bộ lọc Filter Section */
        .filter-box {
            background: white;
            border-radius: 10px;
            padding: 20px;
            margin-bottom: 25px;
            border: 1px solid #e3e6f0;
        }

        /* Giữ nguyên cấu trúc Bảng & Tìm kiếm nhanh */
        .table-card {
            background: white;
            border-radius: 10px;
            box-shadow: 0 0.15rem 1.75rem 0 rgba(58, 59, 69, 0.1);
            border: none;
        }
        .card-header-custom {
            background-color: #f8f9fc;
            border-bottom: 1px solid #e3e6f0;
            padding: 15px 20px;
            border-radius: 10px 10px 0 0;
        }
        .import-id { 
            color: var(--primary-color); 
            font-weight: 700; 
            font-family: 'Courier New', monospace; 
            background: #eaecf4; 
            padding: 3px 8px; 
            border-radius: 4px;
        }
        .status-badge {
            padding: 5px 12px;
            border-radius: 50px;
            font-size: 0.75rem;
            font-weight: 700;
            background-color: #e6f9f0;
            color: #1cc88a;
        }
        .btn-sm {
            padding: 0.25rem 0.5rem;
            font-size: 0.75rem;
        }

        @media print { .no-print { display: none !important; } }
    </style>
</head>
<body>
   <%@include file="../common/header.jspf" %>

<div class="page-header no-print">
    <div class="container d-flex justify-content-between align-items-center">
        <div> <h4 class="fw-bold text-gray-800 mb-0">LỊCH SỬ NHẬP KHO</h4>
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb small mb-0">
                    <li class="breadcrumb-item"><a href="#">Kho hàng</a></li>
                    <li class="breadcrumb-item active">Lịch sử nhập</li>
                </ol>
            </nav>
        </div>
        <a href="ProviderServlet?action=prepareImport" class="btn btn-primary btn-sm fw-bold px-3">
            <i class="fas fa-plus me-1"></i> LẬP PHIẾU MỚI
        </a>
    </div>
</div>

<div class="container mb-5">

    <div class="filter-box no-print">
        <form action="ProviderServlet" method="GET" class="row align-items-end g-2">
            <input type="hidden" name="action" value="listImport">
            <div class="col-md-4">
                <label class="form-label small fw-bold">Từ ngày:</label>
                <input type="date" class="form-control form-control-sm" name="fromDate" value="${param.fromDate}">
            </div>
            <div class="col-md-4">
                <label class="form-label small fw-bold">Đến ngày:</label>
                <input type="date" class="form-control form-control-sm" name="toDate" value="${param.toDate}">
            </div>
            <div class="col-md-4">
                <button type="submit" class="btn btn-secondary btn-sm w-100 fw-bold">
                    <i class="fas fa-filter me-1"></i> LỌC KẾT QUẢ
                </button>
            </div>
        </form>
    </div>

    <div class="table-card">
        <div class="card-header-custom d-flex justify-content-between align-items-center">
            <h6 class="m-0 fw-bold text-primary">Danh sách lô hàng đã nhập</h6>
            <div class="input-group no-print" style="max-width: 250px;">
                <span class="input-group-text bg-white border-end-0"><i class="fas fa-search fa-sm text-muted"></i></span>
                <input type="text" id="tableSearch" class="form-control form-control-sm border-start-0" placeholder="Tìm nhanh...">
            </div>
        </div>
        
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0" id="importTable">
                <thead class="table-light">
                    <tr>
                        <th class="ps-4">Mã Phiếu</th>
                        <th>Nhà cung cấp</th>
                        <th>Ngày nhập</th>
                        <th class="text-end">Tổng tiền</th>
                        <th class="text-center no-print">Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${importHistory}">
                        <tr>
                            <td class="ps-4"><span class="import-id">${p.id}</span></td>
                            <td>
                                <div class="fw-bold text-dark">${p.supplierName}</div>
                                </td>
                            <td class="small">
                                <fmt:formatDate value="${p.importDate}" pattern="dd/MM/yyyy"/>
                            </td>
                            <td class="text-end fw-bold text-danger">
                                <fmt:formatNumber value="${p.totalAmount}" type="number" /> ₫
                            </td>
                            <td class="text-center no-print">
                                <a href="ProviderServlet?action=viewDetail&id=${p.id}" class="btn btn-sm btn-light border text-primary fw-bold">
                                    Chi tiết
                                </a>
                                <button type="button" class="btn btn-sm btn-outline-info fw-bold" onclick="printImport('${p.id}')">
                                    <i class="fas fa-print me-1"></i> In phiếu
                                </button>
                                <a href="${pageContext.request.contextPath}/ProviderServlet?action=exportImportPDF&id=${p.id}" 
                                    class="btn btn-sm btn-outline-danger fw-bold">
                                     <i class="fas fa-file-pdf me-1"></i> Xuất PDF
                                 </a> 
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty importHistory}">
                        <tr>
                            <td colspan="6" class="text-center py-4 text-muted">Không có dữ liệu hiển thị</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

   <%@include file="../common/footer.jspf" %>

<script>
    // Giữ nguyên logic tìm kiếm nhanh
    document.getElementById('tableSearch').addEventListener('keyup', function() {
        let value = this.value.toLowerCase().trim();
        let rows = document.querySelectorAll('#importTable tbody tr');
        rows.forEach(row => {
            row.style.display = row.innerText.toLowerCase().includes(value) ? '' : 'none';
        });
    });
    // Logic tìm kiếm nhanh hiện tại của bạn
    document.getElementById('tableSearch').addEventListener('keyup', function() {
        let value = this.value.toLowerCase().trim();
        let rows = document.querySelectorAll('#importTable tbody tr');
        rows.forEach(row => {
            row.style.display = row.innerText.toLowerCase().includes(value) ? '' : 'none';
        });
    });

    // HÀM BỔ SUNG: Mở cửa sổ in phiếu
    function printImport(id) {
        // Sử dụng đường dẫn tương đối và kiểm tra kỹ tham số action
        var url = 'ProviderServlet?action=printImportHTML&id=' + id;

        // Mở cửa sổ mới
        var printWindow = window.open(url, '_blank', 'width=900,height=800');

        if (printWindow) {
            printWindow.focus();
        } else {
            alert('Vui lòng cho phép trình duyệt mở pop-up để in phiếu!');
        }
    }
</script>
</body>
</html>
            