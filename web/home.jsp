<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Trang chủ - Nhà thuốc Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@600;700;800&display=swap" rel="stylesheet">
    
    <style>
        body { background-color: #f4f7f6; font-family: 'Quicksand', sans-serif; }
        .product-card { border: none; border-radius: 12px; transition: 0.3s; box-shadow: 0 2px 10px rgba(0,0,0,0.05); background: #fff; }
        .product-card:hover { transform: translateY(-5px); box-shadow: 0 8px 20px rgba(0,0,0,0.1); }
        .product-img { height: 160px; object-fit: contain; padding: 15px; width: 100%; }
        .price-text { color: #d32f2f; font-weight: 800; font-size: 1.1rem; }
        .sidebar-filter { background: white; border-radius: 12px; padding: 20px; position: sticky; top: 20px; }
        .card-title { height: 45px; overflow: hidden; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; font-size: 0.9rem; color: #333; margin-bottom: 10px; }
        .btn-detail { background-color: #33cccc; color: white; border: none; font-weight: 700; border-radius: 8px; transition: 0.3s; }
        .btn-detail:hover { background-color: #2bbbb3; color: white; }
    </style>
</head>
<body>

    <%@include file="/common/header.jspf" %>

    <div class="container-fluid mt-4 px-4">
        <div class="row">
            <div class="col-md-2">
                <div class="sidebar-filter shadow-sm">
                    <h6 class="fw-bold text-success mb-3 border-bottom pb-2">
                        <i class="fa-solid fa-filter me-2"></i>BỘ LỌC
                    </h6>
                    <form action="home" method="GET">
                        <div class="mb-4">
                            <label class="small fw-bold text-muted mb-2">DANH MỤC THUỐC</label>
                            <select name="cid" class="form-select form-select-sm" onchange="this.form.submit()">
                                <option value="0">Tất cả sản phẩm</option>
                                <c:forEach items="${listC}" var="c">
                                    <option value="${c.id}" ${selectedCid == c.id ? 'selected' : ''}>${c.name}</option>
                                </c:forEach>
                            </select>
                        </div>
                        
                        <div class="mb-3">
                            <label class="small fw-bold text-muted mb-2">KHOẢNG GIÁ</label>
                            <c:forEach var="i" begin="0" end="3">
                                <div class="form-check mb-2">
                                    <input class="form-check-input" type="radio" name="price" value="${i}" 
                                           ${(selectedPrice == i || (empty selectedPrice && i==0)) ? 'checked' : ''} onchange="this.form.submit()">
                                    <label class="form-check-label small">
                                        <c:choose>
                                            <c:when test="${i==0}">Tất cả mức giá</c:when>
                                            <c:when test="${i==1}">Dưới 100.000đ</c:when>
                                            <c:when test="${i==2}">100.000đ - 500.000đ</c:when>
                                            <c:when test="${i==3}">Trên 500.000đ</c:when>
                                        </c:choose>
                                    </label>
                                </div>
                            </c:forEach>
                        </div>
                        <a href="home" class="btn btn-sm btn-light w-100 mt-3 text-muted" style="font-size: 0.7rem;">XÓA TẤT CẢ</a>
                    </form>
                </div>
            </div>

            <div class="col-md-10">
                <div class="row row-cols-1 row-cols-sm-2 row-cols-md-4 g-4">
                    
                    <c:forEach items="${listP}" var="p">
                        <div class="col">
                            <div class="card h-100 product-card">
                                <div class="position-relative">
                                    <img src="img/${p.image}" class="card-img-top product-img" alt="${p.name}">
                                </div>
                                <div class="card-body d-flex flex-column text-center">
                                    <h6 class="card-title fw-bold">${p.name}</h6>
                                    <p class="text-muted small mb-2">Đơn vị: ${p.unit}</p>
                                    
                                    <div class="mt-auto">
                                        <p class="price-text mb-3">
                                            <fmt:formatNumber value="${p.price}" type="number" /> đ
                                        </p>
                                        <a href="detail?id=${p.id}" class="btn btn-sm btn-detail w-100">
                                            <i class="fa-solid fa-eye me-1"></i> Xem chi tiết
                                        </a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </c:forEach>

                </div>

                <c:if test="${empty listP}">
                    <div class="text-center mt-5 py-5">
                        <i class="fa-solid fa-box-open fa-3x text-muted mb-3"></i>
                        <h5 class="text-muted">Rất tiếc, không tìm thấy loại thuốc nào phù hợp.</h5>
                        <a href="home" class="btn btn-success btn-sm mt-2">Xem tất cả thuốc</a>
                    </div>
                </c:if>
            </div>
        </div>
    </div>
    <%@include file="/common/footer.jspf" %>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>