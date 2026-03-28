<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý Khuyến mãi - Nhà thuốc Vương Hương</title>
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
        .badge-kimcuong { background-color: #0dcaf0 !important; color: #000 !important; }
        
        .table thead { background-color: #f8f9fa; border-bottom: 2px solid #dee2e6; }
        .table th { font-weight: 600; text-transform: uppercase; font-size: 0.85rem; letter-spacing: 0.5px; }
        .promo-name { color: #2c3e50; font-weight: 600; }
        .gift-box { background-color: #fff3f3; color: #dc3545; padding: 4px 10px; border-radius: 6px; border: 1px dashed #dc3545; }
    </style>
</head>
<body class="d-flex flex-column">

    <%@include file="../common/header.jspf" %> 

    <div class="main-content">
        <div class="container">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h3 class="fw-bold text-primary mb-1">
                        <i class="bi bi-megaphone-fill me-2"></i>QUẢN LÝ KHUYẾN MÃI
                    </h3>
                    <p class="text-muted small mb-0">Thiết lập quà tặng ưu đãi theo hạng thành viên</p>
                </div>
                <button class="btn btn-success shadow-sm px-4 fw-bold" data-bs-toggle="modal" data-bs-target="#addPromoModal">
                    <i class="bi bi-plus-circle me-2"></i>THÊM CHƯƠNG TRÌNH
                </button>
            </div>

            <div class="filter-section shadow-sm p-4 mb-4">
                <form action="${pageContext.request.contextPath}/admin/orders" method="GET" class="row g-3 align-items-end">
                    <input type="hidden" name="action" value="promotions">
                    
                    <div class="col-md-4">
                        <label class="form-label small fw-bold text-secondary">Từ ngày áp dụng</label>
                        <div class="input-group">
                            <span class="input-group-text bg-white"><i class="bi bi-calendar-event"></i></span>
                            <input type="date" name="startDate" class="form-control" value="${param.startDate}">
                        </div>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-bold text-secondary">Đến ngày áp dụng</label>
                        <div class="input-group">
                            <span class="input-group-text bg-white"><i class="bi bi-calendar-check"></i></span>
                            <input type="date" name="endDate" class="form-control" value="${param.endDate}">
                        </div>
                    </div>
                    <div class="col-md-4 d-flex gap-2">
                        <button type="submit" class="btn btn-primary flex-grow-1 fw-bold">
                            <i class="bi bi-filter me-1"></i> LỌC DỮ LIỆU
                        </button>
                        <a href="${pageContext.request.contextPath}/admin/orders?action=promotions" class="btn btn-outline-secondary" title="Làm mới">
                            <i class="bi bi-arrow-clockwise"></i>
                        </a>
                    </div>
                </form>
            </div>

            <div class="table-container shadow-sm">
                <table class="table table-hover align-middle mb-0">
                    <thead>
                        <tr>
                            <th class="ps-4">Mã</th>
                            <th>Tên chương trình</th>
                            <th>Hạng áp dụng</th>
                            <th>Thời gian hiệu lực</th>
                            <th>Quà tặng ưu đãi</th>
                            <th>Người tạo</th>
                            <th class="text-center">Thao tác</th>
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
                                        <c:when test="${p.targetLevel == 'Kim cương'}"><span class="badge rounded-pill badge-kimcuong">Kim cương</span></c:when>
                                        <c:otherwise><span class="badge rounded-pill badge-dong">Đồng</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <div class="small"><span class="text-secondary">Từ:</span> ${p.startDate}</div>
                                    <div class="small"><span class="text-secondary">Đến:</span> ${p.endDate}</div>
                                </td>
                                <td>
                                    <span class="gift-box small fw-bold">
                                        <i class="bi bi-gift-fill me-1"></i> ${p.giftDescription}
                                    </span>
                                </td>
                                <td class="small text-muted">${p.creator}</td>
                                <td class="text-center">
                                    <button class="btn btn-sm btn-outline-danger border-0" onclick="confirmDelete(${p.promoId})" title="Xóa">
                                        <i class="bi bi-trash3-fill"></i>
                                    </button>
                                </td>
                            </tr>
                        </c:forEach>
                        
                        <c:if test="${empty promoList}">
                            <tr>
                                <td colspan="7" class="text-center py-5">
                                    <i class="bi bi-search text-muted" style="font-size: 3rem;"></i>
                                    <p class="text-muted mt-3">Không tìm thấy chương trình khuyến mãi nào.</p>
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <%@include file="../common/footer.jspf" %>

    <div class="modal fade" id="addPromoModal" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content border-0 shadow-lg">
                <form action="${pageContext.request.contextPath}/admin/orders" method="POST">
                    <input type="hidden" name="action" value="addPromo">
                    <div class="modal-header bg-primary text-white py-3">
                        <h5 class="modal-title fw-bold"><i class="bi bi-plus-circle me-2"></i>Thêm Khuyến Mãi Mới</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body p-4">
                        <div class="mb-3">
                            <label class="form-label fw-bold small">Tên chương trình</label>
                            <input type="text" name="promoName" class="form-control" placeholder="Ví dụ: Tri ân khách hàng Vàng 2024" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-bold small">Hạng áp dụng</label>
                            <select name="targetLevel" class="form-select">
                                <option value="Đồng">Hạng Đồng</option>
                                <option value="Bạc">Hạng Bạc</option>
                                <option value="Vàng">Hạng Vàng</option>
                                <option value="Kim cương">Hạng Kim cương</option>
                            </select>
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
                            <label class="form-label fw-bold small">Quà tặng ưu đãi</label>
                            <textarea name="giftDescription" class="form-control" rows="3" placeholder="Mô tả quà tặng hoặc voucher..." required></textarea>
                            <div class="form-text mt-2 text-danger"><i class="bi bi-info-circle me-1"></i>Nội dung này sẽ hiển thị khi bán hàng.</div>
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

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
    <script>
        document.addEventListener('DOMContentLoaded', function() {
            const today = new Date().toISOString().split('T')[0];
            const startInput = document.getElementById('modalStartDate');
            if(startInput) startInput.value = today;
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