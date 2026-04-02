<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Thống Kê Thuốc Sắp Hết Hạn - Nhà thuốc Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    
    <script src="https://cdnjs.cloudflare.com/ajax/libs/html2pdf.js/0.10.1/html2pdf.bundle.min.js"></script>

    <style>
        .card-stat { border-left: 5px solid #33cccc; }
        .near-expiry { background-color: #fff5f5 !important; }
        
        .table-custom-header th {
            background-color: #cfe2ff !important;
            color: #000000 !important;
            font-weight: 700 !important;
            text-transform: uppercase;
            font-size: 0.85rem;
            padding: 15px 10px !important;
        }
        
        .badge-expired-custom { 
            background-color: #ff8787 !important; 
            color: #ffffff !important; 
            border: 1px solid #a93226; 
        }
        .badge-danger-custom { background-color: #fce4e4 !important; color: #ea2027 !important; border: 1px solid #f98e8e; }
        .badge-warning-custom { background-color: #fff9db !important; color: #f59f00 !important; border: 1px solid #ffe066; }
        .badge-info-custom { background-color: #e7f5ff !important; color: #1971c2 !important; border: 1px solid #a5d8ff; }
        
        /* CSS ẨN CÁC THÀNH PHẦN KHI XUẤT PDF */
        #pdf-header-info { display: none; } /* Mặc định ẩn trên web */
        
        /* Lớp dùng để ẩn nhanh các nút khi xuất file */
        .no-export { display: none !important; }
    
        /* Chống cắt hàng bảng khi qua trang PDF */
        table tr {
            page-break-inside: avoid !important;
            break-inside: avoid !important;
        }

        /* Đảm bảo bảng hiển thị đủ chiều ngang trong A4 */
        table {
            width: 100% !important;
            table-layout: auto;
        }

        /* Header ẩn trên web, chỉ dùng để clone vào PDF */
        #pdf-header-info { display: none; }

        /* Lớp bổ trợ để ẩn nhanh các nút khi xuất */
        .no-export { display: none !important; }
    </style>
</head>
<body class="bg-light">

    <%@include file="/common/header.jspf" %>

    <div class="container mt-4 mb-5" id="full-report-content">
        
        <div id="pdf-header-info" class="mb-4">
            <div style="display: flex; justify-content: space-between; align-items: flex-start;">
                <div>
                    <h4 style="color: #33cccc; font-weight: bold; margin: 0;">NHÀ THUỐC VƯƠNG HƯƠNG</h4>
                    <p style="margin: 2px 0; font-size: 13px;">Địa chỉ: 162A Tổ 12, khu phố Hà Trung, phường Hà Lầm, tỉnh Quảng Ninh</p>
                    <p style="margin: 2px 0; font-size: 13px;">Số điện thoại: 0976.535.189</p>
                </div>
                <div style="text-align: right;">
                    <p style="margin: 0; font-size: 13px;">Ngày lập: <fmt:formatDate value="<%= new java.util.Date() %>" pattern="dd/MM/yyyy HH:mm"/></p>
                    
                </div>
            </div>
            <hr style="border-top: 2px solid #33cccc; margin: 15px 0;">
            <div style="text-align: center; margin: 20px 0;">
                <h3 style="font-weight: bold; text-transform: uppercase; margin: 0;">BÁO CÁO DANH SÁCH THUỐC SẮP HẾT HẠN</h3>
                
            </div>
        </div>

        <div class="d-flex justify-content-between align-items-center mb-3 export-ignore">
            <h4 class="fw-bold text-dark m-0"><i class="bi bi-calendar-x me-2"></i>Thống Kê Thuốc Sắp Hết Hạn</h4>
            <button class="btn btn-danger btn-sm shadow-sm fw-bold" onclick="exportToPDF()">
                <i class="bi bi-file-earmark-pdf-fill me-1"></i> XUẤT BÁO CÁO PDF
            </button>
        </div>

        <div class="row g-3 mb-4" id="stats-section">
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-2 card-stat">
                    <div class="text-muted small text-uppercase fw-bold">Tổng thuốc theo dõi</div>
                    <div class="fs-4 fw-bold">${expiredList.size()}</div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-2" style="border-left: 5px solid #dc3545;">
                    <div class="text-muted small text-uppercase fw-bold">Nguy cấp (< 30 ngày)</div>
                    <div class="fs-4 fw-bold text-danger">
                        <c:set var="dangerCount" value="0" />
                        <c:forEach var="i" items="${expiredList}"><c:if test="${i.daysLeft <= 30}"><c:set var="dangerCount" value="${dangerCount + 1}" /></c:if></c:forEach>
                        ${dangerCount}
                    </div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-2" style="border-left: 5px solid #ffc107;">
                    <div class="text-muted small text-uppercase fw-bold">Cần xử lý (30-90 ngày)</div>
                    <div class="fs-4 fw-bold text-warning">
                        <c:set var="warningCount" value="0" />
                        <c:forEach var="i" items="${expiredList}"><c:if test="${i.daysLeft > 30 && i.daysLeft <= 90}"><c:set var="warningCount" value="${warningCount + 1}" /></c:if></c:forEach>
                        ${warningCount}
                    </div>
                </div>
            </div>
        </div>

        <div class="card shadow-sm border-0 mb-3 export-ignore">
            <div class="card-body">
                <form action="${pageContext.request.contextPath}/admin/reports" method="get" class="row align-items-center">
                    <input type="hidden" name="type" value="expiry">
                    <div class="col-auto">
                        <label class="fw-bold me-2">Trạng thái hạn dùng:</label>
                        <select name="filterStatus" class="form-select form-select-sm d-inline-block" style="width: 200px;" onchange="this.form.submit()">
                            <option value="all" ${currentFilter == 'all' ? 'selected' : ''}>Tất cả</option>
                            <option value="nguycap" ${currentFilter == 'nguycap' ? 'selected' : ''}>Nguy cấp (< 30 ngày)</option>
                            <option value="canxuly" ${currentFilter == 'canxuly' ? 'selected' : ''}>Cần xử lý (30 - 90 ngày)</option>
                            <option value="dahethan" ${currentFilter == 'dahethan' ? 'selected' : ''}>Đã hết hạn</option>
                        </select>
                    </div>
                </form>
            </div>
        </div>

        <div class="card shadow-sm border-0">
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-custom-header">
                            <tr>
                                <th class="ps-3">Mã Thuốc</th>
                                <th>Tên Thuốc</th>
                                <th>Danh Mục</th>
                                <th class="text-center">Ngày Hết Hạn</th>
                                <th class="text-center">Tồn Kho</th>
                                <th class="text-center">Trạng Thái</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="item" items="${expiredList}">
                                <tr class="${item.daysLeft <= 30 ? 'near-expiry' : ''}">
                                    <td class="ps-3 fw-bold text-secondary">${item.productId}</td>
                                    <td class="fw-bold text-dark">${item.productName}</td>
                                    <td>${item.categoryName}</td>
                                    <td class="text-center fw-bold">
                                        <fmt:formatDate value="${item.expiryDate}" pattern="dd/MM/yyyy"/>
                                    </td>
                                    <td class="text-center fw-bold">${item.stockQuantity}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${item.daysLeft <= 0}">
                                                <span class="badge badge-expired-custom p-2 d-block text-center text-uppercase fw-bold">Đã hết hạn</span>                                            </c:when>
                                            <c:when test="${item.daysLeft <= 30}">
                                                <span class="badge badge-danger-custom p-2 d-block text-center text-uppercase fw-bold">Nguy cấp</span>
                                            </c:when>
                                            <c:when test="${item.daysLeft <= 90}">
                                                <span class="badge badge-warning-custom p-2 d-block text-center text-uppercase fw-bold">Cần xử lý</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-info-custom p-2 d-block text-center text-uppercase fw-bold">Theo dõi</span>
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
    </div>

    <script>
    function exportToPDF() {
        // 1. Xác định vùng nội dung gốc (bao gồm cả bảng và các thẻ thống kê)
        const originalElement = document.getElementById('full-report-content');

        // 2. Tạo một bản sao ngầm trong bộ nhớ, người dùng sẽ không thấy bước này
        const clonedElement = originalElement.cloneNode(true);

        // 3. Xử lý bản sao ngầm:
        // Hiện Header nhà thuốc trong bản sao
        const pdfHeader = clonedElement.querySelector('#pdf-header-info');
        if (pdfHeader) pdfHeader.style.display = 'block';

        // Xóa bỏ hoàn toàn các nút và bộ lọc trong bản sao
        const ignores = clonedElement.querySelectorAll('.export-ignore');
        ignores.forEach(el => el.remove());

        // 4. Cấu hình xuất file PDF
        const opt = {
            margin: [15, 10, 15, 10], // Lề trên, trái, dưới, phải (mm)
            filename: 'Bao_Cao_Thuoc_Sap_Het_Han_Vuong_Huong.pdf',
            image: { type: 'jpeg', quality: 0.98 },
            html2canvas: { 
                scale: 2, 
                useCORS: true,
                logging: false,
                letterRendering: true
            },
            // Cấu hình quan trọng để chống cắt hàng
            pagebreak: { mode: ['avoid-all', 'css', 'legacy'] },
            jsPDF: { unit: 'mm', format: 'a4', orientation: 'portrait' }
        };

        // 5. Chạy lệnh xuất từ bản sao (clonedElement) thay vì originalElement
        html2pdf().set(opt).from(clonedElement).save().then(() => {
            console.log("Xuất báo cáo hết hạn thành công!");
            // Không cần dọn dẹp giao diện thật vì chúng ta không hề động vào nó
        });
    }
    </script>

    <%@include file="/common/footer.jspf" %>
</body>
</html>