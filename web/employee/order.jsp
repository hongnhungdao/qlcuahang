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
        .table-cart { min-height: 250px; }
        .card { border-radius: 10px; }
    </style>
</head>
<body class="bg-light">

    <%-- Sửa đường dẫn include nếu file nằm trong folder employee --%>
    <%@include file="../common/header.jspf" %>

    <div class="container mt-4 mb-5">
        <form action="${pageContext.request.contextPath}/admin/orders" method="POST" id="orderForm">
            <div class="row g-3">
                <div class="col-md-8">
                    <div class="card shadow-sm border-0 p-3 mb-3">
                        <h6 class="fw-bold text-primary mb-3 text-uppercase">
                            <i class="bi bi-cart-plus"></i> Chọn Thuốc Thanh Toán
                        </h6>
                        
                        <div class="d-flex gap-2 mb-4">
                            <select id="selProduct" class="form-select w-50">
                                <option value="">Tìm nhanh tên thuốc...</option>
                                <c:forEach var="p" items="${productList}">
                                    <%-- ĐÃ SỬA: p.productId -> p.id VÀ p.productName -> p.name --%>
                                    <option value="${p.id}" 
                                            data-name="${p.name}" 
                                            data-price="${p.price}" 
                                            data-unit="${p.unit}">
                                        ${p.name} (${p.unit}) - Giá: <fmt:formatNumber value="${p.price}" pattern="#,###"/>
                                    </option>
                                </c:forEach>
                            </select>
                            <input type="number" id="txtQty" class="form-control" style="width: 100px" value="1" min="1">
                            <button type="button" class="btn btn-primary px-4" onclick="addToCart()">
                                <i class="bi bi-plus-lg"></i> Thêm
                            </button>
                        </div>

                        <div class="table-responsive table-cart">
                            <table class="table table-bordered align-middle" id="tblCart">
                                <thead class="table-light text-center">
                                    <tr>
                                        <th>Tên sản phẩm</th>
                                        <th style="width: 15%">Số lượng</th>
                                        <th style="width: 20%">Đơn giá</th>
                                        <th style="width: 20%">Thành tiền</th>
                                        <th style="width: 10%">Xóa</th>
                                    </tr>
                                </thead>
                                <tbody></tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card shadow-sm border-0 p-3">
                        <h6 class="fw-bold text-success mb-3 text-uppercase">
                            <i class="bi bi-cash-stack"></i> Thanh toán
                        </h6>
                        
                        <div class="mb-3">
                            <label class="small fw-bold">Số điện thoại khách hàng</label>
                            <input type="text" name="sdtKH" id="txtPhone" class="form-control" 
                                   placeholder="Nhập 10 số..." oninput="findCustomerName()" required>
                        </div>

                        <div class="mb-3">
                            <label class="small fw-bold">Tên khách hàng</label>
                            <input type="text" name="tenKH" id="txtCustomerName" class="form-control" 
                                   placeholder="Tên khách lẻ..." required>
                        </div>

                        <div class="mb-3">
                            <label class="small fw-bold">Mã Hóa Đơn</label>
                            <input type="text" name="maHD" id="txtMaHD" class="form-control bg-light" readonly>
                        </div>

                        <div class="mb-3">
                            <label class="small fw-bold">Phương thức</label>
                            <select name="ptThanhToan" id="selPT" class="form-select" onchange="toggleQR()">
                                <option value="Cash">Tiền mặt</option>
                                <option value="Transfer">Chuyển khoản</option>
                            </select>
                        </div>

                        <div id="qrArea" class="mb-3 d-none text-center">
                            <img id="imgQR" src="" style="max-width: 100%; border-radius: 5px;">
                            <p class="small text-muted mt-2">Quét mã để chuyển khoản nhanh</p>
                        </div>

                        <div class="d-flex justify-content-between mb-3 border-top pt-2">
                            <span class="fw-bold">TỔNG TIỀN:</span>
                            <span class="fw-bold text-danger fs-5" id="spTotal">0 VNĐ</span>
                        </div>

                        <input type="hidden" name="cartData" id="cartData">
                        <input type="hidden" name="totalAmount" id="totalAmountHidden">

                        <button type="submit" class="btn btn-danger w-100 py-2 fw-bold shadow-sm">
                            <i class="bi bi-printer"></i> THANH TOÁN & IN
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
            const now = new Date();
            const genId = "HD" + now.getFullYear().toString().slice(-2) + (now.getMonth()+1) + now.getDate() + now.getHours() + now.getMinutes();
            document.getElementById('txtMaHD').value = genId;
        });

        function findCustomerName() {
            let phone = document.getElementById('txtPhone').value.trim();
            let nameInput = document.getElementById('txtCustomerName');
            if (phone.length === 10) {
                // Đảm bảo URL này khớp với Servlet của bạn
                fetch('${pageContext.request.contextPath}/admin/orders?action=getCustomer&phone=' + phone)
                    .then(r => r.text())
                    .then(name => {
                        if (name && name.trim() !== "") {
                            nameInput.value = name;
                            nameInput.classList.add('bg-autofill');
                        }
                    });
            }
        }

        function addToCart() {
            const sel = document.getElementById('selProduct');
            const opt = sel.options[sel.selectedIndex];
            if (!opt.value) return;

            const id = opt.value;
            const name = opt.getAttribute('data-name');
            const price = parseFloat(opt.getAttribute('data-price'));
            const unit = opt.getAttribute('data-unit');
            const qty = parseInt(document.getElementById('txtQty').value);

            // ĐÃ SỬA: Dùng .id thay vì .productId để đồng bộ với Model
            const existing = cart.find(i => i.id === id);
            if (existing) {
                existing.quantity += qty;
                existing.totalPrice = existing.quantity * existing.price;
            } else {
                cart.push({
                    id: id, 
                    name: name, 
                    unit: unit,
                    quantity: qty, 
                    price: price, 
                    totalPrice: qty * price
                });
            }
            render();
            $('#selProduct').val('').trigger('change');
        }

        function render() {
            let h = '', t = 0;
            cart.forEach((item, i) => {
                t += item.totalPrice;
                h += `<tr class="text-center">
                    <td class="text-start">\${item.name}</td>
                    <td>\${item.quantity} \${item.unit}</td>
                    <td>\${item.price.toLocaleString()}</td>
                    <td class="fw-bold text-primary">\${item.totalPrice.toLocaleString()}</td>
                    <td>
                        <button type="button" class="btn btn-sm text-danger" onclick="cart.splice(\${i},1);render();">
                            <i class="bi bi-trash"></i>
                        </button>
                    </td>
                </tr>`;
            });
            document.querySelector('#tblCart tbody').innerHTML = h;
            document.getElementById('spTotal').innerText = t.toLocaleString() + " VNĐ";
            document.getElementById('cartData').value = JSON.stringify(cart);
            document.getElementById('totalAmountHidden').value = t;
            toggleQR();
        }

        function toggleQR() {
            const pt = document.getElementById('selPT').value;
            const total = parseInt(document.getElementById('totalAmountHidden').value || 0);
            const area = document.getElementById('qrArea');
            if(pt === "Transfer" && total > 0) {
                area.classList.remove('d-none');
                document.getElementById('imgQR').src = `https://img.vietqr.io/image/MB-080120043636-compact2.png?amount=\${total}&addInfo=Thanh toan HD&accountName=DAO HONG NHUNG`;
            } else {
                area.classList.add('d-none');
            }
        }

        document.getElementById('orderForm').onsubmit = function() {
            if (cart.length === 0) {
                alert("Giỏ hàng trống!");
                return false;
            }
            return true;
        };
    </script>
</body>
</html>