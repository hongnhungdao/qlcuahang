<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Lập Phiếu Nhập Kho - Quản Lý Nhà Thuốc</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #f4f7f6; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        .main-card { background: white; border-radius: 15px; box-shadow: 0 10px 30px rgba(0,0,0,0.1); padding: 30px; margin-top: 20px; }
        .table thead { background-color: #198754; color: white; }
        .unit-badge { background-color: #e9ecef; color: #198754; padding: 2px 8px; border-radius: 4px; font-weight: bold; font-size: 0.8rem; }
        .info-label { font-size: 0.85rem; color: #6c757d; font-weight: 700; text-transform: uppercase; margin-bottom: 5px; display: block; }
        .form-control:focus, .form-select:focus { border-color: #198754; box-shadow: 0 0 0 0.25 red rgba(25, 135, 84, 0.25); }
        #totalTxt { letter-spacing: 1px; }
    </style>
</head>
<body onload="initPage()">
<%@include file="../common/header.jspf" %>

<div class="container mb-5">
    <div class="main-card">
        <div class="d-flex justify-content-between align-items-center mb-4 border-bottom pb-3">
            <h3 class="text-success fw-bold m-0">LẬP PHIẾU NHẬP HÀNG</h3>
            <span class="badge bg-success">Trạng thái: Đang soạn thảo</span>
        </div>
        
        <div class="row mb-4 p-3 bg-light rounded border">
            <div class="col-md-3">
                <label class="info-label">Mã phiếu</label>
                <input type="text" id="displayMaPhieu" class="form-control fw-bold text-danger bg-white" readonly>
            </div>
            <div class="col-md-3">
                <label class="info-label">Ngày lập phiếu</label>
                <input type="date" id="ngayLapPhieu" class="form-control bg-white" readonly>
            </div>
            <div class="col-md-6">
                <label class="info-label text-primary">Nhà cung cấp đối tác</label>
                <select id="providerId" class="form-select border-primary fw-bold" onchange="filterByProvider()">
                    <option value="ALL">-- Chọn Nhà Cung Cấp --</option>
                    <c:forEach var="p" items="${providers}">
                        <option value="${p.id}">${p.name} - ${p.id}</option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="row">
            <div class="col-md-4 border-end">
                <div class="mb-3">
                    <label class="form-label fw-bold">1. Chọn sản phẩm</label>
                    <select id="productId" class="form-select" onchange="updateUnit()">
                        <option value="" disabled selected>-- Tìm thuốc/sản phẩm --</option>
                        <c:forEach var="t" items="${products}">
                            <option value="${t.id}" 
                                    data-name="${t.name}" 
                                    data-unit="${t.unit}" 
                                    data-provider="${t.id}" 
                                    class="p-opt">
                                ${t.name} (${t.id})
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-bold text-muted small">Mã Số Lô (Hệ thống tự tạo)</label>
                    <div class="input-group">
                        <span class="input-group-text bg-white"><i class="bi bi-tag"></i></span>
                        <input type="text" id="batchId" class="form-control bg-light fw-bold" readonly>
                    </div>
                </div>

                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="small fw-bold">Số lượng nhập (<span id="uHint" class="text-success">...</span>)</label>
                        <input type="number" id="qty" class="form-control" value="1" min="1">
                    </div>
                    <div class="col-6">
                        <label class="small fw-bold">Giá nhập / ĐV</label>
                        <input type="number" id="price" class="form-control" value="0" min="0">
                    </div>
                </div>

                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="small fw-bold text-secondary">Ngày sản xuất</label>
                        <input type="date" id="mfgDate" class="form-control">
                    </div>
                    <div class="col-6">
                        <label class="small fw-bold text-danger">Hạn sử dụng</label>
                        <input type="date" id="expDate" class="form-control">
                    </div>
                </div>

                <button type="button" class="btn btn-success w-100 fw-bold py-2 shadow-sm" onclick="addToList()">
                    THÊM VÀO DANH SÁCH ➔
                </button>
            </div>

            <div class="col-md-8">
                <h5 class="fw-bold text-secondary mb-3 px-2">Chi tiết danh mục hàng nhập</h5>
                <div class="table-responsive bg-white rounded shadow-sm border" style="min-height: 350px;">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-success">
                            <tr class="text-center">
                                <th class="text-start" style="width: 30%">Tên thuốc</th>
                                <th>Lô/Hạn dùng</th>
                                <th>Số lượng</th>
                                <th>Thành tiền</th>
                                <th>#</th>
                            </tr>
                        </thead>
                        <tbody id="tableBody">
                            <tr>
                                <td colspan="5" class="text-center text-muted py-5">Chưa có sản phẩm nào được chọn</td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <div class="d-flex justify-content-between align-items-center bg-light p-3 rounded mt-3 border">
                    <span class="fw-bold text-uppercase text-muted">Tổng cộng phiếu:</span>
                    <h3 class="mb-0 text-danger fw-bold">
                        <span id="totalTxt">0</span> <small>VNĐ</small>
                    </h3>
                </div>
                
                <div class="mt-4 text-end">
                    <button type="button" class="btn btn-outline-secondary px-4 me-2" onclick="handleCancel()">Hủy bỏ</button>

                    <form id="importForm" action="ProviderServlet" method="post" style="display: inline;">
                        <input type="hidden" name="action" value="saveImport">
                        <input type="hidden" name="importId" id="importId">
                        <input type="hidden" name="finalMaNCC" id="finalMaNCC">
                        <input type="hidden" name="importListData" id="importListData">

                        <button type="button" class="btn btn-primary btn-lg px-5 fw-bold shadow" onclick="submitImport()">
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

        // Mã phiếu định dạng: PN-YYYYMMDD-HHMMSS
        const code = "PN" + now.getFullYear() + 
                     String(now.getMonth() + 1).padStart(2, '0') + 
                     String(now.getDate()).padStart(2, '0') + "-" +
                     String(now.getHours()).padStart(2, '0') + 
                     String(now.getMinutes()).padStart(2, '0') + 
                     String(now.getSeconds()).padStart(2, '0');

        document.getElementById("displayMaPhieu").value = code;
        generateBatchId();
    }

    function generateBatchId() {
        const now = new Date();
        // Tạo mã lô duy nhất dựa trên timestamp
        document.getElementById("batchId").value = "L" + now.getTime().toString().slice(-7);
    }

    function filterByProvider() {
        const selected = document.getElementById("providerId").value;
        const options = document.querySelectorAll(".p-opt");
        document.getElementById("productId").value = ""; 
        document.getElementById("uHint").innerText = "...";
        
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
            alert("Vui lòng chọn Nhà cung cấp và Sản phẩm!"); return;
        }

        const price = parseFloat(document.getElementById("price").value) || 0;
        const qty = parseInt(document.getElementById("qty").value) || 0;
        const mfg = document.getElementById("mfgDate").value;
        const exp = document.getElementById("expDate").value;

        // Validation logic
        if (price <= 0 || qty <= 0) {
            alert("Số lượng và giá phải lớn hơn 0!"); return;
        }
        if (!mfg || !exp) {
            alert("Vui lòng nhập Ngày sản xuất và Hạn dùng!"); return;
        }
        if (new Date(mfg) >= new Date(exp)) {
            alert("Ngày sản xuất phải nhỏ hơn Hạn sử dụng!"); return;
        }

        const selectedOpt = sel.options[sel.selectedIndex];
        
        // Thêm vào mảng dữ liệu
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

        // Khóa không cho đổi NCC khi đã bắt đầu chọn thuốc
        provSel.disabled = true;
        
        renderTable();
        generateBatchId();
        
        // Reset field nhập liệu (giữ lại ngày để nhập nhanh lô khác)
        document.getElementById("productId").value = "";
        document.getElementById("qty").value = "1";
    }

    function renderTable() {
        const tbody = document.getElementById("tableBody");
        if (importItems.length === 0) {
            tbody.innerHTML = `<tr><td colspan="5" class="text-center text-muted py-5">Chưa có sản phẩm nào được chọn</td></tr>`;
            document.getElementById("totalTxt").innerText = "0";
            return;
        }

        tbody.innerHTML = ""; 
        let grandTotal = 0;

        importItems.forEach((it, idx) => {
            grandTotal += it.totalPrice;
            tbody.innerHTML += `<tr>
                <td class='ps-3'>
                    <div class="fw-bold text-dark">\${it.productName}</div>
                    <small class="text-muted">Mã: \${it.productId}</small>
                </td>
                <td class='text-center'>
                    <span class="badge bg-light text-dark border">\${it.batchId}</span><br>
                    <small class="text-danger">HSD: \${it.expiryDate}</small>
                </td>
                <td class='text-center'>
                    <span class="fw-bold">\${it.quantity}</span> <span class='unit-badge'>\${it.unit}</span>
                </td>
                <td class='text-end pe-3 fw-bold text-primary'>
                    \${it.totalPrice.toLocaleString('vi-VN')} đ
                </td>
                <td class='text-center'>
                    <button type='button' class='btn btn-sm btn-outline-danger border-0' onclick='removeItem(\${idx})'>
                        <i class="bi bi-trash"></i> ✕
                    </button>
                </td>
            </tr>`;
        });
        document.getElementById("totalTxt").innerText = grandTotal.toLocaleString('vi-VN');
    }

    function removeItem(idx) {
        if(confirm("Xóa dòng này?")) {
            importItems.splice(idx, 1);
            if(importItems.length === 0) document.getElementById("providerId").disabled = false;
            renderTable();
        }
    }

    function handleCancel() {
        if(confirm("Dữ liệu đang nhập sẽ bị mất, bạn chắc chắn chứ?")) {
            location.reload();
        }
    }

    function submitImport() {
        if (importItems.length === 0) { 
            alert("Danh sách nhập đang trống!"); return; 
        }
        
        if (confirm("Xác nhận hoàn tất và nhập số lượng vào kho?")) {
            document.getElementById("finalMaNCC").value = document.getElementById("providerId").value;
            document.getElementById("importId").value = document.getElementById("displayMaPhieu").value;
            document.getElementById("importListData").value = JSON.stringify(importItems);
            document.getElementById("importForm").submit();
        }
    }
</script>
</body>
</html>