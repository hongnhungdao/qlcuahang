<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Quản lý Nhà Cung Cấp</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <style>
        body { background-color: #f8f9fa; }
        .main-container { margin-top: 25px; background: white; padding: 30px; border-radius: 15px; box-shadow: 0 0 20px rgba(0,0,0,0.1); }
        .table thead { background-color: #0d6efd; color: white; }
    </style>
</head>
<body>
    <%@include file="../common/header.jspf" %>

    <div class="container main-container">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h2 class="text-primary fw-bold">QUẢN LÝ NHÀ CUNG CẤP</h2>
            <button class="btn btn-success" onclick="openAddModal()">+ Thêm Nhà Cung Cấp</button>
        </div>

        <form action="ProviderServlet" method="get" class="row g-2 mb-4">
            <input type="hidden" name="action" value="list">
            <div class="col-md-5">
                <input type="text" name="search" class="form-control" placeholder="Tìm theo tên hoặc mã nhà cung cấp..." value="${param.search}">
            </div>
            <div class="col-md-2">
                <button type="submit" class="btn btn-primary w-100">Tìm kiếm</button>
            </div>
            <div class="col-md-2">
                <a href="ProviderServlet" class="btn btn-outline-secondary w-100">Làm mới</a>
            </div>
        </form>

        <table class="table table-hover border">
            <thead>
                <tr class="text-center">
                    <th>Mã NCC</th>
                    <th>Tên Nhà Cung Cấp</th>
                    <th>Địa Chỉ</th>
                    <th>Số Điện Thoại</th>
                    <th>Email</th>
                    <th>Thao Tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${providers}">
                    <tr>
                        <td class="text-center fw-bold">${p.id}</td>
                        <td>${p.name}</td>
                        <td>${p.address}</td>
                        <td class="text-center">${p.phone}</td>
                        <td>${p.email}</td>
                        <td class="text-center">
                            <button class="btn btn-warning btn-sm" 
                                    onclick="openEditModal('${p.id}', '${p.name}', '${p.address}', '${p.phone}', '${p.email}')">Sửa</button>
                            <a href="ProviderServlet?action=delete&id=${p.id}" 
                               class="btn btn-danger btn-sm" 
                               onclick="return confirm('Bạn có chắc chắn muốn xóa nhà cung cấp này?')">Xóa</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty providers}">
                    <tr>
                        <td colspan="6" class="text-center text-muted">Không tìm thấy nhà cung cấp nào.</td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>

    <div class="modal fade" id="providerModal" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog">
            <form action="ProviderServlet" method="post" class="modal-content">
                <div class="modal-header bg-primary text-white">
                    <h5 class="modal-title" id="modalTitle">Thêm Nhà Cung Cấp</h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <input type="hidden" name="action" id="formAction" value="add">

                    <div class="mb-3">
                        <label class="form-label fw-bold">Mã Nhà Cung Cấp (Tự nhập)</label>
                        <input type="text" name="id" id="fieldId" class="form-control" required>
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-bold">Tên Nhà Cung Cấp</label>
                        <input type="text" name="name" id="fieldName" class="form-control" required>
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-bold">Địa Chỉ</label>
                        <input type="text" name="address" id="fieldAddress" class="form-control">
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-bold">Số Điện Thoại</label>
                        <input type="text" name="phone" id="fieldPhone" class="form-control">
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-bold">Email</label>
                        <input type="email" name="email" id="fieldEmail" class="form-control">
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Hủy</button>
                    <button type="submit" class="btn btn-primary">Lưu dữ liệu</button>
                </div>
            </form>
        </div>
    </div>
    <%@include file="../common/footer.jspf" %>
                
    <script>
        var myModal = new bootstrap.Modal(document.getElementById('providerModal'));

        function openAddModal() {
            document.getElementById('modalTitle').innerText = "Thêm Nhà Cung Cấp";
            document.getElementById('formAction').value = "add";
            document.getElementById('fieldId').value = "";
            document.getElementById('fieldId').readOnly = false;
            document.getElementById('fieldName').value = "";
            document.getElementById('fieldAddress').value = "";
            document.getElementById('fieldPhone').value = "";
            document.getElementById('fieldEmail').value = "";
            myModal.show();
        }

        function openEditModal(id, name, address, phone, email) {
            document.getElementById('modalTitle').innerText = "Cập Nhật Nhà Cung Cấp";
            document.getElementById('formAction').value = "update";
            document.getElementById('fieldId').value = id;
            document.getElementById('fieldId').readOnly = true; // Khóa mã khi sửa
            document.getElementById('fieldName').value = name;
            document.getElementById('fieldAddress').value = address;
            document.getElementById('fieldPhone').value = phone;
            document.getElementById('fieldEmail').value = email;
            myModal.show();
        }
    </script>

</body>
</html>