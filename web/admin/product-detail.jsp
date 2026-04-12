<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>${p.name} - Nhà thuốc Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@400;600;700&display=swap" rel="stylesheet">
    <style>
        body { background-color: #f4f7f6; font-family: 'Quicksand', sans-serif; }
        
        /* Cập nhật detail-card: Bóp gọn chiều rộng và căn giữa */
        .detail-card { 
            background: white; 
            border-radius: 15px; 
            padding: 30px; 
            margin: 30px auto; /* Căn giữa khung trắng */
            max-width: 1000px;  /* Giới hạn chiều rộng khung */
            box-shadow: 0 10px 30px rgba(0,0,0,0.05); 
            border: none;
        }
        
        /* Chỉnh lại Breadcrumb cho khớp với chiều rộng khung */
        .breadcrumb-container {
            max-width: 1000px;
            margin: 20px auto 0;
        }

        .product-img-large { 
            width: 100%; 
            max-height: 320px; /* Nhỏ lại một chút nữa cho thanh thoát */
            object-fit: contain; 
        }
        
        .product-name-title { font-size: 2rem; font-weight: 700; color: #2e7d32; margin-bottom: 8px; }
        .price-text { font-size: 1.7rem; color: #ff3333; font-weight: 800; margin: 10px 0; }

        .info-section-title { 
            font-weight: 700; color: #2e7d32; border-left: 4px solid #33cccc; 
            padding-left: 12px; margin-top: 20px; margin-bottom: 8px; 
            text-transform: uppercase; font-size: 0.95rem;
        }
        
        .info-content { line-height: 1.6; color: #444; white-space: pre-line; padding-left: 15px; font-size: 0.95rem; }
        .breadcrumb-item a { text-decoration: none; color: #33cccc; font-weight: 600; }
    </style>
</head>
<body>
    <%@include file="../common/header.jspf" %>

    <div class="container">
        <div class="breadcrumb-container">
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb">
                    <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
                    <li class="breadcrumb-item active">${p.name}</li>
                </ol>
            </nav>
        </div>

        <div class="detail-card">
            <div class="row align-items-start">
                <%-- Căn lại ảnh (4/12) và chữ (8/12) --%>
                <div class="col-md-4 text-center p-3 border-end">
                    <img src="${pageContext.request.contextPath}/img/${p.image}" class="product-img-large" alt="${p.name}">
                </div>

                <div class="col-md-8 ps-md-5">
                    <h1 class="product-name-title">${p.name}</h1>
                    <p class="text-muted mb-2">
                        Mã: <strong>${p.id}</strong> <span class="mx-2">|</span> Quy cách: <strong>${p.unit}</strong>
                    </p>
                    
                    <div class="price-text">
                        <fmt:formatNumber value="${p.price}" pattern="#,###" /> VND / ${p.unit}
                    </div>

                    <div class="info-section-title"><i class="fa-solid fa-flask-vial me-2"></i> Thành phần</div>
                    <div class="info-content">${p.ingredient}</div>

                    <div class="info-section-title"><i class="fa-solid fa-pills me-2"></i> Mô tả công dụng</div>
                    <div class="info-content">${p.description}</div>

                    <div class="info-section-title"><i class="fa-solid fa-clipboard-list me-2"></i> Cách dùng & Liều dùng</div>
                    <div class="info-content" style="white-space: pre-line;">${p.usage}</div>
                    
                    <div class="mt-4 pt-3 border-top">
                        <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-secondary btn-sm fw-bold">
                            <i class="fa-solid fa-arrow-left me-1"></i> Quay lại
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <%@include file="../common/footer.jspf" %>
</body>
</html>