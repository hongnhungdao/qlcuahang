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
                            <div class="alert promo-alert m-0">
                                <div class="fw-bold text-success mb-2"><i class="bi bi-gift-fill text-danger me-2"></i>CHỌN ƯU ĐÃI ĐỦ ĐIỀU KIỆN:</div>
                                <select id="promoSelect" class="form-select border-success fw-bold" onchange="selectGift()">
                                    <option value="">-- Chọn chương trình (nếu có) --</option>
                                </select>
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
                            <span class="total-label text-end" id="spTotal">0 VNĐ</span>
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
    let currentPromos = []; // MỚI: Biến lưu danh sách KM lấy từ Server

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
        let subtotal = 0; // Tính tổng tiền gốc
        const formatter = new Intl.NumberFormat('vi-VN');

        cart.forEach((item, idx) => {
            subtotal += item.totalPrice;

            html += `
                <tr>
                    <td>
                        <div class="fw-bold">\${item.productName}</div>
                        <span class="unit-badge">\${item.unit}</span>
                    </td>
                    <td class="text-center">
                        <input type="number" class="form-control form-control-sm text-center mx-auto" 
                            style="width: 60px" value="\${item.quantity}" 
                            onfocus="this.select()"
                            onkeydown="if(event.key === 'Enter') { this.blur(); }"
                            onchange="updateQty(\${idx}, this.value)">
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
        $('#cartData').val(JSON.stringify(cart)); // Cập nhật giỏ hàng gửi lên
        
        // MỚI: Mỗi khi giỏ hàng thay đổi (thêm/xóa/sửa lượng), kiểm tra lại ĐK Khuyến mãi
        checkPromoConditions(subtotal); 
    }

    function remove(idx) { cart.splice(idx, 1); renderCart(); }

    function updateQty(idx, newQty) {
        let qty = parseInt(newQty) || 1;
        if (qty < 1) qty = 1;
        cart[idx].quantity = qty;
        cart[idx].totalPrice = cart[idx].quantity * cart[idx].price;
        renderCart();
    }

    // MỚI: Gọi AJAX lấy thông tin khách và danh sách KM
    function findCustomerName() {
        const phone = $("#customerPhone").val().trim();
        if (phone.length === 10) {
            $.get("${pageContext.request.contextPath}/admin/orders", 
                { action: "getCustomerInfo", phone: phone }, 
                function(data) {
                    if (data && data.custName) {
                        $("#customerName").val(data.custName);
                        currentPromos = data.promos || []; // Hứng danh sách
                        checkPromoConditions(); // Lọc dựa trên tổng tiền giỏ hàng
                    }
                }, "json");
        } else {
            currentPromos = []; // Xóa danh sách nếu chưa đủ số ĐT
            checkPromoConditions();
        }
    }

    // MỚI: Hàm kiểm tra xem đơn hàng đủ điều kiện KM nào
    function checkPromoConditions(currentSubtotal) {
        if (typeof currentSubtotal === 'undefined') {
            currentSubtotal = 0;
            cart.forEach(item => currentSubtotal += item.totalPrice);
        }
        
        let select = $("#promoSelect");
        let currentSelected = select.val(); // Lưu lại lựa chọn hiện tại
        
        select.html('<option value="">-- Chọn ưu đãi --</option>');
        let found = false;
        let stillValid = false;

        currentPromos.forEach(p => {
            // So sánh tổng tiền đơn với điều kiện của chương trình
            if (currentSubtotal >= p.minAmount) {
                let option = document.createElement('option');
                option.value = p.giftDescription;
                option.setAttribute('data-percent', p.discountPercent);
                option.text = p.promoName + " (" + p.giftDescription + ")";
                select.append(option);
                found = true;
                if (p.giftDescription === currentSelected) stillValid = true;
            }
        });

        if (found) {
            $("#promoBox").removeClass("d-none");
            // Khôi phục lựa chọn cũ nếu nó vẫn đủ điều kiện
            if (stillValid) select.val(currentSelected); 
            else select.val('');
        } else {
            $("#promoBox").addClass("d-none");
            select.val('');
        }
        
        selectGift(currentSubtotal); // Tiến hành áp dụng giảm giá & cập nhật UI
    }

    // MỚI: Hàm xử lý khi chọn KM
    function selectGift(currentSubtotal) {
        if (typeof currentSubtotal === 'undefined') {
            currentSubtotal = 0;
            cart.forEach(item => currentSubtotal += item.totalPrice);
        }
        
        let selectedOption = $("#promoSelect option:selected");
        let gift = selectedOption.val();
        let percent = parseInt(selectedOption.attr("data-percent")) || 0;
        
        // 1. Lưu Quà tặng
        $("#promoGiftInput").val(gift || "");
        
        // 2. Tính tiền Giảm giá (%)
        let finalTotal = currentSubtotal;
        if (percent > 0) {
            finalTotal = currentSubtotal - (currentSubtotal * percent / 100);
        }
        
        // 3. Hiển thị UI
        const formatter = new Intl.NumberFormat('vi-VN');
        let displayHtml = formatter.format(finalTotal) + " VNĐ";
        if (percent > 0) {
            displayHtml += `<br><small class="text-success" style="font-size: 1.1rem; font-weight: 600;">(Đã giảm \${percent}%)</small>`;
        }

        $('#spTotal').html(displayHtml);
        $('#totalAmount').val(finalTotal); // Gửi tổng tiền cuối cùng về DB
        
        toggleQR(); // Cập nhật lại mã VietQR với số tiền đã giảm
    }

    function toggleQR() {
        const total = $('#totalAmount').val(); // Hàm này giờ lấy số tiền ĐÃ GIẢM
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