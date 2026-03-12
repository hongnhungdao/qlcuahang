<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Chương trình Khuyến mãi - Nhà thuốc Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
    
    <style>
        /* Tùy chỉnh nhẹ để khớp với mô típ chung */
        .main-content { min-height: 80vh; background-color: #f8f9fa; padding-top: 20px; padding-bottom: 50px; }
        .filter-section { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.05); margin-bottom: 25px; }
        .table-container { background: white; border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); overflow: hidden; }
        .table thead { background-color: #e9ecef; }
        .badge-vang { background-color: #ffc107; color: #000; }
        .badge-bac { background-color: #ced4da; color: #000; }
        .badge-dong { background-color: #d9822b; color: #fff; }
        footer { background: #343a40; color: white; padding: 20px 0; margin-top: auto; }
    </style>
</head>
<body class="d-flex flex-column">

    <%@include file="../common/header.jspf" %> 

    <div class="main-content">
        <div class="container">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <h3 class="fw-bold text-primary"><i class="bi bi-megaphone-fill"></i> QUẢN LÝ KHUYẾN MÃI</h3>
                <button class="btn btn-success fw-bold" data-bs-toggle="modal" data-bs-target="#addPromoModal">
                    <i class="bi bi-plus-lg"></i> THÊM CHƯƠNG TRÌNH
                </button>
            </div>

            <div class="filter-section shadow-sm">
                <form action="${pageContext.request.contextPath}/admin/orders" method="GET" class="row align-items-end">
                    <input type="hidden" name="action" value="promotions">
                    <div class="col-md-4">
                        <label class="form-label small fw-bold">Từ ngày áp dụng</label>
                        <input type="date" name="startDate" class="form-control" value="${param.startDate}">
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-bold">Đến ngày áp dụng</label>
                        <input type="date" name="endDate" class="form-control" value="${param.endDate}">
                    </div>
                    <div class="col-md-4">
                        <button type="submit" class="btn btn-primary px-4 me-2">
                            <i class="bi bi-search"></i> Tra cứu
                        </button>
                        <a href="${pageContext.request.contextPath}/admin/orders?action=promotions" class="btn btn-outline-secondary">
                            Làm mới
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
                            <th>Hiệu lực</th>
                            <th>Quà tặng ưu đãi</th>
                            <th>Người tạo</th>
                            <th class="text-center">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="p" items="${promoList}">
                            <tr>
                                <td class="ps-4 text-muted small">#${p.promoId}</td>
                                <td class="fw-bold text-dark">${p.promoName}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${p.targetLevel == 'Vang'}"><span class="badge badge-vang">Vàng</span></c:when>
                                        <c:when test="${p.targetLevel == 'Bac'}"><span class="badge badge-bac">Bạc</span></c:when>
                                        <c:otherwise><span class="badge badge-dong">Đồng</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <span class="small">${p.startDate}</span> <i class="bi bi-arrow-right mx-1"></i> <span class="small">${p.endDate}</span>
                                </td>
                                <td class="text-success fw-bold">
                                    <i class="bi bi-gift-fill text-danger me-1"></i> ${p.giftDescription}
                                </td>
                                <td class="small">${p.creator}</td>
                                <td class="text-center">
                                    <button class="btn btn-sm btn-outline-danger" onclick="confirmDelete(${p.promoId})">
                                        <i class="bi bi-trash"></i>
                                    </button>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty promoList}">
                            <tr>
                                <td colspan="7" class="text-center py-5 text-muted">Không tìm thấy chương trình khuyến mãi nào.</td>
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
            <div class="modal-content border-0 shadow">
                <form action="${pageContext.request.contextPath}/admin/orders" method="POST">
                    <input type="hidden" name="action" value="addPromo">
                    <div class="modal-header bg-primary text-white">
                        <h5 class="modal-title fw-bold">Thêm Khuyến Mãi Mới</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body p-4">
                        <div class="mb-3">
                            <label class="form-label fw-bold">Tên chương trình</label>
                            <input type="text" name="promoName" class="form-control" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-bold">Hạng áp dụng</label>
                            <select name="targetLevel" class="form-select">
                                <option value="Dong">Hạng Đồng</option>
                                <option value="Bac">Hạng Bạc</option>
                                <option value="Vang">Hạng Vàng</option>
                            </select>
                        </div>
                        <div class="row mb-3">
                            <div class="col-6">
                                <label class="small fw-bold">Ngày bắt đầu</label>
                                <input type="date" name="startDate" class="form-control" required>
                            </div>
                            <div class="col-6">
                                <label class="small fw-bold">Ngày kết thúc</label>
                                <input type="date" name="endDate" class="form-control" required>
                            </div>
                        </div>
                        <div class="mb-0">
                            <label class="form-label fw-bold">Quà tặng (Nội dung hiển thị cho khách)</label>
                            <textarea name="giftDescription" class="form-control" rows="2" required></textarea>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-light" data-bs-dismiss="modal">Hủy</button>
                        <button type="submit" class="btn btn-primary px-4">Lưu chương trình</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
    <script>
        function confirmDelete(id) {
            Swal.fire({
                title: 'Xóa chương trình?',
                text: "Dữ liệu khuyến mãi này sẽ bị xóa vĩnh viễn.",
                icon: 'warning',
                showCancelButton: true,
                confirmButtonColor: '#d33',
                confirmButtonText: 'Đồng ý xóa'
            }).then((result) => {
                if (result.isConfirmed) {
                    window.location.href = '${pageContext.request.contextPath}/admin/orders?action=deletePromo&id=' + id;
                }
            })
        }
    </script>
</body>
</html>