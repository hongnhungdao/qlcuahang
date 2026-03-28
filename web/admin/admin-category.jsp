<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Quản Lý Danh Mục - Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@500;600;700;800&display=swap" rel="stylesheet">
    <style>
        body { background-color: #f8f9fa; font-family: 'Quicksand', sans-serif; }
        .main-container { max-width: 1200px; margin: 10px auto 50px; padding: 30px; background: white; border-radius: 15px; box-shadow: 0 0 15px rgba(0,0,0,0.05); }
        .search-bar { background: white; border-radius: 50px; padding: 5px 10px; border: 1px solid #33cccc; max-width: 700px; margin: 20px auto; }
        .search-input { border: none !important; box-shadow: none !important; }
        .btn-search { border-radius: 40px !important; background-color: #33cccc !important; border: none !important; padding: 8px 25px !important; color: white; font-weight: bold; }
        .table-custom td { padding: 8px 15px !important; font-size: 0.85rem !important; font-weight: 500; color: #555; vertical-align: middle; border-bottom: 1px solid #f2f2f2; }
        .table-dark th { font-weight: 700; text-transform: uppercase; font-size: 0.85rem; padding: 12px !important; }
        .btn-action-edit { background-color: #ffc107 !important; color: #000 !important; border: none !important; border-radius: 8px !important; padding: 4px 12px !important; font-weight: 700 !important; font-size: 0.75rem !important; }
        .btn-action-delete { background-color: #dc3545 !important; color: #fff !important; border: none !important; border-radius: 8px !important; padding: 4px 12px !important; font-weight: 700 !important; font-size: 0.75rem !important; }
        .alert-toast { position: fixed; top: 20px; right: 20px; z-index: 9999; min-width: 300px; border-radius: 10px; }
    </style>
</head>
<body>
    <%@include file="../common/header.jspf" %>
    <div class="container">
        
        <%-- THÔNG BÁO --%>
        <c:if test="${not empty sessionScope.message}">
            <div id="toast-msg" class="alert alert-${sessionScope.msgType} alert-dismissible fade show shadow-sm fw-bold alert-toast" role="alert">
                <i class="fa-solid fa-circle-check me-2"></i> ${sessionScope.message}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
            <c:remove var="message" scope="session" /><c:remove var="msgType" scope="session" />
            <script>
                setTimeout(() => {
                    let msg = document.getElementById('toast-msg');
                    if(msg) { msg.classList.remove('show'); setTimeout(() => msg.remove(), 500); }
                }, 3000);
            </script>
        </c:if>

        <%-- TÌM KIẾM --%>
        <form action="${pageContext.request.contextPath}/category-manager" method="GET">
            <input type="hidden" name="action" value="list">
            <div class="search-bar shadow-sm input-group">
                <span class="input-group-text bg-transparent border-0"><i class="fa-solid fa-magnifying-glass text-muted"></i></span>
                <input type="text" name="keyword" class="form-control search-input" placeholder="Tìm nhanh danh mục..." value="${param.keyword}">
                <button type="submit" class="btn btn-search">Tìm kiếm</button>
            </div>
        </form>

        <div class="main-container">
            <h3 class="text-center text-success fw-bold mb-4">DANH SÁCH DANH MỤC THUỐC</h3>
            <button class="btn btn-dark btn-sm fw-bold px-3 mb-3" data-bs-toggle="modal" data-bs-target="#addCategoryModal" style="border-radius: 8px;"><i class="fa-solid fa-circle-plus"></i> Thêm danh mục</button>
            
            <table class="table table-custom table-hover align-middle shadow-sm text-center">
                <thead class="table-dark">
                    <tr>
                        <th width="10%">Mã DM</th>
                        <th width="20%" class="text-start ps-4">Tên Loại Danh Mục</th>
                        <th width="15%">Tỉ lệ (%)</th>
                        <th width="25%" class="text-start">Công dụng/Mô tả</th> <%-- CỘT MỚI --%>
                        <th width="30%">Hành Động</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="c" items="${categoryList}">
                        <tr>
                            <td>${c.id}</td>
                            <td class="text-start ps-4 fw-bold text-dark">${c.name}</td>
                            <td class="fw-bold text-primary">${c.profitMargin}%</td>
                            <td class="text-start small text-muted">${c.description}</td> <%-- HIỂN THỊ MÔ TẢ --%>
                            <td>
                                <button class="btn btn-action-edit me-2" 
                                        data-bs-toggle="modal" 
                                        data-bs-target="#editCategoryModal"
                                        onclick="loadCategoryData('${c.id}', '${c.name}', '${c.profitMargin}', '${c.description}')">
                                    <i class="fa-solid fa-user-pen me-1"></i> Sửa
                                </button>
                                <a href="${pageContext.request.contextPath}/category-manager?action=delete&id=${c.id}" 
                                   class="btn btn-action-delete" 
                                   onclick="return confirm('Xóa danh mục?')"><i class="fa-solid fa-trash-can me-1"></i> Xóa</a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <%-- MODAL THÊM --%>
    <div class="modal fade" id="addCategoryModal" tabindex="-1">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content" style="border-radius: 15px;">
                <form action="${pageContext.request.contextPath}/category-manager" method="POST">
                    <input type="hidden" name="action" value="add">
                    <div class="modal-header border-0">
                        <h5 class="modal-title fw-bold text-success w-100 text-center">THÊM DANH MỤC MỚI</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="fw-bold small mb-1">Mã danh mục</label>
                            <input type="text" name="id" class="form-control" required>
                        </div>
                        <div class="mb-3">
                            <label class="fw-bold small mb-1">Tên loại danh mục</label>
                            <input type="text" name="name" class="form-control" required>
                        </div>
                        <div class="mb-3">
                            <label class="fw-bold small mb-1">Tỉ lệ lợi nhuận (%)</label>
                            <input type="number" name="profitMargin" class="form-control" required min="0">
                        </div>
                        <div class="mb-3">
                            <label class="fw-bold small mb-1">Mô tả</label>
                            <textarea name="description" class="form-control" rows="3"></textarea>
                        </div>
                    </div>
                    <div class="modal-footer border-0">
                        <button type="submit" class="btn btn-success btn-sm fw-bold px-4 text-white">Lưu danh mục</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <%-- MODAL SỬA --%>
    <div class="modal fade" id="editCategoryModal" tabindex="-1">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content" style="border-radius: 15px;">
                <form action="${pageContext.request.contextPath}/category-manager" method="POST">
                    <input type="hidden" name="action" value="update">
                    <div class="modal-header border-0">
                        <h5 class="modal-title fw-bold text-success w-100 text-center">CẬP NHẬT DANH MỤC</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="fw-bold small mb-1 text-muted">Mã danh mục (Không sửa)</label>
                            <input type="text" name="id" id="edit_id" class="form-control bg-light" readonly>
                        </div>
                        <div class="mb-3">
                            <label class="fw-bold small mb-1">Tên loại danh mục</label>
                            <input type="text" name="name" id="edit_name" class="form-control" required>
                        </div>
                        <div class="mb-3">
                            <label class="fw-bold small mb-1">Tỉ lệ lợi nhuận (%)</label>
                            <input type="number" name="profitMargin" id="edit_margin" class="form-control" required min="0">
                        </div>
                        <div class="mb-3">
                            <label class="fw-bold small mb-1">Công dụng/Mô tả</label>
                            <textarea name="description" id="edit_desc" class="form-control" rows="3"></textarea>
                        </div>
                    </div>
                    <div class="modal-footer border-0">
                        <button type="submit" class="btn btn-success btn-sm fw-bold px-4 text-white">Lưu thay đổi</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <%@include file="../common/footer.jspf" %>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        function loadCategoryData(id, name, margin, desc) {
            document.getElementById('edit_id').value = id;
            document.getElementById('edit_name').value = name;
            document.getElementById('edit_margin').value = margin;
            document.getElementById('edit_desc').value = desc;
        }
    </script>
</body>
</html>