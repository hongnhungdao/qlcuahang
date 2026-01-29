<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Trang Chủ - Nhà thuốc Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@400;600;700&display=swap" rel="stylesheet">
    <style>
        body { background-color: #f4f7f6; font-family: 'Quicksand', sans-serif; }
        
        /* Làm rộng ô bộ lọc và thêm chút đổ bóng cho sang */
        .filter-sidebar {
            background: white; border: 1px solid #eee; border-radius: 12px;
            padding: 25px; height: fit-content; box-shadow: 0 2px 10px rgba(0,0,0,0.03);
        }
        .filter-title { font-weight: 700; border-bottom: 2px solid #33cccc; padding-bottom: 10px; margin-bottom: 15px; }

        .product-card {
            background: white; border: 1px solid #f0f0f0; border-radius: 12px;
            padding: 12px; text-align: center; transition: 0.3s;
            height: 100%; display: flex; flex-direction: column;
        }
        .product-card:hover { transform: translateY(-5px); box-shadow: 0 8px 20px rgba(0,0,0,0.1); }
        
        .product-img {
            width: 100%; height: 160px; object-fit: contain; margin-bottom: 15px;
        }
        .product-name {
            font-weight: 600; font-size: 0.9rem; color: #333;
            margin-bottom: 8px; height: 40px; overflow: hidden;
            display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical;
        }
        .product-price {
            color: #007bff; font-weight: 700; font-size: 1.05rem;
            margin-top: auto; margin-bottom: 12px;
        }

        .btn-buy {
            background-color: #007bff; color: white; border-radius: 6px;
            padding: 7px 0; border: none; text-decoration: none;
            display: block; width: 100%; transition: 0.3s; font-weight: 600;
        }
        .btn-buy:hover { background-color: #0056b3; color: white; }
        
        
    </style>
</head>
<body>

    <%@include file="header.jspf" %>

    
    <div class="container-fluid mt-4 px-4">
        <div class="row g-3">
            <div class="col-md-4 col-lg-3 mb-4">
                <div class="filter-sidebar">
                    <h6 class="filter-title text-uppercase">Bộ lọc nâng cao</h6>
                    <p class="fw-bold small mb-3">Giá bán</p>
                    <div class="form-check mb-2 small">
                        <input class="form-check-input" type="radio" name="price" id="p1" checked>
                        <label class="form-check-label" for="p1">Tất cả</label>
                    </div>
                    <div class="form-check mb-2 small">
                        <input class="form-check-input" type="radio" name="price" id="p2">
                        <label class="form-check-label" for="p2">Dưới 100.000 VND</label>
                    </div>
                    <div class="form-check mb-2 small">
                        <input class="form-check-input" type="radio" name="price" id="p3">
                        <label class="form-check-label" for="p3">100.000 VND - 300.000 VND</label>
                    </div>
                    <div class="form-check mb-2 small">
                        <input class="form-check-input" type="radio" name="price" id="p4">
                        <label class="form-check-label" for="p4">Trên 300.000 VND</label>
                    </div>
                </div>
            </div>

            <div class="col-md-8 col-lg-9">
                <div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-4 g-3">
                    <c:forEach var="item" items="${productList}">
                        <div class="col">
                            <div class="product-card shadow-sm">
                                <img src="${pageContext.request.contextPath}/img/${item.image}" class="product-img" alt="${item.name}">
                                <div class="product-name">${item.name}</div>
                                <div class="product-price">
                                    <fmt:formatNumber value="${item.price}" pattern="#,###" /> VND / ${item.unit}
                                </div>
                                <a href="detail?id=${item.id}" class="btn-buy">Chọn mua</a>
                            </div>
                        </div>
                    </c:forEach>
                </div>
                
                <c:if test="${empty productList}">
                    <div class="text-center mt-5 py-5 bg-white rounded-3 shadow-sm">
                        <p class="text-muted">Không tìm thấy sản phẩm nào phù hợp.</p>
                    </div>
                </c:if>
            </div>
        </div>
    </div>

    <%@include file="footer.jspf" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>