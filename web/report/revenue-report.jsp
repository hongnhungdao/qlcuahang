<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Báo Cáo Doanh Thu - Nhà thuốc Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <script src="https://cdnjs.cloudflare.com/ajax/libs/html2pdf.js/0.10.1/html2pdf.bundle.min.js"></script>
    
    <style>
        .card-revenue { border-left: 5px solid #198754; }
        .table-custom-header th {
            background-color: #d1e7dd !important;
            color: #000 !important;
            font-weight: 700 !important;
            text-transform: uppercase;
            font-size: 0.85rem;
            padding: 15px 10px !important;
            vertical-align: middle;
        }
        
        /* Ẩn Header nhà thuốc trên web */
        #pdf-header-info { display: none; }
        
        /* Class để ẩn các thành phần khi xuất PDF */
        .no-export { display: none !important; }

        /* Chống cắt hàng khi sang trang PDF */
        table tr { 
            page-break-inside: avoid !important; 
            break-inside: avoid !important;
        }

        /* Tối ưu hiển thị bảng */
        .table-responsive {
            page-break-before: auto !important;
        }
        .pe-custom { padding-right: 60px !important; }
    </style>
</head>
<body class="bg-light">

    <%@include file="/common/header.jspf" %>

    <div class="container mt-4 mb-5" id="revenue-content">
        
        <div id="pdf-header-info" class="mb-4">
            <div style="display: flex; justify-content: space-between; align-items: flex-start;">
                <div>
                    <h4 style="color: #198754; font-weight: bold; margin: 0;">NHÀ THUỐC VƯƠNG HƯƠNG</h4>
                    <p style="margin: 2px 0; font-size: 13px;">Địa chỉ: 162A Tổ 12, khu phố Hà Trung, phường Hà Lầm, tỉnh Quảng Ninh</p>
                    <p style="margin: 2px 0; font-size: 13px;">Số điện thoại: 0976.535.189</p>
                </div>
                <div style="text-align: right;">
                    <p style="margin: 0; font-size: 13px;">Ngày xuất file: <fmt:formatDate value="<%= new java.util.Date() %>" pattern="dd/MM/yyyy HH:mm"/></p>
                    <p style="margin: 0; font-size: 12px; color: #555;">Mã BC: DT-${System.currentTimeMillis()}</p>
                </div>
            </div>
            <hr style="border-top: 2px solid #198754; margin: 15px 0;">
            <div style="text-align: center; margin-bottom: 20px;">
                <h3 style="font-weight: bold; text-transform: uppercase; margin: 0;">
                    BÁO CÁO DOANH THU ${reportTarget == 'product' ? 'THEO SẢN PHẨM' : 'THEO HÓA ĐƠN'}
                </h3>
                <p style="font-style: italic; margin-top: 5px;">Khoảng thời gian: ${startDate} đến ${endDate}</p>
            </div>
        </div>

        <div class="d-flex justify-content-between align-items-center mb-3 export-ignore">
            <h4 class="fw-bold text-dark m-0"><i class="bi bi-graph-up-arrow me-2"></i>Thống Kê Doanh Thu</h4>
            <button class="btn btn-danger btn-sm shadow-sm fw-bold" onclick="exportRevenuePDF()">
                <i class="bi bi-file-earmark-pdf-fill me-1"></i> TẢI BÁO CÁO PDF
            </button>
        </div>

        <div class="card shadow-sm border-0 mb-4 filter-section export-ignore">
            <div class="card-body py-3">
                <form action="${pageContext.request.contextPath}/admin/reports" method="get" class="row g-3">
                    <input type="hidden" name="type" value="revenue">
                    
                    <div class="col-md-3">
                        <label class="small fw-bold text-muted mb-1">Kiểu thống kê:</label>
                        <select name="reportTarget" class="form-select form-select-sm">
                            <option value="time" ${reportTarget == 'time' ? 'selected' : ''}>Theo hóa đơn</option>
                            <option value="product" ${reportTarget == 'product' ? 'selected' : ''}>Theo sản phẩm</option>
                        </select>
                    </div>

                    <div class="col-md-3">
                        <label class="small fw-bold text-muted mb-1">Từ ngày:</label>
                        <input type="date" name="startDate" class="form-control form-control-sm" value="${startDate}">
                    </div>
                    
                    <div class="col-md-3">
                        <label class="small fw-bold text-muted mb-1">Đến ngày:</label>
                        <input type="date" name="endDate" class="form-control form-control-sm" value="${endDate}">
                    </div>
                    
                    <div class="col-md-3">
                        <label class="small d-block mb-1">&nbsp;</label> 
                        <button type="submit" class="btn btn-primary btn-sm w-100 fw-bold" style="height: 31px;">
                            <i class="bi bi-search me-1"></i> XEM BÁO CÁO
                        </button>
                    </div>
                </form>
            </div>
        </div>

        <div class="row g-3 mb-4" id="stats-section">
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-3 card-revenue">
                    <div class="text-muted small text-uppercase fw-bold">Tổng doanh thu</div>
                    <div class="fs-4 fw-bold text-success">
                        <fmt:formatNumber value="${totalRevenue}" type="currency" currencySymbol="đ"/>
                    </div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-3" style="border-left: 5px solid #0dcaf0;">
                    <div class="text-muted small text-uppercase fw-bold">
                        ${reportTarget == 'product' ? 'Số mặt hàng đã bán' : 'Tổng hóa đơn'}
                    </div>
                    <div class="fs-4 fw-bold text-info">
                        ${reportTarget == 'product' ? productRevenueList.size() : revenueList.size()}
                    </div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-3" style="border-left: 5px solid #6f42c1;">
                    <div class="text-muted small text-uppercase fw-bold">Đơn vị tính</div>
                    <div class="fs-4 fw-bold" style="color: #6f42c1;">VNĐ</div>
                </div>
            </div>
        </div>

        <div class="card shadow-sm border-0">
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-custom-header">
                            <c:choose>
                                <c:when test="${reportTarget == 'product'}">
                                    <tr>
                                        <th class="ps-3">Mã Thuốc</th>
                                        <th>Tên Thuốc</th>
                                        <th class="text-center">Đơn Vị</th>
                                        <th class="text-center">Số Lượng Bán</th>
                                        <th class="text-center">Doanh Thu</th>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <th class="ps-3">Mã Hóa Đơn</th>
                                        <th>Ngày Bán</th>
                                        <th>Khách Hàng</th>
                                        <th>Nhân Viên Bán</th>
                                        <th class="text-center">Tổng Tiền</th>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${reportTarget == 'product'}">
                                    <c:forEach var="p" items="${productRevenueList}">
                                        <tr>
                                            <td class="ps-3 fw-bold text-secondary">${p.productId}</td>
                                            <td class="fw-bold text-dark">${p.productName}</td>
                                            <td class="text-center">${p.unit}</td>
                                            <td class="text-center fw-bold text-primary">
                                                <fmt:formatNumber value="${p.totalQuantity}" pattern="#,###" />
                                            </td>
                                            <%-- Căn phải pe-4 đồng bộ với tiêu đề --%>
                                            <td class="text-center fw-bold">
                                                <fmt:formatNumber value="${p.totalRevenue}" type="currency" currencySymbol="đ"/>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="item" items="${revenueList}">
                                        <tr>
                                            <td class="ps-3 fw-bold">${item.orderId}</td>
                                            <td><fmt:formatDate value="${item.orderDate}" pattern="dd/MM/yyyy HH:mm"/></td>
                                            <td>${item.customerName}</td>
                                            <td>${item.employeeName}</td>
                                            <%-- Căn phải pe-4 đồng bộ với tiêu đề --%>
                                            <td class="text-center fw-bold">
                                                <fmt:formatNumber value="${item.totalAmount}" type="currency" currencySymbol="đ"/>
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
        function exportRevenuePDF() {
            // 1. Chọn vùng nội dung và tạo bản sao ngầm
            const originalElement = document.getElementById('revenue-content');
            const clonedElement = originalElement.cloneNode(true);
            
            // 2. Hiện Header PDF và loại bỏ các thành phần web thừa trong bản sao
            const pdfHeader = clonedElement.querySelector('#pdf-header-info');
            if (pdfHeader) {
                pdfHeader.style.display = 'block';
                pdfHeader.style.marginBottom = '10px';
            }
            
            const ignores = clonedElement.querySelectorAll('.export-ignore');
            ignores.forEach(el => el.remove());

            // 3. Cấu hình xuất file 
            const opt = {
                margin: [10, 10, 10, 10], // Lề 10mm giúp dồn bảng lên trang 1
                filename: 'Bao_Cao_Doanh_Thu_Vuong_Huong.pdf',
                image: { type: 'jpeg', quality: 0.98 },
                html2canvas: { 
                    scale: 2, 
                    useCORS: true,
                    scrollY: 0
                },
                pagebreak: { 
                    mode: ['css', 'legacy'], // Ưu tiên ngắt trang bằng CSS
                    avoid: ['#pdf-header-info', '#stats-section', 'thead'] 
                },
                jsPDF: { unit: 'mm', format: 'a4', orientation: 'portrait' }
            };

            // 4. Xuất PDF từ bản sao ngầm
            html2pdf().set(opt).from(clonedElement).save().then(() => {
                console.log("Xuất báo cáo PDF thành công.");
            });
        }
    </script>

    <%@include file="/common/footer.jspf" %>
</body>
</html>