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
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    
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

            <div class="d-flex gap-2">
                <button type="button" class="btn btn-primary btn-sm shadow-sm fw-bold px-3" onclick="document.getElementById('reportForm').submit()">
                    <i class="bi bi-search me-1"></i> XEM BÁO CÁO
                </button>

                <button type="button" class="btn btn-info btn-sm shadow-sm fw-bold text-white px-3" onclick="toggleChart()">
                    <i class="bi bi-bar-chart-line me-1"></i> XEM BIỂU ĐỒ
                </button>

                <button type="button" class="btn btn-danger btn-sm shadow-sm fw-bold px-3" onclick="exportRevenuePDF()">
                    <i class="bi bi-file-earmark-pdf-fill me-1"></i> TẢI PDF
                </button>
            </div>
        </div>
            
            
        <div class="card shadow-sm border-0 mb-4 filter-section export-ignore">
            <div class="card-body py-3">
                <form id="reportForm" action="${pageContext.request.contextPath}/admin/reports" method="get" class="row g-3">
                    <input type="hidden" name="type" value="revenue">

                    <div class="col-md-2">
                        <label class="small fw-bold text-muted mb-1">Xem theo năm:</label>
                        <select name="selectedYear" class="form-select form-select-sm" onchange="this.form.submit()">
                            <% 
                                int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
                                request.setAttribute("nowYear", currentYear);
                            %>
                            <c:forEach var="y" begin="0" end="5">
                                <c:set var="yearVal" value="${nowYear - y}" />
                                <option value="${yearVal}" ${selectedYear == yearVal ? 'selected' : ''}>
                                    Năm ${yearVal}
                                </option>
                            </c:forEach>
                        </select>
                    </div>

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

                    <div class="col-md-4">
                        <label class="small fw-bold text-muted mb-1">Đến ngày:</label>
                        <input type="date" name="endDate" class="form-control form-control-sm" value="${endDate}">
                    </div>
                </form>
            </div>
        </div>

       

        <div class="row g-3 mb-4" id="stats-section">
            <div class="col-md-4">
                <div class="card shadow-sm border-0 p-3 card-revenue">
                    <div class="text-muted small text-uppercase fw-bold">Tổng doanh thu</div>
                    <div class="fs-4 fw-bold text-success">
                        <fmt:formatNumber value="${totalRevenue}" type="number" pattern="#,###" /> 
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
                    
        <div id="chartContainer" class="card shadow-sm border-0 mb-4 export-ignore" style="display: none;">
            <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
                <h6 class="m-0 fw-bold text-primary"><i class="bi bi-bar-chart-line me-2"></i>Sơ đồ tăng trưởng doanh thu năm ${currentYear}</h6>
                <span class="badge bg-primary-subtle text-primary border border-primary-subtle">Đơn vị: VNĐ</span>
            </div>
            <div class="card-body">
                <div style="position: relative; height:300px; width:100%">
                    <canvas id="revenueChart"></canvas>
                </div>
            </div>
        </div>
        <div id="tableContainer" class="card shadow-sm border-0">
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
            margin: [10, 10, 10, 10], 
            filename: 'Bao_Cao_Doanh_Thu_Vuong_Huong.pdf',
            image: { type: 'jpeg', quality: 0.98 },
            html2canvas: { 
                scale: 2, 
                useCORS: true,
                scrollY: 0
            },
            pagebreak: { 
                mode: ['css', 'legacy'], 
                avoid: ['#pdf-header-info', '#stats-section', 'thead'] 
            },
            jsPDF: { unit: 'mm', format: 'a4', orientation: 'portrait' }
        };

        // 4. Xuất PDF từ bản sao ngầm
        html2pdf().set(opt).from(clonedElement).save().then(() => {
            console.log("Xuất báo cáo PDF thành công.");
        });
    }

    // Vẽ sơ đồ (Bổ sung logic Biểu đồ tròn)
    document.addEventListener("DOMContentLoaded", function() {
        const ctx = document.getElementById('revenueChart').getContext('2d');
        const reportTarget = "${reportTarget}"; // Nhận loại báo cáo từ Servlet

        if (reportTarget === 'product') {
            // --- LOGIC MỚI: VẼ BIỂU ĐỒ TRÒN CHO SẢN PHẨM ---
            const labels = [<c:forEach var="p" items="${top10Products}">"${p.productName}",</c:forEach>];
            const data = [<c:forEach var="p" items="${top10Products}">${p.totalRevenue},</c:forEach>];

            new Chart(ctx, {
                type: 'pie',
                data: {
                    labels: labels,
                    datasets: [{
                        data: data,
                        backgroundColor: [
                            '#198754', '#ffc107', '#0dcaf0', '#6f42c1', '#fd7e14',
                            '#20c997', '#0d6efd', '#6610f2', '#d63384', '#dc3545'
                        ],
                        borderWidth: 1
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { position: 'right' },
                        title: { 
                            display: true, 
                            text: 'Top 10 sản phẩm đóng góp doanh thu cao nhất',
                            font: { size: 16 }
                        },
                        tooltip: {
                            callbacks: {
                                label: function(context) {
                                    let value = context.parsed;
                                    return ' ' + context.label + ': ' + value.toLocaleString('vi-VN') + ' ₫';
                                }
                            }
                        }
                    }
                }
            });
        } else {
            // --- LOGIC CŨ: VẼ BIỂU ĐỒ CỘT DOANH THU (Giữ nguyên) ---
            const dataRevenue = [${dataJan}, ${dataFeb}, ${dataMar}, ${dataApr}, ${dataMay}, ${dataJun}, 
                                 ${dataJul}, ${dataAug}, ${dataSep}, ${dataOct}, ${dataNov}, ${dataDec}];

            new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: ['Tháng 1', 'Tháng 2', 'Tháng 3', 'Tháng 4', 'Tháng 5', 'Tháng 6', 
                             'Tháng 7', 'Tháng 8', 'Tháng 9', 'Tháng 10', 'Tháng 11', 'Tháng 12'],
                    datasets: [{
                        label: 'Doanh thu tháng',
                        data: dataRevenue,
                        backgroundColor: 'rgba(25, 135, 84, 0.2)',
                        borderColor: 'rgba(25, 135, 84, 1)',
                        borderWidth: 2,
                        borderRadius: 5,
                        order: 2
                    }, {
                        label: 'Xu hướng tăng trưởng',
                        data: dataRevenue,
                        type: 'line',
                        borderColor: '#ffc107',
                        borderWidth: 3,
                        pointBackgroundColor: '#ffc107',
                        tension: 0.4,
                        fill: false,
                        order: 1
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    scales: {
                        y: {
                            beginAtZero: true,
                            ticks: {
                                callback: function(value) {
                                    return value.toLocaleString('vi-VN') + ' ₫';
                                }
                            }
                        }
                    },
                    plugins: {
                        legend: { position: 'top' },
                        tooltip: {
                            callbacks: {
                                label: function(context) {
                                    return ' ' + context.dataset.label + ': ' + context.parsed.y.toLocaleString('vi-VN') + ' ₫';
                                }
                            }
                        }
                    }
                }
            });
        }
    });

    // Hàm Toggle (Giữ nguyên logic của Nhung KaKa)
    function toggleChart() {
        const chartDiv = document.getElementById('chartContainer');
        const tableDiv = document.getElementById('tableContainer');
        const btn = event.currentTarget; 

        if (chartDiv.style.display === 'none') {
            chartDiv.style.display = 'block';
            tableDiv.style.display = 'none';
            btn.innerHTML = '<i class="bi bi-table me-1"></i> XEM DANH SÁCH';
            btn.classList.replace('btn-info', 'btn-secondary');
            window.scrollTo({ top: 0, behavior: 'smooth' });
        } else {
            chartDiv.style.display = 'none';
            tableDiv.style.display = 'block';
            btn.innerHTML = '<i class="bi bi-bar-chart-line me-1"></i> XEM BIỂU ĐỒ';
            btn.classList.replace('btn-secondary', 'btn-info');
        }
    }
</script>                
                
    <%@include file="/common/footer.jspf" %>
</body>
</html>