<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Quản lý Tư vấn AI - Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css">
    <style>
        /* GIỮ NGUYÊN STYLE ĐÃ TỐI ƯU */
        .img-preview {
            width: 45px;
            height: 45px;
            object-fit: cover;
            border-radius: 8px;
            cursor: pointer;
            border: 1px solid #dee2e6;
            transition: all 0.2s;
        }
        .img-preview:hover {
            transform: scale(1.15);
            box-shadow: 0 4px 10px rgba(0,0,0,0.15);
        }
        .table th { font-weight: 700; color: #444; vertical-align: middle; }
        .text-italic { font-style: italic; }
        
        .question-text {
            max-width: 220px;
            word-wrap: break-word;
            white-space: normal;
        }
        .answer-text {
            max-width: 250px;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            display: inline-block;
        }
    </style>
</head>

<body class="bg-light">
    <%@include file="../common/header.jspf" %>
    
    <div class="container-fluid px-5 mt-5">
        <div class="row justify-content-center">
            <div class="col-12 col-xl-10">
                <div class="card shadow-sm border-0" style="border-radius: 15px;">
                    <div class="card-header text-white d-flex justify-content-between align-items-center py-3" 
     style="border-radius: 15px 15px 0 0; background-color: #33cccc;">
                        <h5 class="mb-0 fw-bold">Lịch sử tư vấn AI</h5>
                        <a href="ConsultationServlet?action=cleanup" class="btn btn-warning btn-sm fw-bold rounded-pill px-3" 
                           onclick="return confirm('Xóa dữ liệu cũ để giải phóng bộ nhớ?')">
                           <i class="bi bi-trash3 me-1"></i> Dọn dẹp dữ liệu
                        </a>
                    </div>
                    
                    <div class="card-body p-0">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th style="width: 8%">Mã TV</th>
                                        <th style="width: 12%">Nhân viên</th>
                                        <th style="width: 10%">Ảnh chụp</th>
                                        <th style="width: 28%">Nội dung hỏi</th>
                                        <th style="width: 28%">Nội dung tư vấn</th>
                                        <th style="width: 10%">Thời gian</th>
                                        <th style="width: 4%" class="text-center">Xóa</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${consultations}" var="item">
                                        <tr>
                                            <td>${item.id}</td>
                                            
                                            <td><i class="bi bi-person me-1"></i>${item.employeeId}</td>
                                            
                                            <td>
                                                <c:choose>
                                                    <c:when test="${not empty item.image}">
                                                        <img src="${item.image}" class="img-preview" 
                                                             alt="Drug Photo" 
                                                             onclick="zoomImage('${item.image}')">
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="text-muted small text-italic">Không có ảnh</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            
                                            <td><div class="question-text small text-dark">${item.question}</div></td>
                                            
                                            <td>
                                                <div class="answer-text text-muted small" title="${item.answer}">
                                                    ${item.answer}
                                                </div>
                                            </td>
                                            
                                            <td><small class="text-nowrap">${item.createdAt}</small></td>
                                            <td class="text-center">
                                                <a href="ConsultationServlet?action=delete&id=${item.id}" 
                                                   class="btn btn-link text-danger p-0 fs-5"
                                                   onclick="return confirm('Xóa bản ghi này?')">
                                                   <i class="bi bi-trash3-fill"></i>
                                                </a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>

                        <c:if test="${empty consultations}">
                            <div class="text-center py-5">
                                <i class="bi bi-inbox text-muted" style="font-size: 2.5rem;"></i>
                                <p class="text-muted mt-2">Chưa có dữ liệu tư vấn nào được ghi lại.</p>
                            </div>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <div class="modal fade" id="imageZoomModal" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered modal-lg">
            <div class="modal-content bg-transparent border-0">
                <div class="modal-body p-0 text-center position-relative">
                    <img id="zoomedImg" src="" class="img-fluid rounded shadow-lg" style="max-height: 85vh;">
                    <button type="button" class="btn-close btn-close-white position-absolute top-0 end-0 m-3" data-bs-dismiss="modal"></button>
                </div>
            </div>
        </div>
    </div>

    <%@include file="../common/footer.jspf" %>
    
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        function zoomImage(src) {
            document.getElementById('zoomedImg').src = src;
            new bootstrap.Modal(document.getElementById('imageZoomModal')).show();
        }
    </script>
</body>
</html>