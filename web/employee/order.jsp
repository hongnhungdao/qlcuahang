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
        .select2-container .select2-selection--single { height: 38px !important; border-radius: 8px; }
        .card { border-radius: 15px; border: none; box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
        .table-cart { min-height: 400px; }
        .unit-badge { font-size: 0.7rem; padding: 3px 10px; border-radius: 20px; background: #e7f1ff; color: #0d6efd; font-weight: 600; text-transform: uppercase; }
        .total-label { font-size: 1.5rem; color: #dc3545; font-weight: 800; }
        .btn-add { transition: all 0.3s; }
        .btn-add:hover { transform: scale(1.05); }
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
                            <span class="badge bg-secondary" id="itemCount">0 mặt hàng</span>
                        </div>
                        
                        <div class="row g-2 mb-4">
                            <div class="col-md-7">
                                <label class="small fw-bold mb-1">Tìm kiếm thuốc</label>
                                <select id="selProduct" class="form-select" onchange="updateUnitHint()">
                                    <option value="">Gõ tên thuốc để tìm...</option>
                                    <c:forEach var="p" items="${productList}">
                                        <option value="${p.id}" 
                                                data-name="${p.name}" 
                                                data-minprice="${p.price / p.conversionRate}" 
                                                data-largeprice="${p.price}" 
                                                data-minunit="${p.baseUnit}"
                                                data-largeunit="${p.unit}"> 
                                            ${p.name} - [${p.unit}: <fmt:formatNumber value="${p.price}" pattern="#,###"/>]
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
                                <button type="button" class="btn btn-primary w-100 btn-add" onclick="addToCart()">
                                    <i class="bi bi-plus-lg"></i>
                                </button>
                            </div>
                        </div>

                        <div class="table-responsive table-cart">
                            <table class="table table-hover align-middle" id="tblCart">
                                <thead class="table-light">
                                    <tr>
                                        <th>Sản phẩm / Đơn vị</th>
                                        <th class="text-center" style="width: 120px;">Số lượng</th>
                                        <th class="text-end">Đơn giá</th>
                                        <th class="text-end">Thành tiền</th>
                                        <th class="text-center">#</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <div class="col-lg-4">
                    <div class="card p-4 sticky-top" style="top: 20px; z-index: 100;">
                        <h5 class="fw-bold text-success mb-4"><i class="bi bi-cash-stack me-2"></i>THANH TOÁN</h5>
                        
                        <div class="mb-3">
                            <label class="small fw-bold text-muted">Số điện thoại khách</label>
                            <div class="input-group">
                                <span class="input-group-text"><i class="bi bi-telephone"></i></span>
                                <input type="text" name="customerPhone" id="customerPhone" class="form-control" 
                                       placeholder="Tra cứu thành viên..." oninput="findCustomerName()">
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="small fw-bold text-muted">Tên khách hàng</label>
                            <input type="text" name="customerName" id="customerName" class="form-control fw-bold" 
                                   placeholder="Khách lẻ" required>
                        </div>

                        <div id="promoBox" class="mb-3 d-none animate__animated animate__fadeIn">
                            <div class="alert alert-success border-0 shadow-sm mb-0 d-flex align-items-center">
                                <i class="bi bi-gift-fill text-danger fs-3 me-3"></i>
                                <div>
                                    <small class="fw-bold text-success d-block uppercase">Quà tặng hạng thẻ:</small>
                                    <span id="promoGiftText" class="fw-bold text-dark"></span>
                                </div>
                            </div>
                        </div>

                        <div class="row g-2 mb-3">
                            <div class="col-6">
                                <label class="small fw-bold text-muted">Mã Hóa Đơn</label>
                                <input type="text" name="invoiceId" id="invoiceId" class="form-control form-control-sm bg-light fw-bold text-primary" readonly>
                            </div>
                            <div class="col-6">
                                <label class="small fw-bold text-muted">Nhân viên</label>
                                <input type="text" class="form-control form-control-sm bg-light" value="${sessionScope.account.fullName}" readonly>
                            </div>
                        </div>

                        <div class="mb-4">
                            <label class="small fw-bold text-muted">Phương thức</label>
                            <select name="paymentMethod" id="paymentMethod" class="form-select" onchange="toggleQR()">
                                <option value="Cash">💵 Tiền mặt</option>
                                <option value="Transfer">💳 Chuyển khoản (VietQR)</option>
                            </select>
                        </div>

                        <div id="qrArea" class="mb-4 d-none text-center animate__animated animate__zoomIn">
                            <div class="p-3 bg-white border rounded-3 shadow-sm">
                                <img id="imgQR" src="" style="max-width: 100%; height: auto;">
                                <p class="small text-primary fw-bold mt-2 mb-0">Quét để thanh toán</p>
                            </div>
                        </div>

                        <div class="d-flex justify-content-between align-items-center mb-4 p-2 bg-light rounded">
                            <span class="fw-bold">TỔNG CỘNG:</span>
                            <span class="total-label" id="spTotal">0 VNĐ</span>
                        </div>

                        <input type="hidden" name="promoGiftInput" id="promoGiftInput">
                        <input type="hidden" name="cartData" id="cartData">
                        <input type="hidden" name="totalAmount" id="totalAmount">

                        <button type="submit" class="btn btn-danger w-100 py-3 fw-bold fs-5 shadow" onclick="return validateOrder()">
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
            generateInvoiceId();
            renderCart();
        });

        function generateInvoiceId() {
            const now = new Date();
            const format = (n) => n.toString().padStart(2, '0');
            const code = "INV" + now.getFullYear().toString().slice(-2) + 
                         format(now.getMonth() + 1) + format(now.getDate()) + 
                         format(now.getHours()) + format(now.getMinutes()) + format(now.getSeconds());
            document.getElementById('invoiceId').value = code;
        }

        function updateUnitHint() {
            const select = document.getElementById('selProduct');
            const option = select.options[select.selectedIndex];
            if (option.value) {
                const minUnit = option.getAttribute('data-minunit');
                const largeUnit = option.getAttribute('data-largeunit');
                document.getElementById('lblMinUnit').innerText = (minUnit.toLowerCase() === 'ml') ? largeUnit : minUnit;
            }
        }

        function addToCart() {
            const select = document.getElementById('selProduct');
            const option = select.options[select.selectedIndex];
            if (!option.value) return;

            const minUnit = (option.getAttribute('data-minunit') || "").toLowerCase().trim();
            const largeUnit = option.getAttribute('data-largeunit');
            const minPrice = parseFloat(option.getAttribute('data-minprice')) || 0;
            const largePrice = parseFloat(option.getAttribute('data-largeprice')) || 0;
            const qty = parseInt(document.getElementById('txtQty').value) || 1;

            let finalPrice = (minUnit === 'ml') ? largePrice : minPrice;
            let finalUnit = (minUnit === 'ml') ? largeUnit : minUnit;
            finalPrice = Math.round(finalPrice);

            const existing = cart.find(i => i.id === option.value);
            if (existing) {
                existing.quantity += qty;
                existing.totalPrice = existing.quantity * existing.price;
            } else {
                cart.push({ 
                    id: option.value, 
                    name: option.getAttribute('data-name'), 
                    unit: finalUnit, 
                    quantity: qty, 
                    price: finalPrice, 
                    totalPrice: qty * finalPrice 
                });
            }

            renderCart();
            $('#selProduct').val('').trigger('change');
            document.getElementById('txtQty').value = 1;
        }

        function renderCart() {
            let html = ''; 
            let total = 0;

            if (cart.length === 0) {
                document.querySelector('#tblCart tbody').innerHTML = '<tr><td colspan="5" class="text-center py-5 text-muted">Giỏ hàng đang trống</td></tr>';
                document.getElementById('spTotal').innerText = "0 VNĐ";
                document.getElementById('totalAmount').value = 0;
                document.getElementById('itemCount').innerText = "0 mặt hàng";
                return;
            }

            cart.forEach((item, index) => {
                total += item.totalPrice;
                html += `
                    <tr>
                        <td>
                            <div class="fw-bold">\${item.name}</div>
                            <span class="unit-badge">\${item.unit}</span>
                        </td>
                        <td class="text-center">
                            <input type="number" class="form-control form-control-sm text-center mx-auto" style="width:70px"
                                   value="\${item.quantity}" onchange="updateQty(\${index}, this.value)">
                        </td>
                        <td class="text-end">\${Math.round(item.price).toLocaleString('vi-VN')}</td>
                        <td class="text-end fw-bold text-primary">\${Math.round(item.totalPrice).toLocaleString('vi-VN')}</td>
                        <td class="text-center">
                            <button type="button" class="btn btn-sm btn-outline-danger border-0" onclick="remove(\${index})">
                                <i class="bi bi-trash3"></i>
                            </button>
                        </td>
                    </tr>`;
            });

            document.querySelector('#tblCart tbody').innerHTML = html;
            document.getElementById('spTotal').innerText = Math.round(total).toLocaleString('vi-VN') + " VNĐ";
            document.getElementById('totalAmount').value = Math.round(total);
            document.getElementById('cartData').value = JSON.stringify(cart);
            document.getElementById('itemCount').innerText = cart.length + " mặt hàng";
            toggleQR();
        }

        function updateQty(idx, val) {
            if (val > 0) {
                cart[idx].quantity = parseInt(val);
                cart[idx].totalPrice = cart[idx].quantity * cart[idx].price;
                renderCart();
            }
        }

        function remove(idx) { cart.splice(idx, 1); renderCart(); }

        function toggleQR() {
            const method = document.getElementById('paymentMethod').value;
            const total = document.getElementById('totalAmount').value;
            const area = document.getElementById('qrArea');
            if (method === "Transfer" && total > 0) {
                area.classList.remove('d-none');
                document.getElementById('imgQR').src = `https://img.vietqr.io/image/MB-080120043636-compact2.png?amount=\${total}&addInfo=Thanh toan \${document.getElementById('invoiceId').value}&accountName=DAO HONG NHUNG`;
            } else { area.classList.add('d-none'); }
        }

        let typingTimer;
        function findCustomerName() {
            clearTimeout(typingTimer);
            typingTimer = setTimeout(function() {
                const phone = $("#customerPhone").val().trim();
                if (phone.length >= 10) {
                    $.ajax({
                        url: "${pageContext.request.contextPath}/admin/orders",
                        type: "GET",
                        data: { action: "getCustomerInfo", phone: phone },
                        dataType: "json",
                        success: function(data) {
                            if (data && data.custName) {
                                $("#customerName").val(data.custName);
                                if (data.gift && data.gift.trim() !== "") {
                                    $("#promoGiftText").text(data.gift);
                                    $("#promoBox").removeClass("d-none");
                                    $("#promoGiftInput").val(data.gift);
                                } else {
                                    $("#promoBox").addClass("d-none");
                                    $("#promoGiftInput").val("");
                                }
                            }
                        }
                    });
                }
            }, 500);
        }

        function validateOrder() {
            if (cart.length === 0) { alert("Vui lòng chọn ít nhất 1 loại thuốc!"); return false; }
            if (!$("#customerName").val()) { alert("Vui lòng nhập tên khách hàng!"); return false; }
            return confirm("Xác nhận xuất hóa đơn và trừ kho?");
        }
    </script>
</body>
</html>