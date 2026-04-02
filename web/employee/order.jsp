<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Lập Hóa Đơn - Nhà thuốc Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/select2@4.1.0-rc.0/dist/css/select2.min.css" rel="stylesheet" />
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    
    <style>
        :root { --primary-color: #0d6efd; --success-color: #198754; }
        .select2-container .select2-selection--single { height: 38px !important; border-radius: 8px; border: 1px solid #dee2e6; }
        .card { border-radius: 15px; border: none; box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
        .unit-badge { font-size: 0.7rem; padding: 3px 10px; border-radius: 20px; background: #e7f1ff; color: #0d6efd; font-weight: 600; text-transform: uppercase; }
        .total-label { font-size: 1.8rem; color: #dc3545; font-weight: 800; }
        .promo-alert { border: 2px dashed #198754; background-color: #f0fff4; }
        
        /* Hạ thấp lớp hiển thị của cột thanh toán để menu Header hiện lên trên */
    .sticky-top {
        z-index: 1010 !important; /* Thấp hơn z-index của Navbar Bootstrap (thường là 1030) */
    }

    /* Đảm bảo Menu chính và các Dropdown luôn nằm trên cùng */
    header, .navbar, .dropdown-menu {
        z-index: 1050 !important;
    }

    /* Fix lỗi ô Select2 thuốc cũng bị đè (nếu có) */
    .select2-container {
        z-index: 1040 !important;
    }
    </style>
</head>
<body class="bg-light">

    <%@include file="../common/header.jspf" %>

    <div class="container mt-4 mb-5">
        <form action="${pageContext.request.contextPath}/admin/orders" method="POST" id="orderForm">
            <div class="row g-4">
                <div class="col-lg-8">
                    <div class="card p-4 mb-3">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h5 class="fw-bold text-primary m-0"><i class="bi bi-cart4 me-2"></i>BÁN THUỐC TẠI QUẦY</h5>
                        </div>
                        
                        <div class="row g-2 mb-4">
                            <div class="col-md-7">
                                <label class="small fw-bold mb-1">Tìm kiếm thuốc</label>
                                <select id="selProduct" class="form-select" onchange="updateUnitHint()">
                                    <option value="">Gõ tên hoặc chọn thuốc...</option>
                                    <c:forEach var="b" items="${batchList}">
                                        <%-- Sửa lại: Thêm điều kiện kiểm tra 'ống' (dùng toLowerCase để chính xác) --%>
                                        <c:set var="baseUnitLower" value="${b.baseUnit.toLowerCase()}" />
                                        <c:set var="isLargeUnit" value="${baseUnitLower == 'ml' || baseUnitLower == 'ống'}" />

                                        <%-- Nếu là ml hoặc ống -> Lấy giá lớn và đơn vị lớn. Ngược lại lấy đơn vị cơ bản --%>
                                        <c:set var="displayPrice" value="${isLargeUnit ? b.largePrice : b.salePrice}" />
                                        <c:set var="displayUnit" value="${isLargeUnit ? b.unit : b.baseUnit}" />

                                        <option value="${b.productId}" 
                                                data-batch="${b.batchId}" 
                                                data-name="${b.productName}" 
                                                data-price="<fmt:formatNumber value='${displayPrice}' groupingUsed='false' minFractionDigits='0' maxFractionDigits='0' />"
                                                data-unit="${displayUnit}">
                                            ${b.productName} - Lô: ${b.batchId} - 
                                            Giá: <fmt:formatNumber value="${displayPrice}" pattern="#,###"/>/${displayUnit}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-md-3">
                                <label class="small fw-bold mb-1">Số lượng</label>
                                <div class="input-group">
                                    <input type="number" id="txtQty" class="form-control" value="1" min="1">
                                    <span class="input-group-text bg-white small" id="lblMinUnit">dv</span>
                                </div>
                            </div>
                            <div class="col-md-2 d-flex align-items-end">
                                <button type="button" class="btn btn-primary w-100" onclick="addToCart()">THÊM</button>
                            </div>
                        </div>

                        <div class="table-responsive" style="min-height: 350px;">
                            <table class="table table-hover align-middle" id="tblCart">
                                <thead class="table-light">
                                    <tr>
                                        <th>Sản phẩm / Đơn vị</th>
                                        <th class="text-center" style="width: 100px;">Số lượng</th>
                                        <th class="text-end">Đơn giá</th>
                                        <th class="text-end">Thành tiền</th>
                                        <th class="text-center">Thao tác</th>
                                    </tr>
                                </thead>
                                <tbody></tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <div class="col-lg-4">
                    <div class="card p-4 sticky-top" style="top: 80px; z-index: 1000;">
                        <h5 class="fw-bold text-success mb-4"><i class="bi bi-cash-stack me-2"></i>THANH TOÁN</h5>
                        
                        <div class="mb-3">
                            <label class="small fw-bold text-muted">Số điện thoại khách</label>
                            <input type="text" name="customerPhone" id="customerPhone" class="form-control" 
                                   placeholder="Nhập SĐT để tìm..." oninput="findCustomerName()">
                        </div>

                        <div class="mb-3">
                            <label class="small fw-bold text-muted">Tên khách hàng</label>
                            <input type="text" name="customerName" id="customerName" class="form-control fw-bold" placeholder="Khách lẻ" required>
                        </div>

                        <div id="promoBox" class="mb-3 d-none">
                            <div class="alert promo-alert d-flex align-items-center m-0">
                                <i class="bi bi-gift-fill text-danger fs-3 me-3"></i>
                                <div>
                                    <small class="fw-bold text-success d-block">CHƯƠNG TRÌNH ƯU ĐÃI:</small>
                                    <span id="promoGiftText" class="fw-bold text-dark small"></span>
                                </div>
                            </div>
                            <input type="hidden" name="promoGiftInput" id="promoGiftInput">
                        </div>

                        <div class="mb-3">
                            <label class="small fw-bold text-muted">Phương thức</label>
                            <select name="paymentMethod" id="paymentMethod" class="form-select" onchange="toggleQR()">
                                <option value="Cash">💵 Tiền mặt</option>
                                <option value="Transfer">💳 Chuyển khoản (VietQR)</option>
                            </select>
                        </div>

                        <div id="qrArea" class="mb-3 d-none text-center p-2 border rounded bg-white">
                            <img id="imgQR" src="" style="max-width: 100%;">
                        </div>

                        <div class="d-flex justify-content-between align-items-center mb-4 p-3 bg-light rounded shadow-sm">
                            <span class="fw-bold">TỔNG CỘNG:</span>
                            <span class="total-label" id="spTotal">0 VNĐ</span>
                        </div>

                        <input type="hidden" name="invoiceId" id="invoiceId">
                        <input type="hidden" name="cartData" id="cartData">
                        <input type="hidden" name="totalAmount" id="totalAmount">

                        <button type="submit" class="btn btn-danger w-100 py-3 fw-bold shadow-lg" onclick="return validateOrder()">
                            <i class="bi bi-printer me-2"></i>XUẤT & IN HÓA ĐƠN
                        </button>
                    </div>
                </div>
            </div>
        </form>
    </div>

    <%@include file="../common/footer.jspf" %>

    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/select2@4.1.0-rc.0/dist/js/select2.min.js"></script>



<script>
    let cart = [];

    $(document).ready(function() {
        $('#selProduct').select2();
        document.getElementById('invoiceId').value = "INV" + Date.now().toString().slice(-6);
    });

    function updateUnitHint() {
        const opt = $('#selProduct').find(':selected');
        document.getElementById('lblMinUnit').innerText = opt.data('unit') || "đv";
    }

    function addToCart() {
        const opt = $('#selProduct').find(':selected');
        if (!opt.val()) return alert("Vui lòng chọn thuốc!");

        const price = parseInt(opt.attr('data-price')) || 0;
        const qty = parseInt(document.getElementById('txtQty').value) || 1;
        const batchId = opt.data('batch');
        const name = opt.data('name');
        const unit = opt.data('unit');

        // Tìm trùng: kiểm tra cả mã thuốc và mã lô
        const itemIndex = cart.findIndex(i => i.batchId === batchId && i.productId === opt.val());
        
        if (itemIndex > -1) {
            cart[itemIndex].quantity += qty;
            cart[itemIndex].totalPrice = cart[itemIndex].quantity * cart[itemIndex].price;
        } else {
            cart.push({
                productId: opt.val(),      
                productName: name,
                batchId: batchId,
                unit: unit,
                quantity: qty,
                price: price,
                totalPrice: qty * price
            });
        }
        renderCart();
        $('#selProduct').val('').trigger('change');
        document.getElementById('txtQty').value = 1;
    }

function renderCart() {
    let html = '';
    let total = 0;
    const formatter = new Intl.NumberFormat('vi-VN');

    cart.forEach((item, idx) => {
        total += item.totalPrice;

        html += `
            <tr>
                <td>
                    <div class="fw-bold">\${item.productName}</div>
                    <span class="unit-badge">\${item.unit}</span>
                </td>
                <td class="text-center">
                    <input type="number" class="form-control form-control-sm text-center mx-auto" 
                           style="width: 60px" value="\${item.quantity}" 
                           oninput="updateQty(\${idx}, this.value)">
                </td>
                <td class="text-end">\${formatter.format(item.price)}</td>
                <td class="text-end fw-bold text-primary">\${formatter.format(item.totalPrice)}</td>
                <td class="text-center">
                    <button type="button" class="btn btn-sm text-danger" onclick="remove(\${idx})">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            </tr>`;
    });

    if (cart.length === 0) {
        html = '<tr><td colspan="5" class="text-center py-4 text-muted">Giỏ hàng trống</td></tr>';
    }

    $('#tblCart tbody').html(html);
    $('#spTotal').text(formatter.format(total) + " VNĐ");
    $('#totalAmount').val(total);
    $('#cartData').val(JSON.stringify(cart)); // Đây là dữ liệu gửi về Servlet
}



    function remove(idx) { cart.splice(idx, 1); renderCart(); }

    function updateQty(idx, newQty) {
        let qty = parseInt(newQty) || 1;
        if (qty < 1) qty = 1;
        cart[idx].quantity = qty;
        cart[idx].totalPrice = cart[idx].quantity * cart[idx].price;
        renderCart();
    }

    function findCustomerName() {
        const phone = $("#customerPhone").val().trim();
        if (phone.length === 10) {
            $.get("${pageContext.request.contextPath}/admin/orders", 
                { action: "getCustomerInfo", phone: phone }, 
                function(data) {
                    if (data && data.custName) {
                        $("#customerName").val(data.custName);
                        if (data.gift) {
                            $("#promoGiftText").text(data.gift);
                            $("#promoBox").removeClass("d-none");
                            $("#promoGiftInput").val(data.gift);
                        } else {
                            $("#promoBox").addClass("d-none");
                            $("#promoGiftInput").val("");
                        }
                    }
                }, "json");
        } else {
            $("#promoBox").addClass("d-none");
        }
    }

    function toggleQR() {
        const total = $('#totalAmount').val();
        if ($('#paymentMethod').val() === "Transfer" && total > 0) {
            $('#qrArea').removeClass('d-none');
            $('#imgQR').attr('src', `https://img.vietqr.io/image/MB-080120043636-compact2.png?amount=\${total}&addInfo=TT_HoaDon`);
        } else {
            $('#qrArea').addClass('d-none');
        }
    }

    function validateOrder() {
        if (cart.length === 0) {
            alert("Giỏ hàng trống!");
            return false;
        }
        return confirm("Xác nhận in hóa đơn?");
    }
</script>


</body>
</html>