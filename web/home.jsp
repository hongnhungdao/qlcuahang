<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Trang Chủ - Nhà thuốc Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    
    <style>
        body { background-color: #f4f7f6; font-family: 'Quicksand', sans-serif; }
        .filter-sidebar { background: white; border: 1px solid #eee; border-radius: 12px; padding: 25px; height: fit-content; box-shadow: 0 2px 10px rgba(0,0,0,0.03); }
        .filter-title { font-weight: 700; border-bottom: 2px solid #33cccc; padding-bottom: 10px; margin-bottom: 15px; }
        
        .category-list { list-style: none; padding: 0; margin-top: 15px; }
        .category-item { 
            padding: 10px 15px; border-radius: 8px; margin-bottom: 5px; 
            transition: 0.3s; text-decoration: none; display: block; 
            color: #555; font-size: 0.9rem; font-weight: 600;
        }
        .category-item:hover { background-color: #e0f7f7; color: #33cccc; }
        .category-item.active { background-color: #33cccc; color: white; }

        .product-card { background: white; border: 1px solid #f0f0f0; border-radius: 12px; padding: 12px; text-align: center; transition: 0.3s; height: 100%; display: flex; flex-direction: column; }
        .product-card:hover { transform: translateY(-5px); box-shadow: 0 8px 20px rgba(0,0,0,0.1); }
        .product-img { width: 100%; height: 160px; object-fit: contain; margin-bottom: 15px; }
        .product-name { font-weight: 600; font-size: 0.9rem; color: #333; margin-bottom: 8px; height: 40px; overflow: hidden; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; }
        .product-price { color: #007bff; font-weight: 700; font-size: 1.05rem; margin-top: auto; margin-bottom: 12px; }
        .btn-buy { background-color: #007bff; color: white; border-radius: 6px; padding: 7px 0; border: none; text-decoration: none; display: block; width: 100%; transition: 0.3s; font-weight: 600; text-align: center; }
        .btn-buy:hover { background-color: #0056b3; color: white; }
    </style>
</head>
<body>

    <%@include file="common/header.jspf" %>

    <div class="container-fluid mt-4 px-4">
        
        <%-- Thông báo thành công --%>
        <c:if test="${not empty mess}">
            <div id="success-alert" class="alert alert-success shadow-sm border-0 d-flex align-items-center alert-dismissible fade show" role="alert" 
                 style="background-color: #d4edda; color: #155724; border-radius: 12px; margin-bottom: 25px;">
                <i class="fa-solid fa-circle-check me-2" style="font-size: 1.2rem;"></i>
                <div class="fw-bold">${mess}</div>
                <button type="button" class="btn-close ms-auto" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:if>

        <div class="row g-3">
            <%-- BỘ LỌC BÊN TRÁI --%>
            <div class="col-md-4 col-lg-3 mb-4">
                <div class="filter-sidebar">
                    <h6 class="filter-title text-uppercase">Bộ lọc nâng cao</h6>
                    
                    <p class="fw-bold small mb-2">Giá bán</p>
                    <form id="filterForm" action="${pageContext.request.contextPath}/home" method="get">
                        <%-- GIỮ LẠI CID KHI LỌC GIÁ --%>
                        <input type="hidden" name="cid" value="${activeCID}">
                        
                        <div class="form-check mb-2 small">
                            <input class="form-check-input" type="radio" name="priceRange" id="p1" value="all" 
                                   ${activePrice == 'all' || activePrice == null ? 'checked' : ''} onchange="this.form.submit()">
                            <label class="form-check-label" for="p1">Tất cả</label>
                        </div>
                        <div class="form-check mb-2 small">
                            <input class="form-check-input" type="radio" name="priceRange" id="p2" value="under100" 
                                   ${activePrice == 'under100' ? 'checked' : ''} onchange="this.form.submit()">
                            <label class="form-check-label" for="p2">Dưới 100.000 VND</label>
                        </div>
                        <div class="form-check mb-2 small">
                            <input class="form-check-input" type="radio" name="priceRange" id="p3" value="100to300" 
                                   ${activePrice == '100to300' ? 'checked' : ''} onchange="this.form.submit()">
                            <label class="form-check-label" for="p3">100.000 - 300.000 VND</label>
                        </div>
                        <div class="form-check mb-2 small">
                            <input class="form-check-input" type="radio" name="priceRange" id="p4" value="above300" 
                                   ${activePrice == 'above300' ? 'checked' : ''} onchange="this.form.submit()">
                            <label class="form-check-label" for="p4">Trên 300.000 VND</label>
                        </div>
                    </form>

                    <p class="fw-bold small mt-4 mb-2">Danh mục thuốc</p>
                    <div class="category-list">
                        <%-- Link Tất cả danh mục --%>
                        <a href="${pageContext.request.contextPath}/home?priceRange=${activePrice}" 
                           class="category-item ${empty activeCID ? 'active' : ''}">
                             Tất cả danh mục
                        </a>
                        <c:forEach items="${categoryList}" var="c">
                            <a href="${pageContext.request.contextPath}/home?cid=${c.id}&priceRange=${activePrice}" 
                               class="category-item ${activeCID == c.id ? 'active' : ''}">
                                <i class="fa-solid fa-chevron-right small me-2" style="font-size: 0.7rem;"></i> ${c.name}
                            </a>
                        </c:forEach>
                    </div>
                </div>
            </div>

            <%-- DANH SÁCH SẢN PHẨM --%>
            <div class="col-md-8 col-lg-9">
                <div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-4 g-3">
                    <c:forEach var="item" items="${productList}">
                        <div class="col">
                            <div class="product-card shadow-sm">
                                <%-- Đường dẫn ảnh sản phẩm --%>
                                <img src="${pageContext.request.contextPath}/img/${item.image}" class="product-img" alt="${item.name}">
                                <div class="product-name">${item.name}</div>
                                <div class="product-price">
                                    <fmt:formatNumber value="${item.price}" pattern="#,###" /> VND / ${item.unit}
                                </div>
                                <%-- Link xem chi tiết --%>
                                <a href="${pageContext.request.contextPath}/product?action=detail&id=${item.id}" class="btn-buy">Xem chi tiết</a>
                            </div>
                        </div>
                    </c:forEach>
                </div>
                
                <%-- Trường hợp không có sản phẩm --%>
                <c:if test="${empty productList}">
                    <div class="text-center mt-5 py-5 bg-white rounded-3 shadow-sm">
                        <img src="${pageContext.request.contextPath}/img/no-product.png" width="100" class="mb-3 opacity-50">
                        <p class="text-muted">Không tìm thấy sản phẩm nào phù hợp với bộ lọc.</p>
                        <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-success btn-sm mt-2">Xóa tất cả bộ lọc</a>
                    </div>
                </c:if>
            </div>
        </div>
    </div>

    <%@include file="common/footer.jspf" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Tự động đóng thông báo sau 4 giây
        window.setTimeout(function() {
            var alertElement = document.getElementById("success-alert");
            if (alertElement) {
                var bsAlert = new bootstrap.Alert(alertElement);
                bsAlert.close();
            }
        }, 4000);
    </script>
</body>
</html>