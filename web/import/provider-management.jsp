<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>Quản lý Nhà Cung Cấp - Hệ thống Kho</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>

<style>
    /* Tổng thể trang */
    body { 
        background-color: #f0f2f5; 
        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; 
        color: #333;
    }

    /* Container chính */
    .main-container { 
        margin-top: 30px; 
        margin-bottom: 50px; 
        background: white; 
        padding: 30px; 
        border-radius: 15px; 
        box-shadow: 0 5px 25px rgba(0,0,0,0.08); 
    }

    /* Cấu hình bảng để thẳng hàng tuyệt đối */
    .table-responsive {
        border-radius: 10px;
        overflow: hidden; /* Bo góc cho bảng */
        border: 1px solid #dee2e6;
    }

    .table { 
        table-layout: fixed; /* Cố định chiều rộng các cột */
        width: 100%; 
        margin-bottom: 0;
        border-collapse: collapse;
    }

    /* Hàng tiêu đề */
    .table thead tr { 
        background-color: #CFE2FF !important; /* Màu xanh nhạt theo yêu cầu */
    }

    .table thead th { 
        color: #084298; /* Chữ xanh đậm để nổi bật trên nền nhạt */
        padding: 15px 10px; 
        border-bottom: 2px solid #b6d4fe !important;
        border-right: 1px solid #dee2e6;
        text-transform: uppercase; 
        font-size: 0.85rem; 
        letter-spacing: 0.5px;
        font-weight: 700;
        vertical-align: middle;
    }

    .table thead th:last-child {
        border-right: none;
    }

    /* Nội dung bảng */
    .table tbody td { 
        padding: 12px 10px; 
        vertical-align: middle; 
        border-right: 1px solid #dee2e6;
        border-bottom: 1px solid #dee2e6;
        word-wrap: break-word; /* Chống tràn chữ khi tên NCC quá dài */
    }

    .table tbody td:last-child {
        border-right: none;
    }

    /* Hiệu ứng dòng */
    .table-hover tbody tr:hover { 
        background-color: #f8faff; 
        transition: background-color 0.2s ease;
    }

    /* Nút bấm và các thành phần khác */
    .btn-action { width: 32px; height: 32px; padding: 0; line-height: 32px; border-radius: 8px; }
    
    .search-box { 
        border-radius: 20px 0 0 20px; 
        border: 1px solid #ced4da;
        border-right: none; 
    }
    
    .search-btn { 
        border-radius: 0 20px 20px 0; 
        padding-right: 25px;
        padding-left: 20px;
    }
    
    .badge-id {
        background-color: #f8f9fa;
        color: #333;
        border: 1px solid #ddd;
        font-weight: 600;
        padding: 5px 10px;
    }

    /* Modal tinh chỉnh */
    .modal-content { border-radius: 15px; border: none; overflow: hidden; }
    .modal-header { border-bottom: none; }
    .modal-footer { border-top: 1px solid #eee; background-color: #f8f9fa; }
    
    .form-label { color: #495057; margin-bottom: 0.5rem; }
    .form-control:focus {
        border-color: #86b7fe;
        box-shadow: 0 0 0 0.25rem rgba(13, 110, 253, 0.1);
    }
</style>
</head>
<body>
    <%@include file="../common/header.jspf" %>

    <div class="container main-container">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <div>
                <h2 class="text-primary fw-bold mb-0 text-uppercase">
                    <i class="fas fa-truck-moving me-2"></i>Quản lý Nhà Cung Cấp
                </h2>
                <small class="text-muted">Danh sách các đối tác cung ứng dược phẩm/hàng hóa</small>
            </div>
            <button class="btn btn-success fw-bold px-4 shadow-sm" onclick="openAddModal()">
                <i class="fas fa-plus-circle me-1"></i> Thêm Nhà Cung Cấp
            </button>
        </div>

        <c:if test="${not empty message}">
            <div class="alert alert-${messageType == 'success' ? 'success' : 'danger'} alert-dismissible fade show" role="alert">
                <i class="fas ${messageType == 'success' ? 'fa-check-circle' : 'fa-exclamation-circle'} me-2"></i>
                ${message}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:if>

        <div class="row mb-4 justify-content-center">
            <div class="col-md-8">
                <form action="ProviderServlet" method="get" class="input-group">
                    <input type="hidden" name="action" value="list">
                    <input type="text" name="search" class="form-control search-box ps-4" 
                           placeholder="Tìm kiếm theo tên, mã hoặc số điện thoại..." value="${param.search}">
                    <button type="submit" class="btn btn-primary search-btn px-4">
                        <i class="fas fa-search me-1"></i> Tìm kiếm
                    </button>
                    <a href="ProviderServlet" class="btn btn-outline-secondary ms-2 rounded-pill px-3" title="Làm mới">
                        <i class="fas fa-sync-alt"></i>
                    </a>
                </form>
            </div>
        </div>

        <div class="table-responsive">
            <table class="table table-hover border align-middle">
                <thead>
                    <tr>
                        <th class="text-center" style="width: 10%;">Mã NCC</th>
                        <th class="text-start" style="width: 20%;">Tên Nhà Cung Cấp</th>
                        <th class="text-start" style="width: 30%;">Địa Chỉ</th>
                        <th class="text-start" style="width: 22%;">Liên hệ</th>
                        <th class="text-center" style="width: 18%;">Thao Tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${providers}">
                        <tr>
                            <td class="text-center">
                                <span class="badge bg-light text-dark border fw-bold px-2 py-2">${p.id}</span>
                            </td>
                            <td class="text-start">
                                <div class="fw-bold text-primary">${p.name}</div>
                            </td>
                            <td class="text-start">
                                <div class="small text-muted">
                                    <i class="fas fa-map-marker-alt me-1 text-danger"></i>${p.address}
                                </div>
                            </td>
                            <td class="text-start">
                                <div class="mb-1">
                                    <i class="fas fa-phone-alt me-2 text-success small"></i><span class="small">${p.phone}</span>
                                </div>
                                <div>
                                    <i class="fas fa-envelope me-2 text-secondary small"></i><span class="small text-truncate d-inline-block" style="max-width: 150px;">${p.email}</span>
                                </div>
                            </td>
                            <td class="text-center">
                                <div class="btn-group">
                                    <button class="btn btn-warning btn-sm px-3 shadow-sm me-2" 
                                            style="border-radius: 5px;"
                                            onclick="openEditModal('${p.id}', '${p.name}', '${p.address}', '${p.phone}', '${p.email}')">
                                        <i class="fas fa-edit"></i>
                                    </button>
                                    <a href="ProviderServlet?action=delete&id=${p.id}" 
                                       class="btn btn-outline-danger btn-sm px-3 shadow-sm" 
                                       style="border-radius: 5px;"
                                       onclick="return confirm('Bạn có chắc chắn muốn xóa nhà cung cấp [${p.name}] không?')">
                                        <i class="fas fa-trash-alt"></i>
                                    </a>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty providers}">
                        <tr>
                            <td colspan="5" class="text-center py-5 text-muted border-0">
                                <i class="fas fa-box-open fa-3x d-block mb-3 opacity-25"></i>
                                Không tìm thấy dữ liệu nhà cung cấp phù hợp.
                            </td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div class="modal fade" id="providerModal" data-bs-backdrop="static" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <form action="ProviderServlet" method="post" class="modal-content shadow">
                <div class="modal-header bg-primary text-white">
                    <h5 class="modal-title fw-bold" id="modalTitle">
                        <i class="fas fa-plus-circle me-2"></i>Thêm Nhà Cung Cấp
                    </h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body p-4">
                    <input type="hidden" name="action" id="formAction" value="add">

                    <div class="row g-3">
                        <div class="col-md-12">
                            <label class="form-label fw-bold">Mã Nhà Cung Cấp</label>
                            <input type="text" name="id" id="fieldId" class="form-control" 
                                   placeholder="Ví dụ: NCC001" required maxlength="20">
                        </div>

                        <div class="col-md-12">
                            <label class="form-label fw-bold">Tên Nhà Cung Cấp</label>
                            <input type="text" name="name" id="fieldName" class="form-control" 
                                   placeholder="Nhập tên công ty/đại lý..." required>
                        </div>

                        <div class="col-md-12">
                            <label class="form-label fw-bold">Địa Chỉ</label>
                            <textarea name="address" id="fieldAddress" class="form-control" rows="2" placeholder="Số nhà, đường, tỉnh/thành..."></textarea>
                        </div>

                        <div class="col-md-6">
                            <label class="form-label fw-bold">Số Điện Thoại</label>
                            <input type="tel" name="phone" id="fieldPhone" class="form-control" 
                                   placeholder="09xxx..." pattern="[0-9]{10,11}">
                        </div>

                        <div class="col-md-6">
                            <label class="form-label fw-bold">Email</label>
                            <input type="email" name="email" id="fieldEmail" class="form-control" 
                                   placeholder="example@gmail.com">
                        </div>
                    </div>
                </div>
                <div class="modal-footer bg-light">
                    <button type="button" class="btn btn-secondary px-4" data-bs-dismiss="modal">Hủy</button>
                    <button type="submit" id="btnSubmit" class="btn btn-primary px-4 fw-bold">Lưu thông tin</button>
                </div>
            </form>
        </div>
    </div>

    <%@include file="../common/footer.jspf" %>

    <script>
        const modalEl = document.getElementById('providerModal');
        const myModal = new bootstrap.Modal(modalEl);

        function openAddModal() {
            document.getElementById('modalTitle').innerHTML = '<i class="fas fa-plus-circle me-2"></i>Thêm Nhà Cung Cấp';
            document.getElementById('formAction').value = "add";
            document.getElementById('btnSubmit').className = "btn btn-primary px-4 fw-bold";
            
            document.getElementById('fieldId').value = "";
            document.getElementById('fieldId').readOnly = false;
            document.getElementById('fieldName').value = "";
            document.getElementById('fieldAddress').value = "";
            document.getElementById('fieldPhone').value = "";
            document.getElementById('fieldEmail').value = "";
            myModal.show();
        }

        function openEditModal(id, name, address, phone, email) {
            document.getElementById('modalTitle').innerHTML = '<i class="fas fa-edit me-2"></i>Cập Nhật Nhà Cung Cấp';
            document.getElementById('formAction').value = "update";
            document.getElementById('btnSubmit').className = "btn btn-warning px-4 fw-bold";
            
            document.getElementById('fieldId').value = id;
            document.getElementById('fieldId').readOnly = true;
            document.getElementById('fieldName').value = name;
            document.getElementById('fieldAddress').value = address;
            document.getElementById('fieldPhone').value = phone;
            document.getElementById('fieldEmail').value = email;
            myModal.show();
        }
    </script>
</body>
</html>