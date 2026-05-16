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
    <script src="https://cdnjs.cloudflare.com/ajax/libs/html2pdf.js/0.10.1/html2pdf.bundle.min.js"></script>

    <style>
        .card-stat { border-left: 5px solid #33cccc; }
        .low-stock { background-color: #fffaf0 !important; }
        
        .table-custom-header th {
            background-color: #cfe2ff !important;
            color: #000000 !important;
            font-weight: 700 !important;
            text-transform: uppercase;
            font-size: 0.85rem;
            padding: 15px 10px !important;
            vertical-align: middle;
        }

        .badge-out-of-stock { background-color: #fce4e4 !important; color: #ea2027 !important; border: 1px solid #f98e8e; }
        .badge-add { background-color: #fff9db !important; color: #f59f00 !important; border: 1px solid #ffe066; }
        .badge-stable { background-color: #ebfbee !important; color: #2f9e44 !important; border: 1px solid #b2f2bb; }
        
        .table-responsive {
            border-radius: 8px 8px 0 0;
            overflow: hidden;
            border: 1px solid #dee2e6;
        }

        #pdf-header-info { display: none; }
        .no-export { display: none !important; }
    
        table tr {
            page-break-inside: avoid !important;
            break-inside: avoid !important;
        }
        table {
            width: 100% !important;
            table-layout: auto;
        }
        /* Ép font cho PDF không lỗi dấu */
        #inventory-content { font-family: Arial, sans-serif !important; }
    </style>
</head>
<body class="bg-light">

    <%@include file="/common/header.jspf" %>

    <div class="container mt-4 mb-5" id="inventory-content">
        
        <div id="pdf-header-info" class="mb-4">
            <div style="display: flex; justify-content: space-between; align-items: flex-start;">
                <div>
                    <h4 style="color: #33cccc; font-weight: bold; margin: 0;">NHÀ THUỐC VƯƠNG HƯƠNG</h4>
                    <p style="margin: 2px 0; font-size: 13px;">Địa chỉ: 162A Tổ 12, khu phố Hà Trung, phường Hà Lầm, tỉnh Quảng Ninh</p>
                    <p style="margin: 2px 0; font-size: 13px;">Số điện thoại: 0976.535.189</p>
                </div>
                <div style="text-align: right;">
                    <p style="margin: 0; font-size: 13px;">Ngày xuất file: <fmt:formatDate value="<%= new java.util.Date() %>" pattern="dd/MM/yyyy HH:mm"/></p>
                </div>
            </div>
            <hr style="border-top: 2px solid #33cccc; margin: 15px 0;">
            <div style="text-align: center; margin: 20px 0;">
                <h3 style="font-weight: bold; text-transform: uppercase; margin: 0;">BÁO CÁO THỐNG KÊ TỒN KHO THỰC TẾ</h3>
            </div>
        </div>

        <div class="d-flex justify-content-between align-items-center mb-3 export-ignore">
            <h4 class="fw-bold text-dark m-0"><i class="bi bi-box-seam me-2"></i>Thống Kê Tồn Kho Thực Tế</h4>
            <button class="btn btn-danger btn-sm shadow-sm fw-bold" onclick="exportInventoryPDF()">
                <i class="bi bi-file-earmark-pdf-fill me-1"></i> XUẤT BÁO CÁO PDF
            </button>
        </div>

        <div class="row g-3 mb-4" id="stats-section">
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-2 card-stat">
                    <div class="text-muted small text-uppercase fw-bold">Tổng mặt hàng</div>
                    <div class="fs-4 fw-bold">${inventoryList != null ? inventoryList.size() : 0}</div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-2" style="border-left: 5px solid #ffc107;">
                    <div class="text-muted small text-uppercase fw-bold">Cần nhập thêm</div>
                    <div class="fs-4 fw-bold text-warning">
                        <c:set var="countLow" value="0" />
                        <c:forEach var="i" items="${inventoryList}">
                            <%-- Logic nhận diện ngưỡng: 3 cho đơn vị lớn (Chai/Hộp/Lọ/Ống), 10 cho đơn vị cơ bản --%>
                            <c:set var="isLarge" value="${i.unit == 'Chai' || i.unit == 'Hộp' || i.unit == 'Lọ' || i.unit == 'Ống'}" />
                            <c:set var="limit" value="${isLarge ? 3 : 10}" />
                            <c:if test="${i.stockQuantity <= limit && i.stockQuantity > 0}">
                                <c:set var="countLow" value="${countLow + 1}" />
                            </c:if>
                        </c:forEach>
                        ${countLow}
                    </div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-2" style="border-left: 5px solid #dc3545;">
                    <div class="text-muted small text-uppercase fw-bold">Đã hết hàng</div>
                    <div class="fs-4 fw-bold text-danger">
                        <c:set var="countEmpty" value="0" />
                        <c:forEach var="i" items="${inventoryList}">
                            <c:if test="${i.stockQuantity <= 0}"><c:set var="countEmpty" value="${countEmpty + 1}" /></c:if>
                        </c:forEach>
                        ${countEmpty}
                    </div>
                </div>
            </div>
        </div>

        <div class="card shadow-sm border-0 mb-4 filter-section export-ignore">
            <div class="card-body py-2">
                <form action="${pageContext.request.contextPath}/admin/reports" method="get" class="row g-2 align-items-center">
                    <input type="hidden" name="type" value="inventory">
                    <div class="col-auto">
                        <span class="small fw-bold text-muted"><i class="bi bi-filter"></i> Lọc trạng thái:</span>
                    </div>
                    <div class="col-md-3">
                        <select name="filterStatus" class="form-select form-select-sm" onchange="this.form.submit()">
                            <option value="all" ${param.filterStatus == 'all' ? 'selected' : ''}>Tất cả mặt hàng</option>
                            <option value="ondinh" ${param.filterStatus == 'ondinh' ? 'selected' : ''}>Ổn định</option>
                            <option value="saphet" ${param.filterStatus == 'saphet' ? 'selected' : ''}>Cần nhập thêm</option>
                            <option value="dahet" ${param.filterStatus == 'dahet' ? 'selected' : ''}>Đã hết hàng</option>
                        </select>
                    </div>
                    <div class="col-auto">
                        <a href="${pageContext.request.contextPath}/admin/reports?type=inventory" class="btn btn-light btn-sm border">
                            <i class="bi bi-arrow-clockwise"></i> Làm mới
                        </a>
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
                                <th class="ps-3" style="width: 130px;">Mã Thuốc</th>
                                <th>Tên Thuốc</th>
                                <th>Danh Mục</th>
                                <th class="text-center">Tồn Kho</th>
                                <th class="text-center">Đơn Vị</th>
                                <th class="text-center" style="width: 160px;">Trạng Thái</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty inventoryList}">
                                    <tr>
                                        <td colspan="6" class="text-center text-muted py-5">
                                            <i class="bi bi-inbox fs-2 d-block mb-2"></i>
                                            Không có dữ liệu tồn kho phù hợp.
                                        </td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="item" items="${inventoryList}">
                                        <%-- Logic nhận diện ngưỡng: Chai/Hộp/Lọ/Ống dùng ngưỡng 3, còn lại dùng 10 --%>
                                        <c:set var="isLarge" value="${item.unit == 'Chai' || item.unit == 'Hộp' || item.unit == 'Lọ' || item.unit == 'Ống'}" />
                                        <c:set var="threshold" value="${isLarge ? 3 : 10}" />
                                        
                                        <tr class="${item.stockQuantity <= threshold && item.stockQuantity > 0 ? 'low-stock' : ''}">
                                            <td class="ps-3 fw-bold text-secondary">${item.productId}</td>
                                            <td class="fw-bold">${item.productName}</td>
                                            <td class="text-dark">${item.categoryName}</td>
                                            <td class="text-center fw-bold ${item.stockQuantity <= 0 ? 'text-danger' : ''}">
                                                ${item.stockQuantity}
                                            </td>
                                            <td class="text-center">
                                                <span class="badge bg-light border text-dark" style="font-weight: 500;">${item.unit}</span>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${item.stockQuantity <= 0}">
                                                        <span class="badge badge-out-of-stock p-2 d-block text-center text-uppercase fw-bold">Hết hàng</span>
                                                    </c:when>
                                                    <c:when test="${item.stockQuantity <= threshold}">
                                                        <span class="badge badge-add p-2 d-block text-center text-uppercase fw-bold">Cần nhập thêm</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge badge-stable p-2 d-block text-center text-uppercase fw-bold">Ổn định</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <script>
        function exportInventoryPDF() {
            const originalElement = document.getElementById('inventory-content');
            const clonedElement = originalElement.cloneNode(true);

            const pdfHeader = clonedElement.querySelector('#pdf-header-info');
            if (pdfHeader) pdfHeader.style.display = 'block';

            const ignores = clonedElement.querySelectorAll('.export-ignore');
            ignores.forEach(el => el.remove());

            const opt = {
                margin: [15, 10, 15, 10],
                filename: 'Bao_Cao_Ton_Kho_Vuong_Huong.pdf',
                image: { type: 'jpeg', quality: 0.98 },
                html2canvas: { scale: 2, useCORS: true, logging: false },
                pagebreak: { mode: ['avoid-all', 'css', 'legacy'] },
                jsPDF: { unit: 'mm', format: 'a4', orientation: 'portrait' }
            };

            html2pdf().set(opt).from(clonedElement).save().then(() => {
                console.log("Xuất PDF thành công!");
            });
        }
    </script>

    <%@include file="/common/footer.jspf" %>
</body>
</html>