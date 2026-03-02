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
        
        /* 1. TIÊU ĐỀ ĐEN TOÀN BỘ NHƯ ẢNH 2 */
        .table thead.table-dark-header th {
            background-color: #212529 !important;
            color: #ffffff !important;
            border: none !important;
            padding: 12px 8px !important;
            font-size: 0.85rem;
            text-transform: uppercase;
            font-weight: 700;
            vertical-align: middle;
        }

        /* 2. MÃ THUỐC MÀU ĐEN (BỎ MÀU XANH) */
        .text-ma-thuoc {
            color: #000000 !important;
            font-weight: 700;
            text-decoration: none;
        }

        /* 3. KHOẢNG CÁCH CÁC CỘT GIỐNG ẢNH 2 */
        .table-custom td {
            padding: 10px 8px !important;
            font-size: 0.85rem;
            vertical-align: middle;
            border-bottom: 1px solid #f0f0f0;
        }

        .img-thumb { width: 45px; height: 45px; object-fit: cover; border-radius: 6px; border: 1px solid #eee; }
        
        /* HIỆU ỨNG MÃ THUỐC CHÌM KHI SỬA */
        .input-readonly { background-color: #e9ecef !important; cursor: not-allowed; font-weight: bold; color: #6c757d; }
        
        /* Nút thao tác nhỏ gọn */
        .btn-action { padding: 4px 12px; font-size: 0.75rem; font-weight: 700; border-radius: 6px; border: none; }
        .btn-edit { background-color: #ffc107; color: #000; }
        .btn-delete { background-color: #dc3545; color: #fff; }
    </style>
</head>
<body>
    <%@include file="../common/header.jspf" %>

    <div class="container mt-3">
        <div class="main-container">
            <h4 class="text-center text-success fw-bold mb-4">DANH SÁCH THÔNG TIN THUỐC</h4>
            
            <%-- KHU VỰC HIỂN THỊ THÔNG BÁO THÀNH CÔNG/THẤT BẠI --%>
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
            
            <table class="table table-hover text-center table-custom">
                <thead class="table-dark-header">
                    <tr>
                        <th width="8%">Mã</th>
                        <th width="10%">Ảnh</th>
                        <th width="35%" class="text-start ps-4">Tên Thuốc</th>
                        <th width="15%" class="text-start">Đơn Giá</th>
                        <th width="12%">Đơn Vị</th>
                        <th width="20%">Hành Động</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${productList}">
                        <tr>
                            <td class="text-ma-thuoc">${p.id}</td>
                            <td>
                                <img src="${pageContext.request.contextPath}/img/${p.image}" class="img-thumb" 
                                     onerror="this.src='${pageContext.request.contextPath}/img/default.png';">
                            </td>
                            <td class="text-start ps-4 fw-bold">${p.name}</td>
                            <td class="text-start fw-bold text-danger">
                                <fmt:formatNumber value="${p.price}" pattern="#,###" /> VNĐ
                            </td>
                            <td><span class="badge bg-light text-dark border">${p.unit}</span></td>
                            <td>
                                <button type="button" class="btn-action btn-edit me-1" 
                                        data-bs-toggle="modal" 
                                        data-bs-target="#productModal"
                                        onclick="loadProductData('${p.id}', '${p.categoryId}', '${p.supplierId}', '${p.name}', '${p.baseUnit}', '${p.unit}', '${p.conversionRate}', '${p.price}', `${p.description}`, `${p.usage}`, `${p.ingredient}`, '${p.image}')">
                                    <i class="fa-solid fa-pen-to-square"></i> Sửa
                                </button>
                                <a href="products?action=delete&id=${p.id}" class="btn-action btn-delete text-decoration-none" onclick="return confirm('Xác nhận xóa?')">
                                    <i class="fa-solid fa-trash"></i> Xóa
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <div class="modal fade" id="productModal" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-lg modal-dialog-centered">
            <div class="modal-content" style="border-radius: 15px;">
                <form id="productForm" action="${pageContext.request.contextPath}/admin/products" method="POST">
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

                            <div class="col-md-6">
                                <label class="fw-bold small">Danh mục thuốc</label>
                                <select name="categoryId" id="in_categoryId" class="form-select form-select-sm">
                                    <option value="">-- Chọn danh mục --</option>
                                    <c:forEach var="cat" items="${catList}">
                                        <option value="${cat.id}">${cat.name}</option>
                                    </c:forEach>
                                </select>
                            </div>

                            <div class="col-md-6">
                                <label class="fw-bold small">Nhà cung cấp</label>
                                <select name="supplierId" id="in_supplierId" class="form-select form-select-sm">
                                    <option value="">-- Chọn nhà cung cấp --</option>
                                    <c:forEach var="sup" items="${supList}">
                                        <option value="${sup.id}">${sup.name}</option>
                                    </c:forEach>
                                </select>
                            </div>

                            <div class="col-md-3">
                                <label class="fw-bold small">ĐV cơ bản</label>
                                <select name="baseUnit" id="in_baseUnit" class="form-select form-select-sm">
                                    <option value="Viên">Viên</option>
                                    <option value="Gói">Gói</option>
                                    <option value="Tuýp">Tuýp</option>
                                    <option value="Chai">Chai</option>
                                    <option value="Ống">Ống</option>
                                    <option value="Lọ">Lọ</option>
                                </select>
                            </div>

                            <div class="col-md-3">
                                <label class="fw-bold small">ĐV lớn (Bán)</label>
                                <select name="unit" id="in_unit" class="form-select form-select-sm">
                                    <option value="Hộp">Hộp</option>
                                    <option value="Vỉ">Vỉ</option>
                                    <option value="Lốc">Lốc</option>
                                    <option value="Thùng">Thùng</option>
                                    <option value="Tuýp">Tuýp</option>
                                </select>
                            </div>

                            <div class="col-md-3">
                                <label class="fw-bold small">Tỷ lệ quy đổi</label>
                                <input type="number" name="conversionRate" id="in_conversionRate" class="form-control form-control-sm" value="1">
                            </div>
                            <div class="col-md-3">
                                <label class="fw-bold small">Đơn giá</label>
                                <input type="number" name="price" id="in_price" class="form-control form-control-sm">
                            </div>
                            
                            <div class="col-md-12">
                                 <label class="fw-bold small">Tên file ảnh (vd: thuoc.png)</label>
                                 <input type="text" name="image" id="in_image" class="form-control form-control-sm">
                            </div>

                            <div class="col-12">
                                <label class="fw-bold small">Thành phần</label>
                                <textarea name="ingredient" id="in_ingredient" class="form-control form-control-sm" rows="2"></textarea>
                            </div>
                            <div class="col-12">
                                <label class="fw-bold small">Cách dùng</label>
                                <textarea name="usage" id="in_usage" class="form-control form-control-sm" rows="2"></textarea>
                            </div>
                            <div class="col-12">
                                <label class="fw-bold small">Mô tả</label>
                                <textarea name="description" id="in_description" class="form-control form-control-sm" rows="2"></textarea>
                            </div>
                        </div>
                    </div>
                    <div class="modal-footer border-0 justify-content-center">
                        <button type="button" class="btn btn-secondary btn-sm px-4" data-bs-dismiss="modal">Hủy bỏ</button>
                        <button type="submit" id="btn_submit" class="btn btn-success btn-sm px-4">Lưu lại</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <%@include file="../common/footer.jspf" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // HÀM SỬA: ĐẨY DỮ LIỆU CÓ SẴN LÊN MODAL
        function loadProductData(id, cid, sid, name, bUnit, unit, rate, price, desc, usage, ingre, img) {
            document.getElementById('productForm').reset();
            document.getElementById('modal_title').innerText = "CẬP NHẬT THÔNG TIN THUỐC";
            document.getElementById('modal_action').value = "update";
            
            const idIn = document.getElementById('in_id');
            idIn.value = id;
            idIn.readOnly = true; // KHÓA MÃ THUỐC
            idIn.classList.add('input-readonly'); // Làm chìm màu mã thuốc

            // Gán dữ liệu vào Input và Dropdown
            document.getElementById('in_name').value = name;
            document.getElementById('in_categoryId').value = cid;
            document.getElementById('in_supplierId').value = sid;
            document.getElementById('in_baseUnit').value = bUnit;
            document.getElementById('in_unit').value = unit;
            document.getElementById('in_conversionRate').value = rate;
            document.getElementById('in_price').value = price;
            document.getElementById('in_image').value = img;
            document.getElementById('in_ingredient').value = ingre;
            document.getElementById('in_usage').value = usage;
            document.getElementById('in_description').value = desc;

            document.getElementById('btn_submit').innerText = "Cập nhật";
            document.getElementById('btn_submit').className = "btn btn-warning btn-sm px-4";
        }

        // HÀM THÊM: LÀM TRỐNG FORM
        function clearForm() {
            document.getElementById('productForm').reset();
            document.getElementById('modal_title').innerText = "THÊM THUỐC MỚI";
            document.getElementById('modal_action').value = "add";
            
            const idIn = document.getElementById('in_id');
            idIn.readOnly = false; // MỞ KHÓA MÃ THUỐC
            idIn.classList.remove('input-readonly');
            
            document.getElementById('btn_submit').innerText = "Thêm mới";
            document.getElementById('btn_submit').className = "btn btn-success btn-sm px-4";
        }
    </script>
</body>
</html>