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
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bi-icons@1.11.3/font/bootstrap-icons.min.css">
    
    <style>
        .select2-container .select2-selection--single { height: 38px !important; }
        .card { border-radius: 12px; border: none; box-shadow: 0 0.125rem 0.25rem rgba(0, 0, 0, 0.075); }
        .table-cart { min-height: 350px; }
        .unit-badge { font-size: 0.75rem; padding: 2px 8px; border-radius: 10px; background: #e0f2f1; color: #00796b; }
        .total-label { font-size: 1.25rem; color: #d32f2f; font-weight: bold; }
    </style>
</head>
<body class="bg-light">

    <%@include file="../common/header.jspf" %>

    <div class="container mt-4 mb-5">
        <form action="${pageContext.request.contextPath}/admin/orders" method="POST">
            <div class="row g-3">
                <div class="col-md-8">
                    <div class="card p-3 mb-3">
                        <h6 class="fw-bold text-primary mb-3 text-uppercase">Bán thuốc tại quầy</h6>
                        
                        <div class="d-flex gap-2 mb-4 align-items-end">
                            <div class="flex-grow-1">
                                <label class="small fw-bold mb-1">Tìm kiếm thuốc</label>
                                <select id="selProduct" class="form-select" onchange="updateUnitHint()">
                                    <option value="">Chọn thuốc...</option>
                                    <c:forEach var="p" items="${productList}">
                                        <option value="${p.id}" 
                                                data-name="${p.name}" 
                                                data-minprice="${p.price / p.conversionRate}" 
                                                data-largeprice="${p.price}" 
                                                data-minunit="${p.baseUnit}"
                                                data-largeunit="${p.unit}"> 
                                            ${p.name} - [Giá: <fmt:formatNumber value="${p.price / p.conversionRate}" pattern="#,###"/>]
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div style="width: 120px;">
                                <label class="small fw-bold mb-1">Số lượng</label>
                                <div class="input-group">
                                    <input type="number" id="txtQty" class="form-control" value="1" min="1">
                                    <span class="input-group-text bg-white" id="lblMinUnit">dv</span>
                                </div>
                            </div>
                            <button type="button" class="btn btn-primary" onclick="addToCart()">Thêm</button>
                        </div>

                        <div class="table-responsive table-cart">
                            <table class="table table-hover align-middle" id="tblCart">
                                <thead class="table-light">
                                    <tr>
                                        <th>Tên thuốc / Đơn vị</th>
                                        <th class="text-center" style="width: 100px;">SL</th>
                                        <th class="text-end">Đơn giá</th>
                                        <th class="text-end">Thành tiền</th>
                                        <th class="text-center">Xóa</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card p-3">
                        <h6 class="fw-bold text-success mb-3 text-uppercase">Thông tin thanh toán</h6>
                        
                            <div class="mb-3">
                                <label class="small fw-bold">Số điện thoại khách</label>
                                <input type="text" name="sdtKH" id="txtPhone" class="form-control" 
                                       placeholder="Nhập SĐT..." oninput="findCustomerName()">
                            </div>

                            <div class="mb-3">
                                <label class="small fw-bold">Tên khách hàng</label>
                                <input type="text" name="tenKH" id="txtCustomerName" class="form-control" 
                                       placeholder="Khách lẻ" required>
                            </div>

                            <div id="promoBox" class="mb-3 d-none">
                                <div class="alert alert-success border-start border-4 border-success shadow-sm mb-0">
                                    <div class="d-flex align-items-center">
                                        <i class="bi bi-gift-fill text-danger fs-4 me-2"></i>
                                        <div>
                                            <small class="fw-bold text-success d-block">ƯU ĐÃI THÀNH VIÊN:</small>
                                            <span id="promoGiftText" class="fw-bold text-dark"></span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div class="mb-3">
                                <label class="small fw-bold text-muted">Nhân viên bán hàng</label>
                                <input type="text" class="form-control bg-light" 
                                       value="${sessionScope.account.fullName}" readonly tabindex="-1">
                            </div>

                        <hr>

                        <div class="mb-3">
                            <label class="small fw-bold">Mã Hóa Đơn)</label>
                            <input type="text" name="maHD" id="txtMaHD" class="form-control bg-light fw-bold text-primary" readonly>
                        </div>

                        <div class="mb-3">
                            <label class="small fw-bold">Phương thức thanh toán</label>
                            <select name="ptThanhToan" id="selPT" class="form-select" onchange="toggleQR()">
                                <option value="Cash">Tiền mặt</option>
                                <option value="Transfer">Chuyển khoản (VietQR)</option>
                            </select>
                        </div>

                        <div id="qrArea" class="mb-3 d-none text-center border p-2 bg-white rounded">
                            <img id="imgQR" src="" style="max-width: 100%;">
                            <p class="small text-muted mt-1 mb-0">Quét mã để trả tiền</p>
                        </div>

                        <div class="py-3 border-top mt-2 d-flex justify-content-between align-items-center">
                            <span class="fw-bold">TỔNG TIỀN:</span>
                            <span class="total-label" id="spTotal">0 VNĐ</span>
                        </div>

                        <input type="hidden" name="promoGiftInput" id="promoGiftInput">
                        <input type="hidden" name="cartData" id="cartData">
                        <input type="hidden" name="totalAmount" id="totalAmountHidden">

                        <button type="submit" class="btn btn-danger w-100 py-3 fw-bold shadow-sm" onclick="return validateOrder()">
                             XUẤT & IN HÓA ĐƠN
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
            generateMaHD(); // Tự động tạo mã ngay khi load trang
            renderCart();
        });

        // HÀM TẠO MÃ HÓA ĐƠN THEO THỜI GIAN THỰC
        function generateMaHD() {
            const now = new Date();
            const y = now.getFullYear().toString().slice(-2); // 26
            const m = (now.getMonth() + 1).toString().padStart(2, '0'); // 03
            const d = now.getDate().toString().padStart(2, '0'); // 07
            const h = now.getHours().toString().padStart(2, '0');
            const i = now.getMinutes().toString().padStart(2, '0');
            const s = now.getSeconds().toString().padStart(2, '0');
            
            // Kết quả ví dụ: HD260307043015
            const code = "HD" + y + m + d + h + i + s;
            document.getElementById('txtMaHD').value = code;
        }

        // Logic ml -> Đơn vị lớn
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

        // Lấy dữ liệu và ép kiểu chuẩn
        const minUnit = (option.getAttribute('data-minunit') || "").toLowerCase().trim();
        const largeUnit = option.getAttribute('data-largeunit');
        const minPrice = parseFloat(option.getAttribute('data-minprice')) || 0;
        const largePrice = parseFloat(option.getAttribute('data-largeprice')) || 0;
        const qty = parseInt(document.getElementById('txtQty').value) || 1;

        let finalPrice, finalUnit;

        // LOGIC CHUẨN: CHỈ ml THÌ LẤY GIÁ LỚN (CHAI/LỌ)
        // TẤT CẢ CÒN LẠI (GÓI, VIÊN, VỈ) LẤY GIÁ NHỎ (MINPRICE)
        if (minUnit === 'ml') {
            finalPrice = largePrice;
            finalUnit = largeUnit;
        } else {
            finalPrice = minPrice;
            finalUnit = minUnit;
        }

        // Làm tròn tiền ngay lập tức để xóa bỏ .333
        finalPrice = Math.round(finalPrice);

        // Kiểm tra xem thuốc đã có trong giỏ chưa
        const existing = cart.find(i => i.productId === option.value);
        if (existing) {
            existing.quantity += qty;
            existing.totalPrice = existing.quantity * existing.price;
        } else {
            cart.push({ 
                productId: option.value, 
                productName: option.getAttribute('data-name'), 
                unit: finalUnit, 
                quantity: qty, 
                price: finalPrice, 
                totalPrice: qty * finalPrice 
            });
        }

        renderCart(); // Gọi hàm render để cập nhật bảng và làm tròn tổng tiền

        // Reset lựa chọn
        $('#selProduct').val('').trigger('change');
        document.getElementById('txtQty').value = 1;
    }



    function renderCart() {
        let html = ''; 
        let total = 0;

        if (cart.length === 0) {
            document.querySelector('#tblCart tbody').innerHTML = '<tr><td colspan="5" class="text-center text-muted">Chưa có thuốc</td></tr>';
            document.getElementById('spTotal').innerText = "0 VNĐ";
            document.getElementById('totalAmountHidden').value = 0;
            return;
        }

        cart.forEach((item, index) => {
            // 1. Làm tròn số tiền về số nguyên (bỏ phần thập phân)
            let roundedPrice = Math.round(item.price);
            let roundedTotalPrice = Math.round(item.totalPrice);
            total += roundedTotalPrice;

            // 2. Định dạng hiển thị dấu phẩy (ví dụ: 51,000)
            let formattedPrice = roundedPrice.toLocaleString('vi-VN');
            let formattedTotalPrice = roundedTotalPrice.toLocaleString('vi-VN');

            // Chú ý: Dùng \${} để JSP không biên dịch nhầm
            html += `<tr>
                <td>
                    <div class="fw-bold">\${item.productName}</div>
                    <span class="unit-badge">\${item.unit}</span>
                </td>
                <td class="text-center">
                    <input type="number" class="form-control form-control-sm text-center" 
                           value="\${item.quantity}" onchange="updateQty(\${index}, this.value)">
                </td>
                <td class="text-end">\${formattedPrice}</td>
                <td class="text-end fw-bold text-primary">\${formattedTotalPrice}</td>
                <td class="text-center">
                    <button type="button" class="btn btn-sm text-danger" onclick="remove(\${index})">
                        <i class="bi bi-trash"></i> X
                    </button>
                </td>
            </tr>`;
        });

        // Cập nhật lên giao diện
        document.querySelector('#tblCart tbody').innerHTML = html;
        document.getElementById('spTotal').innerText = Math.round(total).toLocaleString('vi-VN') + " VNĐ";

        // Lưu dữ liệu vào input ẩn để gửi lên Servlet
        document.getElementById('cartData').value = JSON.stringify(cart);
        document.getElementById('totalAmountHidden').value = Math.round(total);

        toggleQR(); // Cập nhật lại mã QR theo số tiền mới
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
                const method = document.getElementById('selPT').value;
                const total = document.getElementById('totalAmountHidden').value;
                const area = document.getElementById('qrArea');
                if (method === "Transfer" && total > 0) {
                    area.classList.remove('d-none');
                    document.getElementById('imgQR').src = `https://img.vietqr.io/image/MB-080120043636-compact2.png?amount=\${total}&addInfo=Thanh toan đơn hàng&accountName=DAO HONG NHUNG`;
                } else { area.classList.add('d-none'); }
            }

    

    function findCustomerName() {
        var phone = $("#txtPhone").val(); 

        // Chỉ bắt đầu tìm kiếm khi nhập đủ từ 10 số trở lên
        if (phone.length >= 10) {
            $.ajax({
                url: "${pageContext.request.contextPath}/admin/orders",
                type: "GET",
                data: { 
                    action: "getCustomerInfo", 
                    phone: phone 
                },
                dataType: "json",
                success: function(data) {
                    console.log("Dữ liệu khách hàng nhận được:", data); // Kiểm tra dữ liệu tại tab Console

                    if (data && data.custName !== "") {
                        // 1. Gán tên vào ô Họ Tên
                        $("#txtCustomerName").val(data.custName);

                        // 2. Xử lý phần Quà tặng khuyến mãi
                        // Kiểm tra nếu có quà tặng và quà tặng không phải chuỗi rỗng
                        if (data.gift && data.gift.trim() !== "") {
                            $("#promoGiftText").text(data.gift); // Hiển thị tên quà lên giao diện
                            $("#promoBox").removeClass("d-none"); // Hiện hộp quà màu xanh

                            // Quan trọng: Gán quà vào input ẩn để khi Submit form sẽ lưu vào Database
                            $("#promoGiftInput").val(data.gift); 

                            console.log("Đã tìm thấy quà tặng: " + data.gift);
                        } else {
                            // Khách hàng tồn tại nhưng chưa đủ điều kiện nhận quà
                            $("#promoBox").addClass("d-none");
                            $("#promoGiftInput").val(""); 
                            console.log("Khách hàng này chưa có quà tặng.");
                        }
                    } else {
                        // Nếu không tìm thấy khách (khách mới hoàn toàn)
                        $("#txtCustomerName").val("");
                        $("#promoBox").addClass("d-none");
                        $("#promoGiftInput").val("");
                        console.log("Không tìm thấy thông tin khách hàng này.");
                    }
                },
                error: function(xhr, status, error) {
                    console.error("Lỗi AJAX tra cứu khách hàng:", error);
                }
            });
        } else {
            // Nếu xóa bớt số điện thoại hoặc chưa nhập đủ
            $("#promoBox").addClass("d-none");
            $("#promoGiftInput").val("");
        }
    }

        function validateOrder() {
            if (cart.length === 0) { alert("Giỏ hàng trống!"); return false; }
            return true;
        }
    </script>
</body>
</html>