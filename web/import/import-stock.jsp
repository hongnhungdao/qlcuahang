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

        /* PHẦN XỬ LÝ Ô ĐƠN VỊ: Ẩn dấu mũi tên v nhưng giữ nguyên thẻ select */
        .no-arrow-select {
            background-image: none !important; /* Xóa mũi tên Bootstrap */
            padding-right: 0.75rem !important;
            appearance: none; /* Xóa mũi tên mặc định trình duyệt */
            -webkit-appearance: none;
            -moz-appearance: none;
            pointer-events: none; /* Khóa không cho người dùng bấm vào */
            background-color: #f8f9fa !important; /* Màu xám nhẹ giống readonly */
        }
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
                <label class="info-label">Mã phiếu</label>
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
                    <label class="form-label fw-bold">Chọn sản phẩm</label>
                    <select id="productSelect" class="form-select" onchange="updateProductUnit()">
                        <option value="">-- Chọn thuốc --</option>
                        <c:forEach var="t" items="${products}">
                            <option value="${t.id}" 
                                    data-name="${t.name}" 
                                    data-unit-lon="${t.unit}" 
                                    data-unit-coban="${t.baseUnit}" 
                                    data-rate="${t.conversionRate}" 
                                    data-supplier="${t.supplierId}" 
                                    data-profit="${t.profitRate}"
                                    class="product-option">
                                ${t.name}
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-bold text-muted small">Mã số lô</label>
                    <input type="text" id="batchId" class="form-control bg-light fw-bold" readonly>
                </div>

                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="small fw-bold">Đơn vị nhập</label>
                        <select id="unitSelect" class="form-select no-arrow-select">
                        </select>
                    </div>
                    <div class="col-6">
                        <label class="small fw-bold">Số lượng nhập</label>
                        <input type="number" id="quantity" class="form-control" value="1" min="1">
                    </div>
                </div>

                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="small fw-bold text-primary">Giá nhập (Đơn vị lớn)</label>
                        <input type="number" id="importPrice" class="form-control" value="0" oninput="calculatePrices()">
                    </div>
                    <div class="col-6">
                        <label class="small fw-bold text-success" id="salePriceLabel">Giá bán (Đơn vị lớn)</label>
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
                    <button type="button" class="btn btn-outline-secondary px-4 me-2" onclick="location.reload()">Làm mới</button>
                    <form id="importForm" method="post" style="display: inline;">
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
    /* GIỮ NGUYÊN TOÀN BỘ LOGIC SCRIPT CỦA BẠN */
    let importItems = [];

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

    function filterProductsByProvider() {
        const providerId = document.getElementById("providerSelect").value;
        const productSelect = document.getElementById("productSelect");
        const options = productSelect.querySelectorAll(".product-option");
        productSelect.value = ""; 
        document.getElementById("unitSelect").innerHTML = "";
        options.forEach(opt => {
            if (providerId !== "" && opt.getAttribute("data-supplier") === providerId) {
                opt.style.display = "block";
            } else {
                opt.style.display = "none";
            }
        });
    }

    function updateProductUnit() {
        const sel = document.getElementById("productSelect");
        const opt = sel.options[sel.selectedIndex];
        const unitSelect = document.getElementById("unitSelect");
        unitSelect.innerHTML = ""; 

        if (opt && opt.value !== "") {
            const unitLon = opt.getAttribute("data-unit-lon"); 
            unitSelect.innerHTML = '<option value="lon" selected>' + unitLon + '</option>';
            calculatePrices();
        }
    }

    function calculatePrices() {
            const sel = document.getElementById("productSelect");
            const opt = sel.options[sel.selectedIndex];
            if (!opt || opt.value === "") return;

            const importPrice = parseFloat(document.getElementById("importPrice").value) || 0;
            let profitPercent = parseFloat(opt.getAttribute("data-profit"));
            if (isNaN(profitPercent) || profitPercent <= 0) profitPercent = 15; 

            // Tính giá bán ban đầu dựa trên % lợi nhuận
            let salePriceLarge = importPrice * (1 + profitPercent / 100);

            // --- LOGIC MỚI: LÀM TRÒN LÊN HÀNG NGHÌN ---
            // Chia 1000, làm tròn lên bằng Math.ceil, rồi nhân lại với 1000
            let roundedSalePrice = Math.ceil(salePriceLarge / 1000) * 1000;

            // Hiển thị giá đã làm tròn ra màn hình
            document.getElementById("salePrice").value = roundedSalePrice;
        }

    function addItemToTable() {
        const productSel = document.getElementById("productSelect");
        const providerSel = document.getElementById("providerSelect");
        const batchInput = document.getElementById("batchId");

        if (!productSel.value) { alert("Hãy chọn thuốc!"); return; }

        const price = parseFloat(document.getElementById("importPrice").value) || 0;
        const sPrice = parseFloat(document.getElementById("salePrice").value) || 0;
        const quantity = parseInt(document.getElementById("quantity").value) || 0;
        const mfg = document.getElementById("manufacturingDate").value;
        const exp = document.getElementById("expiryDate").value;
        const bId = batchInput.value;

        if (price <= 0 || quantity <= 0 || !mfg || !exp || !bId) { 
            alert("Vui lòng nhập đủ thông tin Ngày SX, HSD, Giá và Số lượng!"); 
            return; 
        }

        const selectedOpt = productSel.options[productSel.selectedIndex];
        const unitSel = document.getElementById("unitSelect");
        
        /* GIỮ NGUYÊN CÁCH LẤY DỮ LIỆU CỦA BẠN */
        let unitText = unitSel.options[unitSel.selectedIndex].text;

        importItems.push({
            productId: productSel.value,
            productName: selectedOpt.getAttribute("data-name"),
            batchId: bId, 
            quantity: quantity,
            importPrice: price,
            salePrice: sPrice, 
            manufacturingDate: mfg,
            expiryDate: exp,
            totalPrice: quantity * price,
            unit: unitText
        });

        providerSel.disabled = true;
        renderImportTable();

        productSel.value = "";
        document.getElementById("importPrice").value = "0";
        document.getElementById("salePrice").value = "0";
        document.getElementById("unitSelect").innerHTML = "";
        document.getElementById("manufacturingDate").value = "";
        document.getElementById("expiryDate").value = "";
        batchInput.value = "LOT" + getTimestamp();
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
                    <small class='text-success'>Giá bán: \${item.salePrice.toLocaleString()} đ</small>
                </td>
                <td class='text-center'>
                    <span class="badge bg-info text-dark">\${item.batchId}</span><br>
                    <small class='text-danger'>HSD: \${item.expiryDate}</small>
                </td>
                <td class='text-center'>\${item.quantity} \${item.unit}</td>
                <td class='text-end pe-3 fw-bold'>\${item.totalPrice.toLocaleString()} đ</td>
                <td class='text-center'>
                    <button type='button' class='btn btn-sm text-danger' onclick='removeItem(\${index})'>✕</button>
                </td>
            </tr>`;
        });
        document.getElementById("totalAmountText").innerText = totalAmount.toLocaleString('vi-VN');
        if (importItems.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-5">Chưa có sản phẩm nào</td></tr>';
        }
    }

    function removeItem(index) {
        importItems.splice(index, 1);
        if(importItems.length === 0) document.getElementById("providerSelect").disabled = false;
        renderImportTable();
    }

    function submitImportForm() {
        if (importItems.length === 0) { 
            alert("Chưa có thuốc trong danh sách!"); 
            return; 
        }
        
        if (confirm("Xác nhận nhập kho?")) {
            const pId = document.getElementById("providerSelect").value;
            const iId = document.getElementById("importId").value;

            document.getElementById("finalProviderId").value = pId;
            document.getElementById("finalImportId").value = iId;
            document.getElementById("finalImportListData").value = JSON.stringify(importItems);

            const form = document.getElementById("importForm");
            form.method = "POST"; 
            form.action = "${pageContext.request.contextPath}/ProviderServlet?action=saveImport"; 
            form.submit();
        }
    }
</script>
</body>
</html>