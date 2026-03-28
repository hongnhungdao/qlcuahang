<%@ page pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Quản lý khách hàng - Nhà thuốc Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    
    <style>
        .rank-Vàng { color: #d4af37; font-weight: bold; }
        .rank-Bạc { color: #aaa9ad; font-weight: bold; }
        .rank-Đồng { color: #cd7f32; font-weight: bold; }
        .badge-rank { padding: 5px 12px; border-radius: 15px; border: 1px solid currentColor; font-size: 0.85rem; }
        .table-responsive { min-height: 400px; }
        .input-auto { background-color: #e9ecef !important; font-weight: bold; color: #495057; border: 1px dashed #ced4da; }
    </style>
</head>
<body class="bg-light">

    <%@include file="../common/header.jspf" %>

    <div class="container mt-4 mb-5">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h3 class="fw-bold text-primary">
                <i class="bi ${isEditMode ? 'bi-pencil-square' : 'bi-trophy-fill'}"></i> 
                ${isEditMode ? 'CẬP NHẬT THÔNG TIN KHÁCH HÀNG' : 'TRA CỨU HẠNG THÀNH VIÊN'}
            </h3>
            
            <c:if test="${isEditMode}">
                <button class="btn btn-success shadow-sm px-4" data-bs-toggle="modal" data-bs-target="#modalEdit" onclick="clearForm('${nextCustomerId}')">
                    <i class="bi bi-person-plus-fill me-1"></i> Thêm khách hàng mới
                </button>
            </c:if>
        </div>

        <div class="table-responsive shadow-sm rounded-3 bg-white">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-primary text-uppercase small">
                    <tr>
                        <th>Mã khách hàng</th>
                        <th>Họ và tên</th>
                        <th>Số điện thoại</th>
                        <c:choose>
                            <c:when test="${isEditMode}">
                                <th>Tổng chi tiêu</th>
                                <th class="text-center">Thao tác</th>
                            </c:when>
                            <c:otherwise>
                                <th>Điểm xếp hạng</th>
                                <th>Hạng thành viên</th>
                            </c:otherwise>
                        </c:choose>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="c" items="${customers}">
                        <tr>
                            <td class="fw-bold text-secondary">${c.customerId}</td>
                            <td>${c.fullName}</td>
                            <td>${c.phone}</td>
                            
                            <c:choose>
                                <c:when test="${isEditMode}">
                                    <td class="fw-bold text-success">
                                        <fmt:formatNumber value="${c.totalPurchase}" pattern="#,###"/> VNĐ
                                    </td>
                                    <td class="text-center">
                                        <button class="btn btn-sm btn-outline-info me-1" 
                                                onclick="editCustomer('${c.customerId}', '${c.fullName}', '${c.phone}')" title="Sửa">
                                            <i class="bi bi-pencil"></i>
                                        </button>
                                        <a href="${pageContext.request.contextPath}/admin/customers?action=delete&id=${c.customerId}" 
                                           class="btn btn-sm btn-outline-danger" 
                                           onclick="return confirm('Bạn có chắc chắn muốn xóa khách hàng này?')">
                                            <i class="bi bi-trash"></i>
                                        </a>
                                    </td>
                                </c:when>
                                <c:otherwise>
                                    <td class="fw-bold text-danger">
                                        <fmt:formatNumber value="${c.yearlyPoints}" pattern="#,###"/>
                                    </td>
                                    <td>
                                        <span class="badge-rank rank-${c.rank}">
                                            <i class="bi bi-award-fill"></i> ${c.rank}
                                        </span>
                                    </td>
                                </c:otherwise>
                            </c:choose>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty customers}">
                        <tr><td colspan="5" class="text-center py-4 text-muted">Chưa có dữ liệu khách hàng</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div class="modal fade" id="modalEdit" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog">
            <form action="${pageContext.request.contextPath}/admin/customers" method="post" class="modal-content border-0 shadow">
                <input type="hidden" name="action" id="formAction" value="add">
                <div class="modal-header bg-primary text-white">
                    <h5 class="modal-title" id="modalTitle">Thông tin khách hàng</h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body p-4">
                    <div class="mb-3">
                        <label class="form-label fw-bold">Mã khách hàng <small class="text-muted fw-normal"></small></label>
                        <input type="text" name="customerId" id="fId" class="form-control input-auto" readonly>
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-bold">Tên khách hàng <span class="text-danger">*</span></label>
                        <input type="text" name="fullName" id="fName" class="form-control" placeholder="Nhập họ tên..." required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-bold">Số điện thoại <span class="text-danger">*</span></label>
                        <input type="text" name="phone" id="fPhone" class="form-control" placeholder="Nhập số điện thoại..." required pattern="[0-9]{10,11}">
                        <div class="form-text">Nhập từ 10 chữ số.</div>
                    </div>

                </div>
                <div class="modal-footer bg-light">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Hủy</button>
                    <button type="submit" class="btn btn-primary px-4">Lưu dữ liệu</button>
                </div>
            </form>
        </div>
    </div>

    <%@include file="../common/footer.jspf" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        function clearForm(nextId) {
            document.getElementById('modalTitle').innerText = 'Thêm khách hàng mới';
            document.getElementById('fId').value = nextId; // Hiện mã ID tự động
            document.getElementById('fName').value = "";
            document.getElementById('fPhone').value = "";
            document.getElementById('formAction').value = "add";
            document.getElementById('addInfo').style.display = "block";
            
            setTimeout(() => { document.getElementById('fName').focus(); }, 500);
        }

        function editCustomer(id, name, phone) {
            document.getElementById('modalTitle').innerText = 'Chỉnh sửa khách hàng';
            document.getElementById('fId').value = id;
            document.getElementById('fName').value = name;
            document.getElementById('fPhone').value = phone;
            document.getElementById('formAction').value = "update";
            document.getElementById('addInfo').style.display = "none";
            
            var myModal = new bootstrap.Modal(document.getElementById('modalEdit'));
            myModal.show();
        }
    </script>
</body>
</html>