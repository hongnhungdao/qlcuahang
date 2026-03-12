<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Lập Phiếu Nhập Kho</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #f4f7f6; font-family: 'Segoe UI', sans-serif; }
        .main-card { background: white; border-radius: 15px; box-shadow: 0 4px 20px rgba(0,0,0,0.08); padding: 25px; margin-top: 20px; }
        .table thead { background-color: #198754; color: white; text-align: center; }
        .unit-badge { background-color: #e9ecef; color: #198754; padding: 2px 8px; border-radius: 4px; font-weight: bold; }
        .info-label { font-size: 0.9rem; color: #6c757d; font-weight: 600; }
    </style>
</head>
<body onload="initPage()">
<%@include file="../common/header.jspf" %>

<div class="container mb-5">
    <div class="main-card">
        <h3 class="text-success fw-bold text-center mb-4">LẬP PHIẾU NHẬP HÀNG</h3>
        
        <div class="row mb-4 p-3 bg-light rounded border">
            <div class="col-md-3">
                <label class="info-label">Mã phiếu</label>
                <input type="text" id="displayMaPhieu" class="form-control fw-bold text-danger" readonly>
            </div>
            <div class="col-md-3">
                <label class="info-label">Ngày lập phiếu</label>
                <input type="date" id="ngayLapPhieu" class="form-control" readonly>
            </div>
            <div class="col-md-6">
                <label class="info-label text-primary">Nhà cung cấp</label>
                <select id="providerId" class="form-select border-primary" onchange="filterByProvider()">
                    <option value="ALL">-- Chọn Nhà Cung Cấp --</option>
                    <c:forEach var="p" items="${providers}">
                        <option value="${p.id}">${p.name}</option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="row">
            <div class="col-md-4 border-end">
                <div class="mb-3">
                    <label class="form-label fw-bold">1. Chọn thuốc</label>
                    <select id="productId" class="form-select" onchange="updateUnit()">
                        <option value="" disabled selected>-- Chọn thuốc --</option>
                        <c:forEach var="t" items="${products}">
                            <option value="${t.id}" 
                                    data-name="${t.name}" 
                                    data-unit="${t.unit}" 
                                    data-provider="${t.supplierId}" 
                                    class="p-opt">
                                ${t.name}
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-bold text-muted small">Mã Lô (Tự động)</label>
                    <input type="text" id="batchId" class="form-control bg-light" readonly>
                </div>

                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="small fw-bold">Số lượng (<span id="uHint" class="text-success">...</span>)</label>
                        <input type="number" id="qty" class="form-control" value="1" min="1">
                    </div>
                    <div class="col-6">
                        <label class="small fw-bold">Giá nhập / ĐV</label>
                        <input type="number" id="price" class="form-control" value="0">
                    </div>
                </div>

                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="small fw-bold text-danger">Ngày sản xuất</label>
                        <input type="date" id="mfgDate" class="form-control">
                    </div>
                    <div class="col-6">
                        <label class="small fw-bold text-danger">Hạn sử dụng</label>
                        <input type="date" id="expDate" class="form-control">
                    </div>
                </div>

                <button type="button" class="btn btn-success w-100 fw-bold py-2 mt-2" onclick="addToList()">THÊM VÀO PHIẾU ➔</button>
            </div>

            <div class="col-md-8">
                <h5 class="fw-bold text-secondary mb-3 px-2">Chi tiết danh sách nhập</h5>
                <div class="table-responsive" style="min-height: 350px;">
                    <table class="table table-bordered table-hover align-middle">
                        <thead>
                            <tr>
                                <th>Tên thuốc</th>
                                <th>Mã Lô</th>
                                <th>Hạn dùng</th>
                                <th>Số lượng</th>
                                <th>Thành tiền</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody id="tableBody"></tbody>
                    </table>
                </div>

                <div class="text-end bg-light p-3 rounded mt-3 shadow-sm border">
                    <h5 class="mb-0 text-muted">Tổng thanh toán: 
                        <span id="totalTxt" class="text-danger fw-bold fs-3">0</span> đ
                    </h5>
                </div>
                
                <div class="mt-4 text-end">
                    <button type="button" class="btn btn-outline-secondary me-2" onclick="location.reload()">Hủy phiếu</button>

                    <form id="importForm" action="ProviderServlet" method="post" style="display: inline;">
                        <input type="hidden" name="action" value="saveImport">
                        <input type="hidden" name="importId" id="importId">
                        <input type="hidden" name="finalMaNCC" id="finalMaNCC">
                        <input type="hidden" name="importListData" id="importListData">

                        <button type="button" class="btn btn-primary btn-lg px-5 fw-bold" onclick="submitImport()">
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

    function initPage() {
        const now = new Date();
        document.getElementById("ngayLapPhieu").value = now.toISOString().split('T')[0];

        // Tạo Mã Phiếu MP + YYYYMMDDHHMMSS
        const code = "MP" + now.getFullYear() + 
                     String(now.getMonth() + 1).padStart(2, '0') + 
                     String(now.getDate()).padStart(2, '0') + 
                     String(now.getHours()).padStart(2, '0') + 
                     String(now.getMinutes()).padStart(2, '0') + 
                     String(now.getSeconds()).padStart(2, '0');

        document.getElementById("displayMaPhieu").value = code;
        generateBatchId();
    }

    function generateBatchId() {
        const now = new Date();
        document.getElementById("batchId").value = "LO" + now.getTime().toString().slice(-8);
    }

    function filterByProvider() {
        const selected = document.getElementById("providerId").value;
        const options = document.querySelectorAll(".p-opt");
        document.getElementById("productId").value = ""; 
        options.forEach(opt => {
            opt.style.display = (selected === "ALL" || opt.getAttribute("data-provider") === selected) ? "block" : "none";
        });
    }

    function updateUnit() {
        const sel = document.getElementById("productId");
        const unit = sel.options[sel.selectedIndex].getAttribute("data-unit");
        document.getElementById("uHint").innerText = unit || "ĐV";
    }

    function addToList() {
        const sel = document.getElementById("productId");
        const provSel = document.getElementById("providerId");
        
        if (provSel.value === "ALL" || !sel.value) {
            alert("Vui lòng chọn NCC và thuốc!"); return;
        }

        const price = parseFloat(document.getElementById("price").value) || 0;
        const qty = parseInt(document.getElementById("qty").value) || 0;
        const mfg = document.getElementById("mfgDate").value;
        const exp = document.getElementById("expDate").value;

        if (price <= 0 || qty <= 0 || !exp || !mfg) {
            alert("Nhập đủ thông tin thuốc!"); return;
        }

        const selectedOpt = sel.options[sel.selectedIndex];
        importItems.push({
            productId: sel.value,
            productName: selectedOpt.getAttribute("data-name"),
            batchId: document.getElementById("batchId").value,
            quantity: qty,
            importPrice: price,
            manufacturingDate: mfg,
            expiryDate: exp,
            totalPrice: qty * price,
            unit: selectedOpt.getAttribute("data-unit")
        });

        provSel.disabled = true;
        renderTable();
        generateBatchId();
    }

    function renderTable() {
        const tbody = document.getElementById("tableBody");
        tbody.innerHTML = ""; 
        let grandTotal = 0;

        importItems.forEach((it, idx) => {
            grandTotal += it.totalPrice;
            tbody.innerHTML += `<tr>
                <td class='ps-3 fw-bold'>\${it.productName}</td>
                <td class='text-center'><small>\${it.batchId}</small></td>
                <td class='text-center'>\${it.expiryDate}</td>
                <td class='text-center'><b>\${it.quantity}</b> <span class='unit-badge'>\${it.unit}</span></td>
                <td class='text-end pe-3 fw-bold text-primary'>\${it.totalPrice.toLocaleString()} đ</td>
                <td class='text-center'><button type='button' class='btn btn-sm btn-outline-danger' onclick='removeItem(\${idx})'>✕</button></td>
            </tr>`;
        });
        document.getElementById("totalTxt").innerText = grandTotal.toLocaleString();
    }

    function removeItem(idx) {
        importItems.splice(idx, 1);
        if(importItems.length === 0) document.getElementById("providerId").disabled = false;
        renderTable();
    }

    function submitImport() {
        if (importItems.length === 0) { alert("Phiếu trống!"); return; }
        if (confirm("Xác nhận nhập kho?")) {
            document.getElementById("finalMaNCC").value = document.getElementById("providerId").value;
            document.getElementById("importId").value = document.getElementById("displayMaPhieu").value;
            document.getElementById("importListData").value = JSON.stringify(importItems);
            document.getElementById("importForm").submit();
        }
    }
</script>
</body>
</html>