<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý Khuyến mại - Nhà thuốc Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
    
    <style>
        :root { --primary-color: #0d6efd; --bg-light: #f4f7f6; }
        body { background-color: var(--bg-light); font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        .main-content { min-height: 85vh; padding: 30px 0; }
        .filter-section { background: white; border-radius: 12px; border: none; }
        .table-container { background: white; border-radius: 12px; border: none; overflow: hidden; }
        
        /* Badge Colors chuẩn Tiếng Việt */
        .badge-vang { background-color: #ffc107 !important; color: #000 !important; }
        .badge-bac { background-color: #adb5bd !important; color: #fff !important; }
        .badge-dong { background-color: #cd7f32 !important; color: #fff !important; }
        
        .badge-tatca { background-color: #198754 !important; color: #fff !important; }
        
        .table thead { background-color: #f8f9fa; border-bottom: 2px solid #dee2e6; }
        .table th { font-weight: 600; text-transform: uppercase; font-size: 0.85rem; letter-spacing: 0.5px; }
        .promo-name { color: #2c3e50; font-weight: 600; }
       
    </style>
</head>
<body class="d-flex flex-column">

    <%@include file="../common/header.jspf" %> 

    <div class="main-content">
        <div class="container">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h3 class="fw-bold text-primary mb-1">
                        QUẢN LÝ KHUYẾN MẠI
                    </h3>
                    <p class="text-muted small mb-0">Thiết lập quà tặng và ưu đãi giảm giá</p>
                </div>
                <c:if test="${sessionScope.account.role == 'Admin'}">
                    <button class="btn btn-success shadow-sm px-4 fw-bold" data-bs-toggle="modal" data-bs-target="#addPromoModal">
                        <i class="bi bi-plus-circle me-2"></i>THÊM CHƯƠNG TRÌNH
                    </button>
                </c:if>
            </div>

            <div class="filter-section shadow-sm p-4 mb-4">
                <div class="row g-4 align-items-start">
                    
                    <div class="col-md-5">
                        <label class="form-label small fw-bold text-primary"><i class="bi bi-search me-1"></i> TÌM KIẾM CHƯƠNG TRÌNH</label>
                        <form action="${pageContext.request.contextPath}/admin/orders" method="GET" class="d-flex">
                            <input type="hidden" name="action" value="promotions">
                            <div class="input-group shadow-sm">
                                <input type="text" name="searchName" class="form-control border-primary" placeholder="Nhập tên khuyến mại cần tìm..." value="${param.searchName}">
                                <button type="submit" class="btn btn-primary fw-bold px-3">TÌM</button>
                            </div>
                        </form>
                    </div>

                    <div class="col-md-1 d-none d-md-flex justify-content-center align-items-center" style="min-height: 70px;">
                        <div class="vr" style="width: 2px; background-color: #dee2e6;"></div>
                    </div>

                    <div class="col-md-6">
                        <label class="form-label small fw-bold text-success"><i class="bi bi-funnel me-1"></i> LỌC THEO THỜI GIAN ÁP DỤNG</label>
                        <form action="${pageContext.request.contextPath}/admin/orders" method="GET" class="d-flex gap-2">
                            <input type="hidden" name="action" value="promotions">
                            
                            <div class="input-group shadow-sm">
                                <span class="input-group-text bg-light text-secondary small">Từ</span>
                                <input type="date" name="startDate" class="form-control" value="${param.startDate}" required>
                            </div>
                            
                            <div class="input-group shadow-sm">
                                <span class="input-group-text bg-light text-secondary small">Đến</span>
                                <input type="date" name="endDate" class="form-control" value="${param.endDate}" required>
                            </div>
                            
                            <button type="submit" class="btn btn-success fw-bold px-3 shadow-sm">LỌC</button>
                            <a href="${pageContext.request.contextPath}/admin/orders?action=promotions" class="btn btn-outline-secondary shadow-sm" title="Làm mới tất cả">
                                <i class="bi bi-arrow-clockwise"></i>
                            </a>
                        </form>
                    </div>

                </div>
            </div>

            <div class="table-container shadow-sm">
                <table class="table table-hover align-middle mb-0">
                    <thead>
                        <tr>
                            <th class="ps-4">Mã</th>
                            <th>Tên chương trình</th>
                            <th>Hạng áp dụng</th>
                            <th>Thời gian hiệu lực</th>
                            <th>Đơn tối thiểu</th>
                            <th>Ưu đãi (Quà/Giảm giá)</th>
                            <th>Người tạo</th>
                            <c:if test="${sessionScope.account.role == 'Admin'}">
                                <th class="text-center">Thao tác</th>
                            </c:if>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="p" items="${promoList}">
                            <tr>
                                <td class="ps-4 text-muted small">#${p.promoId}</td>
                                <td>
                                    <div class="promo-name">${p.promoName}</div>
                                    <c:if test="${p.active}">
                                        <span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill" style="font-size: 0.7rem;">Đang chạy</span>
                                    </c:if>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${p.targetLevel == 'Vàng'}"><span class="badge rounded-pill badge-vang">Vàng</span></c:when>
                                        <c:when test="${p.targetLevel == 'Bạc'}"><span class="badge rounded-pill badge-bac">Bạc</span></c:when>
                                        <c:when test="${p.targetLevel == 'Tất cả'}"><span class="badge rounded-pill badge-tatca">Tất cả</span></c:when>
                                        <c:otherwise><span class="badge rounded-pill badge-dong">Đồng</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <div class="small"><span class="text-secondary">Từ:</span> <fmt:formatDate value="${p.startDate}" pattern="dd/MM/yyyy"/></div>
                                    <div class="small"><span class="text-secondary">Đến:</span> <fmt:formatDate value="${p.endDate}" pattern="dd/MM/yyyy"/></div>
                                </td>
                                
                                <td>
                                    <c:choose>
                                        <c:when test="${p.minAmount > 0}">
                                            <span class="fw-bold text-danger"><fmt:formatNumber value="${p.minAmount}" pattern="#,###"/> đ</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-light text-secondary border">Không yêu cầu</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                
                                <td>
                                    <div class="text-dark fw-bold">${p.giftDescription}</div>
                                    <c:if test="${p.discountPercent > 0}">
                                        <span class="badge bg-danger mt-1"><i class="bi bi-tag-fill me-1"></i>Giảm ${p.discountPercent}%</span>
                                    </c:if>
                                </td>
                                
                                <td>${p.employeeName}</td>
                                
                                <c:if test="${sessionScope.account.role == 'Admin'}">
                                    <td class="text-center text-nowrap">
                                        <button type="button" class="btn btn-sm btn-outline-primary border-0 me-1 edit-btn" 
                                                data-id="${p.promoId}"
                                                data-name="${p.promoName}"
                                                data-level="${p.targetLevel}"
                                                data-start="${p.startDate}"
                                                data-end="${p.endDate}"
                                                data-gift="${p.giftDescription}"
                                                data-min="${p.minAmount}"
                                                data-discount="${p.discountPercent}"
                                                data-active="${p.active ? '1' : '0'}"
                                                title="Sửa">
                                            <i class="bi bi-pencil-square"></i>
                                        </button>
                                        <button class="btn btn-sm btn-outline-danger border-0" onclick="confirmDelete(${p.promoId})" title="Xóa">
                                            <i class="bi bi-trash3-fill"></i>
                                        </button>
                                    </td>
                                </c:if>
                            </tr>
                        </c:forEach>                        
                        <c:if test="${empty promoList}">
                            <tr>
                                <td colspan="${sessionScope.account.role == 'Admin' ? 8 : 7}" class="text-center py-5">
                                    <i class="bi bi-search text-muted" style="font-size: 3rem;"></i>
                                    <p class="text-muted mt-3">Không tìm thấy chương trình khuyến mại nào.</p>
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <%@include file="../common/footer.jspf" %>

    <c:if test="${sessionScope.account.role == 'Admin'}">
        <div class="modal fade" id="addPromoModal" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0 shadow-lg">
                    <form action="${pageContext.request.contextPath}/admin/orders" method="POST">
                        <input type="hidden" name="action" value="addPromo">
                        <div class="modal-header bg-primary text-white py-3">
                            <h5 class="modal-title fw-bold"><i class="bi bi-plus-circle me-2"></i>Thêm Khuyến Mại Mới</h5>
                            <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                        </div>
                        <div class="modal-body p-4">
                            <div class="mb-3">
                                <label class="form-label fw-bold small">Tên chương trình</label>
                                <input type="text" name="promoName" class="form-control" placeholder="Ví dụ: Tri ân khách hàng Vàng 2024" required>
                            </div>
                            
                            <div class="row mb-3">
                                <div class="col-6">
                                    <label class="form-label fw-bold small">Hạng áp dụng</label>
                                    <select name="targetLevel" class="form-select">
                                        <option value="Tất cả">Tất cả các hạng</option>
                                        <option value="Đồng">Hạng Đồng</option>
                                        <option value="Bạc">Hạng Bạc</option>
                                        <option value="Vàng">Hạng Vàng</option>
                                    </select>
                                </div>
                            </div>
                            
                            <div class="row mb-3">
                                <div class="col-6">
                                    <label class="form-label fw-bold small">Đơn tối thiểu (VNĐ)</label>
                                    <input type="number" name="minAmount" class="form-control text-danger fw-bold" value="0" min="0" required>
                                    <div class="form-text" style="font-size: 0.75rem;">Nhập 0 nếu tặng theo hạng.</div>
                                </div>
                                <div class="col-6">
                                    <label class="form-label fw-bold small">Phần trăm giảm (%)</label>
                                    <input type="number" name="discountPercent" class="form-control text-success fw-bold" value="0" min="0" max="100" required>
                                    <div class="form-text" style="font-size: 0.75rem;">Nhập 0 nếu chỉ tặng quà.</div>
                                </div>
                            </div>

                            <div class="row mb-3">
                                <div class="col-6">
                                    <label class="small fw-bold mb-1">Ngày bắt đầu</label>
                                    <input type="date" name="startDate" class="form-control" id="modalStartDate" required>
                                </div>
                                <div class="col-6">
                                    <label class="small fw-bold mb-1">Ngày kết thúc</label>
                                    <input type="date" name="endDate" class="form-control" id="modalEndDate" required>
                                </div>
                            </div>
                            <div class="mb-0">
                                <label class="form-label fw-bold small">Tên quà tặng/Mô tả</label>
                                <textarea name="giftDescription" class="form-control" rows="2" placeholder="Ví dụ: 1 bịch giấy ăn..." required></textarea>
                                <div class="form-text mt-1 text-danger"><i class="bi bi-info-circle me-1"></i>Nội dung này sẽ hiển thị lên hóa đơn khách hàng.</div>
                            </div>
                        </div>
                        <div class="modal-footer bg-light border-0">
                            <button type="button" class="btn btn-secondary px-4" data-bs-dismiss="modal">Đóng</button>
                            <button type="submit" class="btn btn-primary px-4 fw-bold">Lưu chương trình</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <div class="modal fade" id="editPromoModal" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0 shadow-lg">
                    <form action="${pageContext.request.contextPath}/admin/orders" method="POST">
                        <input type="hidden" name="action" value="updatePromo">
                        <div class="modal-header bg-primary text-white py-3">
                            <h5 class="modal-title fw-bold"><i class="bi bi-pencil-square me-2"></i>Cập Nhật Khuyến Mại</h5>
                            <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                        </div>
                        <div class="modal-body p-4">
                            <div class="mb-3">
                                <label class="form-label fw-bold small">Mã khuyến mại</label>
                                <input type="text" name="promoId" id="editPromoId" class="form-control bg-light" readonly>
                            </div>
                            <div class="mb-3">
                                <label class="form-label fw-bold small">Tên chương trình</label>
                                <input type="text" name="promoName" id="editPromoName" class="form-control" required>
                            </div>
                            <div class="row mb-3">
                                <div class="col-6">
                                    <label class="form-label fw-bold small">Hạng áp dụng</label>
                                    <select name="targetLevel" id="editTargetLevel" class="form-select">
                                        <option value="Tất cả">Tất cả các hạng</option>
                                        <option value="Đồng">Hạng Đồng</option>
                                        <option value="Bạc">Hạng Bạc</option>
                                        <option value="Vàng">Hạng Vàng</option>
                                    </select>
                                </div>
                                <div class="col-6">
                                    <label class="form-label fw-bold small">Trạng thái</label>
                                    <select name="active" id="editActive" class="form-select">
                                        <option value="1">Đang chạy</option>
                                        <option value="0">Tạm dừng/Kết thúc</option>
                                    </select>
                                </div>
                            </div>
                            
                            <div class="row mb-3">
                                <div class="col-6">
                                    <label class="form-label fw-bold small">Đơn tối thiểu (VNĐ)</label>
                                    <input type="number" name="minAmount" id="editMinAmount" class="form-control text-danger fw-bold" min="0" required>
                                </div>
                                <div class="col-6">
                                    <label class="form-label fw-bold small">Phần trăm giảm (%)</label>
                                    <input type="number" name="discountPercent" id="editDiscountPercent" class="form-control text-success fw-bold" min="0" max="100" required>
                                </div>
                            </div>

                            <div class="row mb-3">
                                <div class="col-6">
                                    <label class="small fw-bold mb-1">Ngày bắt đầu</label>
                                    <input type="date" name="startDate" id="editStartDate" class="form-control" required>
                                </div>
                                <div class="col-6">
                                    <label class="small fw-bold mb-1">Ngày kết thúc</label>
                                    <input type="date" name="endDate" id="editEndDate" class="form-control" required>
                                </div>
                            </div>
                            <div class="mb-0">
                                <label class="form-label fw-bold small">Tên quà tặng / Mô tả</label>
                                <textarea name="giftDescription" id="editGift" class="form-control" rows="2" required></textarea>
                            </div>
                        </div>
                        <div class="modal-footer bg-light border-0">
                            <button type="button" class="btn btn-secondary px-4" data-bs-dismiss="modal">Đóng</button>
                            <button type="submit" class="btn btn-primary px-4 fw-bold">Lưu thay đổi</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </c:if>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
    <script>
        document.addEventListener('DOMContentLoaded', function() {
            const today = new Date().toISOString().split('T')[0];
            const startInput = document.getElementById('modalStartDate');
            if(startInput) startInput.value = today;

            // Xử lý sự kiện click vào nút Sửa
            document.querySelectorAll('.edit-btn').forEach(button => {
                button.addEventListener('click', function() {
                    // Đổ dữ liệu vào Modal Sửa
                    document.getElementById('editPromoId').value = this.getAttribute('data-id');
                    document.getElementById('editPromoName').value = this.getAttribute('data-name');
                    document.getElementById('editTargetLevel').value = this.getAttribute('data-level');
                    document.getElementById('editStartDate').value = this.getAttribute('data-start');
                    document.getElementById('editEndDate').value = this.getAttribute('data-end');
                    document.getElementById('editGift').value = this.getAttribute('data-gift');
                    
                    // Gán 2 trường mới
                    document.getElementById('editMinAmount').value = this.getAttribute('data-min');
                    document.getElementById('editDiscountPercent').value = this.getAttribute('data-discount');
                    
                    document.getElementById('editActive').value = this.getAttribute('data-active');
                    
                    // Hiển thị Modal Sửa
                    var editModal = new bootstrap.Modal(document.getElementById('editPromoModal'));
                    editModal.show();
                });
            });
        });

        function confirmDelete(id) {
            Swal.fire({
                title: 'Xác nhận xóa?',
                text: "Chương trình sẽ bị gỡ bỏ vĩnh viễn!",
                icon: 'warning',
                showCancelButton: true,
                confirmButtonColor: '#dc3545',
                cancelButtonColor: '#6c757d',
                confirmButtonText: 'Đồng ý xóa',
                cancelButtonText: 'Hủy'
            }).then((result) => {
                if (result.isConfirmed) {
                    window.location.href = '${pageContext.request.contextPath}/admin/orders?action=deletePromo&id=' + id;
                }
            })
        }
    </script>
</body>
</html>