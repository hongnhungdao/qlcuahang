<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Quản Lý Thuốc - Hệ Thống Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@500;600;700;800&display=swap" rel="stylesheet">
    <style>
        body { background-color: #f8f9fa; font-family: 'Quicksand', sans-serif; }
        .main-container { max-width: 1200px; margin: 10px auto; padding: 25px; background: white; border-radius: 12px; box-shadow: 0 0 15px rgba(0,0,0,0.05); }
        .table thead.table-dark-header th { background-color: #212529 !important; color: #ffffff !important; padding: 12px 8px !important; font-size: 0.85rem; text-transform: uppercase; font-weight: 700; vertical-align: middle; }
        .text-ma-thuoc { color: #000000 !important; font-weight: 700; }
        .table-custom td { padding: 10px 8px !important; font-size: 0.85rem; vertical-align: middle; border-bottom: 1px solid #f0f0f0; }
        .img-thumb { width: 45px; height: 45px; object-fit: cover; border-radius: 6px; border: 1px solid #eee; }
        .input-readonly { background-color: #e9ecef !important; cursor: not-allowed; font-weight: bold; color: #6c757d; }
        .btn-action { padding: 4px 12px; font-size: 0.75rem; font-weight: 700; border-radius: 6px; border: none; text-decoration: none; display: inline-block; }
        .btn-edit { background-color: #ffc107; color: #000; cursor: pointer; }
        .btn-delete { background-color: #dc3545; color: #fff; }
    </style>
</head>
<body>
    <%@include file="../common/header.jspf" %>

    <div class="container mt-3">
        <div class="main-container">
            <h4 class="text-center text-success fw-bold mb-4">DANH SÁCH THÔNG TIN THUỐC</h4>
            
            <%-- Thông báo kết quả --%>
            <c:if test="${not empty sessionScope.message}">
                <div class="alert alert-${sessionScope.msgType} alert-dismissible fade show py-2">
                    <small class="fw-bold"><i class="fa-solid fa-circle-check"></i> ${sessionScope.message}</small>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
                <c:remove var="message" scope="session"/>
                <c:remove var="msgType" scope="session"/>
            </c:if>

            <button class="btn btn-dark btn-sm fw-bold mb-3" data-bs-toggle="modal" data-bs-target="#productModal" onclick="clearForm()">
                <i class="fa-solid fa-plus-circle me-1"></i> Thêm thuốc mới
            </button>
            <a href="product-manager?action=trash" class="btn btn-secondary float-end">
                <i class="fas fa-trash-restore"></i> Thùng rác
            </a>
            <table class="table table-hover text-center table-custom">
                <thead class="table-dark-header">
                    <tr>
                        <th width="8%">Mã</th>
                        <th width="10%">Ảnh</th>
                        <th width="30%" class="text-start ps-4">Tên Thuốc</th>
                        <th width="15%" class="text-start">Đơn Giá</th>
                        <th width="10%">Đơn Vị</th>
                        <th width="20%">Hành Động</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${productList}">
                        <tr>
                            <td class="text-ma-thuoc">${p.id}</td>
                            <td>
                                <img src="${pageContext.request.contextPath}/img/${p.image}" class="img-thumb" 
                                     onerror="this.src='https://placehold.co/50x50?text=No+Image';">
                            </td>
                            <td class="text-start ps-4 fw-bold">${p.name}</td>
                            <td class="text-start fw-bold text-danger">
                                <fmt:formatNumber value="${p.price}" pattern="#,###" /> VNĐ
                            </td>
                            <td><span class="badge bg-light text-dark border">${p.unit}</span></td>
                            <td>
                                <button type="button" class="btn-action btn-edit me-1" 
                                        data-bs-toggle="modal" data-bs-target="#productModal"
                                        onclick="loadProductData('${p.id}', '${p.categoryId}', '${p.supplierId}', '${p.name}', '${p.baseUnit}', '${p.unit}', '${p.conversionRate}', '${p.price}', `${p.description}`, `${p.usage}`, `${p.ingredient}`, '${p.image}')">
                                    <i class="fa-solid fa-pen-to-square"></i> Sửa
                                </button>
                                <%-- Sửa link xóa tránh 404 --%>
                                <a href="${pageContext.request.contextPath}/product-manager?action=delete&id=${p.id}" 
                                   class="btn-action btn-delete" onclick="return confirm('Xác nhận xóa?')">
                                    <i class="fa-solid fa-trash"></i> Xóa
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <%-- MODAL --%>
    <div class="modal fade" id="productModal" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-lg modal-dialog-centered">
            <div class="modal-content" style="border-radius: 15px;">
                <%-- Sửa action form về đúng Servlet pattern --%>
                <form id="productForm" action="${pageContext.request.contextPath}/product-manager" method="POST" enctype="multipart/form-data">
                    <input type="hidden" name="action" id="modal_action" value="add">
                    <div class="modal-header border-0 bg-light">
                        <h5 class="modal-title fw-bold text-success w-100 text-center" id="modal_title">THÔNG TIN THUỐC</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body py-3">
                        <div class="row g-2">
                            <div class="col-md-4">
                                <label class="fw-bold small">Mã thuốc</label>
                                <input type="text" name="id" id="in_id" class="form-control form-control-sm" required>
                            </div>
                            <div class="col-md-8">
                                <label class="fw-bold small">Tên thuốc</label>
                                <input type="text" name="name" id="in_name" class="form-control form-control-sm" required>
                            </div>
                            <div class="col-md-4">
                                <label class="fw-bold small">Danh mục thuốc</label>
                                <select name="categoryId" id="in_categoryId" class="form-select form-select-sm">
                                    <c:forEach var="cat" items="${listC}">
                                        <option value="${cat.id}">${cat.name}</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-md-4">
                                <label class="fw-bold small">Nhà cung cấp</label>
                                <select name="supplierId" id="in_supplierId" class="form-select form-select-sm">
                                    <option value="">-- Chọn NCC --</option>
                                    <c:forEach var="s" items="${listS}">
                                        <option value="${s.id}">${s.id} - ${s.name}</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-md-6 mb-3">
                                <label>Chọn Ảnh Mới (để trống nếu không đổi)</label>
                                <input type="file" class="form-control form-control-user" id="editProductImageFile" name="imageFile" accept="image/*">

                                <input type="hidden" id="oldProductImageLink" name="oldImageLink">
                            </div>
                            
                            <div class="col-md-4">
                                <label class="fw-bold small">Đơn vị cơ bản</label>
                                <select name="baseUnit" id="in_baseUnit" class="form-select form-select-sm">
                                    <c:forEach items="${listBaseUnits}" var="u">
                                        <option value="${u}">${u}</option>
                                    </c:forEach>
                                </select>
                            </div>

                            <div class="col-md-4">
                                <label class="fw-bold small">Đơn vị bán (Lớn)</label>
                                <select name="unit" id="in_unit" class="form-select form-select-sm">
                                    <c:forEach items="${listLargeUnits}" var="u">
                                        <option value="${u}">${u}</option>
                                    </c:forEach>
                                </select>
                            </div>                            <div class="col-md-4">
                                <label class="fw-bold small">Tỷ lệ quy đổi</label>
                                <input type="number" name="conversionRate" id="in_conversionRate" class="form-control form-control-sm" required>
                            </div>

                            <div class="col-md-6">
                                <label class="fw-bold small">Giá bán (VNĐ)</label>
                                <input type="number" name="price" id="in_price" class="form-control form-control-sm" required>
                            </div>
                            <div class="col-md-6">
                                <label class="fw-bold small">Cách dùng</label>
                                <textarea name="usage" id="in_usage" class="form-control form-control-sm" rows="3"></textarea>
                            </div>

                            <div class="col-12">
                                <label class="fw-bold small">Thành phần</label>
                                <textarea name="ingredient" id="in_ingredient" class="form-control form-control-sm" rows="2"></textarea>
                            </div>
                            <div class="col-12">
                                <label class="fw-bold small">Mô tả sản phẩm</label>
                                <textarea name="description" id="in_description" class="form-control form-control-sm" rows="3"></textarea>
                            </div>
                        </div>
                    </div>
                    <div class="modal-footer border-0 justify-content-center">
                        <button type="button" class="btn btn-secondary btn-sm px-4" data-bs-dismiss="modal">Hủy</button>
                        <button type="submit" id="btn_submit" class="btn btn-success btn-sm px-4">Lưu</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <%@include file="../common/footer.jspf" %>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        function loadProductData(id, cid, sid, name, bUnit, unit, rate, price, desc, usage, ingre, img) {
            document.getElementById('productForm').reset();
            document.getElementById('modal_title').innerText = "CẬP NHẬT THÔNG TIN THUỐC";
            document.getElementById('modal_action').value = "update";

            const idIn = document.getElementById('in_id');
            idIn.value = id;
            idIn.readOnly = true;
            idIn.classList.add('input-readonly');

            document.getElementById('in_name').value = name;
            document.getElementById('in_categoryId').value = cid;
            document.getElementById('in_supplierId').value = sid;
            document.getElementById('in_baseUnit').value = bUnit;
            document.getElementById('in_unit').value = unit;
            document.getElementById('in_conversionRate').value = rate;
            document.getElementById('in_price').value = price;
            document.getElementById('in_usage').value = usage;
            document.getElementById('in_ingredient').value = ingre;
            document.getElementById('in_description').value = desc;

            // QUAN TRỌNG: Gán link ảnh cũ vào trường ẩn để Servlet biết ảnh hiện tại là gì
            document.getElementById('oldProductImageLink').value = img;

            // Hiển thị tên ảnh cũ hoặc thông báo nhỏ (tùy chọn UI)
            console.log("Ảnh hiện tại: " + img);

            document.getElementById('btn_submit').innerText = "Cập nhật";
            document.getElementById('btn_submit').className = "btn btn-warning btn-sm px-4";
        }

        function clearForm() {
            document.getElementById('productForm').reset();
            document.getElementById('modal_title').innerText = "THÊM THUỐC MỚI";
            document.getElementById('modal_action').value = "add";

            const idIn = document.getElementById('in_id');
            idIn.readOnly = false;
            idIn.classList.remove('input-readonly');

            // Xóa link ảnh cũ khi thêm mới
            document.getElementById('oldProductImageLink').value = "";

            document.getElementById('btn_submit').innerText = "Thêm mới";
            document.getElementById('btn_submit').className = "btn btn-success btn-sm px-4";
        }
        document.getElementById('editProductImageFile').addEventListener('change', function(event) {
            const file = event.target.files[0];
            if (file) {
                const reader = new FileReader();
                reader.onload = function(e) {
                    // Bạn có thể tạo thêm một thẻ <img> để hiện ảnh preview tại đây
                    console.log("Đã chọn ảnh mới, sẵn sàng tải lên!");
                };
                reader.readAsDataURL(file);
            }
        });
    </script>
</body>
</html>