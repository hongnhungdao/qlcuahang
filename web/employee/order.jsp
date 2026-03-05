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
        .select2-container .select2-selection--single { height: 38px !important; line-height: 38px !important; }
        #qrArea { border: 2px dashed #33cccc; background: #f0fdfa; padding: 15px; border-radius: 8px; }
        .bg-autofill { background-color: #e8f0fe !important; border-color: #33cccc !important; }
        .table-cart { min-height: 300px; }
        .card { border-radius: 12px; border: none; }
        .unit-badge { font-size: 0.8rem; padding: 3px 10px; border-radius: 20px; background: #e0f7fa; color: #006064; font-weight: 600; }
        .total-label { font-size: 1.2rem; color: #d32f2f; font-weight: bold; }
    </style>
</head>
<body class="bg-light">

    <%@include file="../common/header.jspf" %>

    <div class="container mt-4 mb-5">
        <form action="${pageContext.request.contextPath}/admin/orders" method="POST" id="orderForm">
            <div class="row g-3">
                <div class="col-md-8">
                    <div class="card shadow-sm p-3 mb-3">
                        <h6 class="fw-bold text-primary mb-3 text-uppercase">
                            <i class="bi bi-cart-plus"></i> Lập hóa đơn bán lẻ
                        </h6>
                        
                        <div class="d-flex gap-2 mb-4 align-items-end">
                            <div class="flex-grow-1">
                                <label class="small fw-bold mb-1">Tìm thuốc (Hiển thị đơn vị nhỏ nhất)</label>
                                <select id="selProduct" class="form-select" onchange="updateUnitHint()">
                                    <option value="">Chọn thuốc cần bán...</option>
                                    <c:forEach var="p" items="${productList}">
                                        <%-- 
                                            Tính toán giá lẻ ngay tại option: 
                                            Giá lẻ = Giá niêm yết / Tỷ lệ quy đổi
                                        --%>
                                        <option value="${p.id}" 
                                                data-name="${p.name}" 
                                                data-minprice="${p.price / p.conversionRate}" 
                                                data-minunit="${p.baseUnit}">
                                            ${p.name} - [Đơn vị lẻ: ${p.baseUnit}] - [Giá: <fmt:formatNumber value="${p.price / p.conversionRate}" pattern="#,###"/>]
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div style="width: 140px;">
                                <label class="small fw-bold mb-1">Số lượng lẻ</label>
                                <div class="input-group">
                                    <input type="number" id="txtQty" class="form-control" value="1" min="1">
                                    <span class="input-group-text bg-white" id="lblMinUnit">dv</span>
                                </div>
                            </div>
                            <button type="button" class="btn btn-primary px-4" style="height: 38px;" onclick="addToCart()">
                                <i class="bi bi-plus-lg"></i> Thêm
                            </button>
                        </div>

                        <div class="table-responsive table-cart">
                            <table class="table table-hover align-middle" id="tblCart">
                                <thead class="table-light text-center">
                                    <tr>
                                        <th class="text-start">Tên thuốc / Đơn vị lẻ</th>
                                        <th style="width: 15%">Số lượng</th>
                                        <th style="width: 20%">Đơn giá lẻ</th>
                                        <th style="width: 20%">Thành tiền</th>
                                        <th style="width: 10%">Xóa</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card shadow-sm p-3">
                        <h6 class="fw-bold text-success mb-3 text-uppercase">
                            <i class="bi bi-receipt"></i> Thông tin thanh toán
                        </h6>
                        
                        <div class="mb-3">
                            <label class="small fw-bold">Số điện thoại khách hàng</label>
                            <input type="text" name="sdtKH" id="txtPhone" class="form-control" 
                                   placeholder="0xxx xxx xxx" oninput="findCustomerName()">
                        </div>

                        <div class="mb-3">
                            <label class="small fw-bold">Tên khách hàng</label>
                            <input type="text" name="tenKH" id="txtCustomerName" class="form-control" 
                                   placeholder="Khách vãng lai" required>
                        </div>

                        <div class="mb-3">
                            <label class="small fw-bold">Mã Hóa Đơn</label>
                            <input type="text" name="maHD" id="txtMaHD" class="form-control bg-light" readonly>
                        </div>

                        <div class="mb-3">
                            <label class="small fw-bold">Phương thức thanh toán</label>
                            <select name="ptThanhToan" id="selPT" class="form-select" onchange="toggleQR()">
                                <option value="Cash">Tiền mặt</option>
                                <option value="Transfer">Chuyển khoản (QR)</option>
                            </select>
                        </div>

                        <div id="qrArea" class="mb-3 d-none text-center">
                            <img id="imgQR" src="" style="max-width: 100%; border-radius: 8px; border: 1px solid #ddd;">
                            <p class="small text-muted mt-2 mb-0">Quét mã QR để thanh toán</p>
                        </div>

                        <div class="py-3 border-top mt-2">
                            <div class="d-flex justify-content-between align-items-center mb-1">
                                <span class="fw-bold">Tổng tiền:</span>
                                <span class="total-label" id="spTotal">0 VNĐ</span>
                            </div>
                        </div>

                        <input type="hidden" name="cartData" id="cartData">
                        <input type="hidden" name="totalAmount" id="totalAmountHidden">

                        <button type="submit" class="btn btn-danger w-100 py-3 fw-bold shadow-sm">
                            <i class="bi bi-printer"></i> XUẤT & IN HÓA ĐƠN
                        </button>
                    </div>
                </div>
            </div>
        </form>
    </div>

    <%@include file="../common/footer.jspf" %>

    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/select2@4.1.0-rc.0/dist/js/select2.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

    <script>
        let cart = [];

        $(document).ready(function() {
            $('#selProduct').select2();
            generateMaHD();
        });

        // Tự động tạo mã hóa đơn dựa trên thời gian thực
        function generateMaHD() {
            const now = new Date();
            const y = now.getFullYear().toString().slice(-2);
            const m = (now.getMonth() + 1).toString().padStart(2, '0');
            const d = now.getDate().toString().padStart(2, '0');
            const h = now.getHours().toString().padStart(2, '0');
            const i = now.getMinutes().toString().padStart(2, '0');
            const s = now.getSeconds().toString().padStart(2, '0');
            document.getElementById('txtMaHD').value = "HD" + y + m + d + h + i + s;
        }

        // Cập nhật nhãn đơn vị (viên, ml, gói...) ngay cạnh ô số lượng
        function updateUnitHint() {
            const select = document.getElementById('selProduct');
            const option = select.options[select.selectedIndex];
            if (option.value) {
                const unit = option.getAttribute('data-minunit');
                document.getElementById('lblMinUnit').innerText = unit;
            } else {
                document.getElementById('lblMinUnit').innerText = 'dv';
            }
        }

        // Tự động tìm tên khách hàng qua số điện thoại (Ajax)
        function findCustomerName() {
            let phone = document.getElementById('txtPhone').value.trim();
            if (phone.length === 10) {
                fetch('${pageContext.request.contextPath}/admin/orders?action=getCustomer&phone=' + phone)
                    .then(response => response.text())
                    .then(name => {
                        if (name && name.trim() !== "") {
                            const nameInput = document.getElementById('txtCustomerName');
                            nameInput.value = name;
                            nameInput.classList.add('bg-autofill');
                        }
                    });
            }
        }

        // Thêm thuốc vào giỏ hàng (Xử lý theo đơn vị nhỏ nhất)
        function addToCart() {
            const select = document.getElementById('selProduct');
            const option = select.options[select.selectedIndex];
            
            if (!option.value) {
                alert("Vui lòng chọn một loại thuốc!");
                return;
            }

            const id = option.value;
            const name = option.getAttribute('data-name');
            const minPrice = parseFloat(option.getAttribute('data-minprice'));
            const minUnit = option.getAttribute('data-minunit');
            const qty = parseInt(document.getElementById('txtQty').value);

            if (isNaN(qty) || qty <= 0) {
                alert("Số lượng phải lớn hơn 0!");
                return;
            }

            // Kiểm tra xem sản phẩm đã có trong giỏ hàng chưa
            const existingItem = cart.find(item => item.productId === id);
            if (existingItem) {
                existingItem.quantity += qty;
                existingItem.totalPrice = existingItem.quantity * existingItem.price;
            } else {
                cart.push({
                    productId: id,
                    name: name,
                    unit: minUnit,
                    quantity: qty,     // Nhập 1 ghi nhận 1 viên/ml
                    price: minPrice,   // Đơn giá tính cho 1 viên/ml
                    totalPrice: qty * minPrice
                });
            }

            renderCart();
            
            // Reset form chọn
            $('#selProduct').val('').trigger('change');
            document.getElementById('txtQty').value = 1;
            document.getElementById('lblMinUnit').innerText = 'dv';
        }

        // Cập nhật giao diện bảng giỏ hàng
        function renderCart() {
            let html = '';
            let total = 0;

            cart.forEach((item, index) => {
                total += item.totalPrice;
                html += `
                <tr class="text-center">
                    <td class="text-start">
                        <div class="fw-bold">\${item.name}</div>
                        <span class="unit-badge">\${item.unit}</span>
                    </td>
                    <td><span class="fw-bold">\${item.quantity}</span></td>
                    <td>\${item.price.toLocaleString()}</td>
                    <td class="fw-bold text-primary">\${item.totalPrice.toLocaleString()}</td>
                    <td>
                        <button type="button" class="btn btn-sm btn-outline-danger border-0" onclick="removeFromCart(\${index})">
                            <i class="bi bi-trash"></i>
                        </button>
                    </td>
                </tr>`;
            });

            if (cart.length === 0) {
                html = '<tr><td colspan="5" class="text-center text-muted py-4">Chưa có sản phẩm nào trong giỏ hàng</td></tr>';
            }

            document.querySelector('#tblCart tbody').innerHTML = html;
            document.getElementById('spTotal').innerText = total.toLocaleString() + " VNĐ";
            
            // Cập nhật vào input ẩn để gửi đi
            document.getElementById('cartData').value = JSON.stringify(cart);
            document.getElementById('totalAmountHidden').value = total;
            
            // Cập nhật lại QR nếu đang chọn chuyển khoản
            toggleQR();
        }

        function removeFromCart(index) {
            cart.splice(index, 1);
            renderCart();
        }

        // Hiện/ẩn mã QR thanh toán
        function toggleQR() {
            const method = document.getElementById('selPT').value;
            const total = parseInt(document.getElementById('totalAmountHidden').value || 0);
            const qrArea = document.getElementById('qrArea');
            
            if (method === "Transfer" && total > 0) {
                qrArea.classList.remove('d-none');
                // Sử dụng API VietQR (Thay mã ngân hàng và STK của bạn ở đây)
                const bankId = "MB"; 
                const accountNo = "080120043636";
                const template = "compact2";
                const description = "Thanh toan hoa don";
                const accountName = "DAO HONG NHUNG";
                
                document.getElementById('imgQR').src = `https://img.vietqr.io/image/\${bankId}-\${accountNo}-\${template}.png?amount=\${total}&addInfo=\${description}&accountName=\${accountName}`;
            } else {
                qrArea.classList.add('d-none');
            }
        }

        // Chặn submit nếu giỏ hàng trống
        document.getElementById('orderForm').onsubmit = function() {
            if (cart.length === 0) {
                alert("Bạn chưa chọn thuốc để thanh toán!");
                return false;
            }
            return true;
        };
    </script>
</body>
</html>