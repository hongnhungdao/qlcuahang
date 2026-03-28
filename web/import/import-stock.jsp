<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>Lập Phiếu Nhập Kho - Quản Lý Nhà Thuốc</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
    <style>
        body { background-color: #f4f7f6; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        .main-card { background: white; border-radius: 15px; box-shadow: 0 10px 30px rgba(0,0,0,0.1); padding: 30px; margin-top: 20px; }
        .table thead { background-color: #198754; color: white; }
        .info-label { font-size: 0.85rem; color: #6c757d; font-weight: 700; text-transform: uppercase; margin-bottom: 5px; display: block; }
        .product-option { display: none; } 
    </style>
</head>
<body>
<%@include file="../common/header.jspf" %>

<div class="container mb-5">
    <div class="main-card">
        <div class="d-flex justify-content-between align-items-center mb-4 border-bottom pb-3">
            <h3 class="text-success fw-bold m-0">LẬP PHIẾU NHẬP HÀNG</h3>
        </div>
        
        <div class="row mb-4 p-3 bg-light rounded border">
            <div class="col-md-3">
                <label class="info-label">Mã phiếu (Tự động)</label>
                <input type="text" id="importId" class="form-control fw-bold text-danger bg-white" readonly>
            </div>
            <div class="col-md-3">
                <label class="info-label">Ngày lập phiếu</label>
                <input type="date" id="importDate" class="form-control bg-white" readonly>
            </div>
            <div class="col-md-6">
                <label class="info-label text-primary">Nhà cung cấp đối tác</label>
                <select id="providerSelect" class="form-select border-primary fw-bold" onchange="filterProductsByProvider()">
                    <option value="">-- Chọn Nhà Cung Cấp Để Tìm Thuốc --</option>
                    <c:forEach var="p" items="${providers}">
                        <option value="${p.id}">${p.name} (${p.id})</option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="row">
            <div class="col-md-4 border-end">
                <div class="mb-3">
                    <label class="form-label fw-bold">1. Chọn sản phẩm</label>
                    <select id="productSelect" class="form-select" onchange="updateProductUnit()">
                        <option value="">-- Chọn thuốc --</option>
                        <c:forEach var="t" items="${products}">
                            <option value="${t.id}" 
                                    data-name="${t.name}" 
                                    data-unit-lon="${t.unit}" 
                                    data-unit-coban="${t.baseUnit}" 
                                    data-rate="${t.conversionRate}" 
                                    data-supplier="${t.supplierId}" 
                                    class="product-option">
                                ${t.name}
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-bold text-muted small">Mã Số Lô (Tự động)</label>
                    <input type="text" id="batchId" class="form-control bg-light fw-bold" readonly>
                </div>

                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="small fw-bold">Đơn vị nhập</label>
                        <select id="unitSelect" class="form-select" onchange="calculatePrices()">
                            </select>
                    </div>
                    <div class="col-6">
                        <label class="small fw-bold">Số lượng nhập</label>
                        <input type="number" id="quantity" class="form-control" value="1" min="1">
                    </div>
                </div>

                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="small fw-bold text-primary">Giá nhập</label>
                        <input type="number" id="importPrice" class="form-control" value="0" oninput="calculatePrices()">
                    </div>
                    <div class="col-6">
                        <label class="small fw-bold text-success" id="salePriceLabel">Giá bán</label>
                        <input type="number" id="salePrice" class="form-control bg-light fw-bold text-success" readonly>
                    </div>
                </div>

                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="small fw-bold">Ngày sản xuất</label>
                        <input type="date" id="manufacturingDate" class="form-control">
                    </div>
                    <div class="col-6">
                        <label class="small fw-bold text-danger">Hạn sử dụng</label>
                        <input type="date" id="expiryDate" class="form-control">
                    </div>
                </div>

                <button type="button" class="btn btn-success w-100 fw-bold py-2 shadow-sm" onclick="addItemToTable()">
                    THÊM VÀO DANH SÁCH ➔
                </button>
            </div>

            <div class="col-md-8">
                <div class="table-responsive bg-white rounded shadow-sm border" style="min-height: 350px;">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-success text-center">
                            <tr>
                                <th class="text-start">Tên thuốc</th>
                                <th>Lô/Hạn dùng</th>
                                <th>Số lượng</th>
                                <th>Thành tiền</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody id="importTableBody">
                            <tr><td colspan="5" class="text-center text-muted py-5">Chưa có sản phẩm nào</td></tr>
                        </tbody>
                    </table>
                </div>

                <div class="d-flex justify-content-between align-items-center bg-light p-3 rounded mt-3 border">
                    <span class="fw-bold text-uppercase text-muted">Tổng cộng phiếu:</span>
                    <h3 class="mb-0 text-danger fw-bold"><span id="totalAmountText">0</span> VNĐ</h3>
                </div>
                
                <div class="mt-4 text-end">
                    <button type="button" class="btn btn-outline-secondary px-4 me-2" onclick="resetPage()">Làm mới</button>
                    <form id="importForm" action="ProviderServlet" method="post" style="display: inline;">
                        <input type="hidden" name="action" value="saveImport">
                        <input type="hidden" name="importId" id="finalImportId">
                        <input type="hidden" name="providerId" id="finalProviderId">
                        <input type="hidden" name="importListData" id="finalImportListData">
                        <button type="button" class="btn btn-primary btn-lg px-5 fw-bold shadow" onclick="submitImportForm()">
                            XÁC NHẬN NHẬP KHO
                        </button>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<%@include file="../common/footer.jspf" %>
    
<script>
    let importItems = [];

    // Tự động tạo mã theo thời gian của bạn
    document.addEventListener("DOMContentLoaded", function() {
        const now = new Date();
        document.getElementById("importDate").value = now.toISOString().split('T')[0];
        const ts = getTimestamp();
        document.getElementById("importId").value = "PN" + ts;
        document.getElementById("batchId").value = "LOT" + ts;
    });

    function getTimestamp() {
        const now = new Date();
        return now.getFullYear() + 
               String(now.getMonth() + 1).padStart(2, '0') + 
               String(now.getDate()).padStart(2, '0') + 
               String(now.getHours()).padStart(2, '0') + 
               String(now.getMinutes()).padStart(2, '0') + 
               String(now.getSeconds()).padStart(2, '0');
    }

    // Lọc thuốc theo nhà cung cấp (Đã fix lỗi so sánh ID)
    function filterProductsByProvider() {
        const providerId = document.getElementById("providerSelect").value;
        const productSelect = document.getElementById("productSelect");
        const options = productSelect.querySelectorAll(".product-option");

        productSelect.value = ""; 
        document.getElementById("unitSelect").innerHTML = "";

        options.forEach(opt => {
            const productSupplierId = opt.getAttribute("data-supplier");
            // So sánh trực tiếp ID nhà cung cấp
            if (providerId !== "" && productSupplierId === providerId) {
                opt.style.display = "block";
            } else {
                opt.style.display = "none";
            }
        });
    }

    // Cập nhật đơn vị: Mặc định hiện đơn vị lớn lên đầu
//    function updateProductUnit() {
//        const sel = document.getElementById("productSelect");
//        const opt = sel.options[sel.selectedIndex];
//        const unitSelect = document.getElementById("unitSelect");
//        const label = document.getElementById("salePriceLabel");
//
//        if(opt && opt.value !== "") {
//            const unitLon = opt.getAttribute("data-unit-lon");
//            const unitNho = opt.getAttribute("data-unit-coban");
//
//            // Render và tự động chọn đơn vị lớn (selected)
//            unitSelect.innerHTML = `
//                <option value="lon" selected>${unitLon}</option>
//                <option value="nho">${unitNho}</option>
//            `;
//
//            if(label) label.innerText = "Giá bán lẻ (1 " + unitNho + ")";
//            calculatePrices();
//        } else {
//            unitSelect.innerHTML = "";
//        }
//    }

function updateProductUnit() {
    const sel = document.getElementById("productSelect");
    const opt = sel.options[sel.selectedIndex];
    const unitSelect = document.getElementById("unitSelect");
    const label = document.getElementById("salePriceLabel");
    
    // Reset ô đơn vị nhập
    unitSelect.innerHTML = "";

    if (opt && opt.value !== "") {
        // Lấy dữ liệu từ các data attribute tiếng Anh của bạn
        const unitLon = opt.getAttribute("data-unit-lon"); 
        const unitNho = opt.getAttribute("data-unit-coban");
        
        // Chỉ tạo 1 option duy nhất cho đơn vị lớn
        if (unitLon) {
            unitSelect.innerHTML = `
                <option value="lon" selected>\${unitLon}</option>
            `;
        }
        
        // Cập nhật nhãn giá bán lẻ dựa trên đơn vị cơ bản (baseUnit)
        if (label && unitNho) {
            label.innerText = "Giá bán lẻ (1 " + unitNho + ")";
        }
        
        calculatePrices();
    }
}

    // Tính giá bán lẻ chuẩn (Giá nhập / Tỷ lệ quy đổi + Lãi 10%)
    function calculatePrices() {
        const sel = document.getElementById("productSelect");
        const opt = sel.options[sel.selectedIndex];
        if (!opt || opt.value === "") return;

        const importPrice = parseFloat(document.getElementById("importPrice").value) || 0;
        const rate = parseInt(opt.getAttribute("data-rate")) || 1;
        const profitPercent = 10; // Bạn có thể thay đổi tỷ lệ lãi ở đây

        const unitType = document.getElementById("unitSelect").value;
        let salePricePerBase = 0;

        if (unitType === "lon") {
            // Ví dụ: Nhập 1 hộp 100k, quy đổi 10 viên -> 1 viên 10k + lãi = 11k
            salePricePerBase = (importPrice / rate) * (1 + profitPercent / 100);
        } else {
            // Nhập lẻ: 1 viên 10k + lãi = 11k
            salePricePerBase = importPrice * (1 + profitPercent / 100);
        }

        document.getElementById("salePrice").value = Math.round(salePricePerBase);
    }



    function addItemToTable() {
        const productSel = document.getElementById("productSelect");
        const providerSel = document.getElementById("providerSelect");
        const unitSel = document.getElementById("unitSelect"); // Thêm biến này

        if (!providerSel.value) { alert("Vui lòng chọn Nhà cung cấp!"); return; }
        if (!productSel.value) { alert("Vui lòng chọn thuốc!"); return; }

        const price = parseFloat(document.getElementById("importPrice").value) || 0;
        const sPrice = parseFloat(document.getElementById("salePrice").value) || 0;
        const quantity = parseInt(document.getElementById("quantity").value) || 0;
        const mfg = document.getElementById("manufacturingDate").value;
        const exp = document.getElementById("expiryDate").value;

        if (price <= 0 || quantity <= 0) { alert("Giá và số lượng phải lớn hơn 0!"); return; }
        if (!mfg || !exp) { alert("Nhập ngày SX và HSD!"); return; }

        const selectedOpt = productSel.options[productSel.selectedIndex];

        // LẤY ĐƠN VỊ: Đảm bảo unitSel có dữ liệu
        let unitText = "";
        if (unitSel.options.length > 0) {
            unitText = unitSel.options[unitSel.selectedIndex].text;
        } else {
            alert("Chưa có đơn vị tính!"); return;
        }

        importItems.push({
            productId: productSel.value,
            productName: selectedOpt.getAttribute("data-name"),
            batchId: document.getElementById("batchId").value,
            quantity: quantity,
            importPrice: price,
            salePrice: sPrice, 
            manufacturingDate: mfg,
            expiryDate: exp,
            totalPrice: quantity * price,
            unit: unitText // Tên thuộc tính 'unit' này phải khớp với model ImportDetail.java
        });

        providerSel.disabled = true;
        renderImportTable();

        // Reset form và tạo mã lô mới theo logic cũ của bạn
        productSel.value = "";
        document.getElementById("importPrice").value = "0";
        document.getElementById("salePrice").value = "0";
        document.getElementById("unitSelect").innerHTML = "";
        document.getElementById("batchId").value = "LOT" + getTimestamp();
    }
    function renderImportTable() {
        const tbody = document.getElementById("importTableBody");
        tbody.innerHTML = ""; 
        let totalAmount = 0;

        importItems.forEach((item, index) => {
            totalAmount += item.totalPrice;
            tbody.innerHTML += `<tr>
                <td class='ps-3'>
                    <div class='fw-bold'>\${item.productName}</div>
                    <small class='text-success'>Bán lẻ: \${item.salePrice.toLocaleString()} đ</small>
                </td>
                <td class='text-center'>
                    \${item.batchId}<br><small class='text-danger'>HSD: \${item.expiryDate}</small>
                </td>
                <td class='text-center'>\${item.quantity} \${item.unit}</td>
                <td class='text-end pe-3 fw-bold'>\${item.totalPrice.toLocaleString()} đ</td>
                <td class='text-center'>
                    <button type='button' class='btn btn-sm text-danger' onclick='removeItem(\${index})'>✕</button>
                </td>
            </tr>`;
        });
        document.getElementById("totalAmountText").innerText = totalAmount.toLocaleString('vi-VN');
    }

    function removeItem(index) {
        importItems.splice(index, 1);
        if(importItems.length === 0) document.getElementById("providerSelect").disabled = false;
        renderImportTable();
    }

    function resetPage() {
        if(confirm("Làm mới trang?")) location.reload();
    }

    function submitImportForm() {
        if (importItems.length === 0) { alert("Chưa có thuốc trong danh sách!"); return; }
        if (confirm("Xác nhận nhập kho?")) {
            document.getElementById("finalProviderId").value = document.getElementById("providerSelect").value;
            document.getElementById("finalImportId").value = document.getElementById("importId").value;
            document.getElementById("finalImportListData").value = JSON.stringify(importItems);
            document.getElementById("importForm").submit();
        }
    }
</script>
</body>
</html>