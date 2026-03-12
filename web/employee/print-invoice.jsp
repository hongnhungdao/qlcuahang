<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%-- Thiết lập ngôn ngữ tiếng Việt để định dạng tiền tệ chuẩn --%>
<fmt:setLocale value="vi_VN"/>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>In Hóa Đơn - ${maHD}</title>
    <style>
        /* Thiết kế giao diện hóa đơn khổ K80 (80mm) */
        body {
            background-color: #f0f2f5;
            font-family: 'Segoe UI', Arial, sans-serif;
            display: flex;
            flex-direction: column;
            align-items: center;
            padding: 20px;
            margin: 0;
            color: #333;
        }

        .invoice-card {
            background: white;
            width: 300px; /* Độ rộng tối ưu cho máy in K80 sau khi trừ lề */
            padding: 15px;
            box-shadow: 0 4px 15px rgba(0,0,0,0.1);
            border: 1px solid #ddd;
        }

        .header {
            text-align: center;
            margin-bottom: 15px;
        }
        
        .shop-name {
            font-size: 1.1rem;
            font-weight: 800;
            color: #2e7d32;
            margin: 0;
            text-transform: uppercase;
            line-height: 1.2;
        }

        .info-section {
            font-size: 0.85rem;
            margin-bottom: 10px;
            border-bottom: 1px dashed #444;
            padding-bottom: 10px;
            line-height: 1.5;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            font-size: 0.85rem;
            margin-bottom: 10px;
        }
        
        th {
            text-align: left;
            border-bottom: 1px solid #333;
            padding: 5px 0;
            font-weight: bold;
        }
        
        td {
            padding: 6px 0;
            vertical-align: top;
            border-bottom: 1px solid #f5f5f5;
        }
        
        .text-right { text-align: right; }
        .fw-bold { font-weight: bold; }
        .unit-text { color: #555; font-size: 0.75rem; font-style: italic; }

        /* PHẦN QUÀ TẶNG */
        .gift-section {
            border: 1px dashed #d32f2f;
            margin: 10px 0;
            padding: 8px;
            text-align: center;
            background-color: #fff8f8;
        }
        .gift-label { font-weight: bold; font-size: 0.75rem; color: #d32f2f; }
        .gift-content { font-weight: 700; text-transform: uppercase; font-size: 0.85rem; display: block; }

        .total-section {
            border-top: 2px solid #333;
            padding-top: 8px;
            text-align: right;
        }
        
        .total-label { font-size: 0.85rem; font-weight: bold; }
        .total-amount {
            font-size: 1.2rem;
            font-weight: 800;
            color: #d32f2f;
        }

        .footer {
            text-align: center;
            font-size: 0.75rem;
            font-style: italic;
            margin-top: 15px;
            color: #444;
            border-top: 1px dashed #999;
            padding-top: 10px;
        }

        /* Nút điều khiển */
        .no-print-area {
            margin-top: 25px;
            display: flex;
            gap: 15px;
        }
        .btn {
            padding: 12px 25px;
            border-radius: 6px;
            cursor: pointer;
            font-weight: bold;
            border: none;
            text-decoration: none;
            font-size: 0.95rem;
            transition: opacity 0.2s;
        }
        .btn:hover { opacity: 0.9; }
        .btn-print { background: #00bcd4; color: white; box-shadow: 0 2px 5px rgba(0,0,0,0.2); }
        .btn-back { background: #757575; color: white; }

        /* Cấu hình khi IN */
        @media print {
            @page {
                margin: 0; /* Loại bỏ lề mặc định của trình duyệt */
            }
            body { 
                background: white; 
                padding: 0; 
                margin: 0;
            }
            .invoice-card { 
                box-shadow: none; 
                border: none; 
                width: 100%; 
                max-width: 80mm; /* Khổ giấy máy in nhiệt */
                padding: 10px;
            }
            .no-print-area { display: none !important; }
            .shop-name { color: black; }
            .total-amount { color: black; }
        }
    </style>
</head>
<body>

    <div class="invoice-card">
        <div class="header">
            <p class="shop-name">NHÀ THUỐC VƯƠNG HƯƠNG</p>
            <p style="font-size: 0.7rem; margin: 3px 0;">ĐC: Số 123 Quảng Ninh</p>
            <p style="font-size: 0.7rem; margin: 3px 0;">SĐT: 0976.535.189</p>
            <h3 style="margin: 12px 0 5px 0; font-size: 1.1rem; text-transform: uppercase;">Hóa Đơn Bán Lẻ</h3>
        </div>

        <div class="info-section">
            <table style="margin-bottom: 0; font-size: 0.8rem;">
                <tr>
                    <td>Số phiếu: <strong>${maHD}</strong></td>
                    <td class="text-right">
                        <fmt:formatDate value="${currentDate}" pattern="dd/MM/yy HH:mm"/>
                    </td>
                </tr>
            </table>
            <div>Khách hàng: <strong>${not empty tenKH ? tenKH : 'Khách lẻ'}</strong></div>
            <c:if test="${not empty sdtKH}">
                <div>SĐT: ${sdtKH}</div>
            </c:if>
            <div style="border-top: 1px dotted #ccc; margin-top: 5px; padding-top: 5px; font-style: italic;">
                Thu ngân: ${sessionScope.account.fullName}
            </div>
        </div>

        <table>
            <thead>
                <tr>
                    <th>Tên thuốc</th>
                    <th class="text-right" style="width: 30px;">SL</th>
                    <th class="text-right" style="width: 80px;">T.Tiền</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="item" items="${details}">
                    <tr>
                        <td>
                            <div class="fw-bold">${item.productName}</div>
                            <div class="unit-text">
                                ${item.unit} x <fmt:formatNumber value="${item.price}" pattern="#,###"/>
                            </div>
                        </td>
                        <td class="text-right">${item.quantity}</td>
                        <td class="text-right fw-bold">
                            <fmt:formatNumber value="${item.totalPrice}" pattern="#,###" />
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>

        <c:if test="${not empty quaTang && quaTang != 'null'}">
            <div class="gift-section">
                <span class="gift-label">🎁 QUÀ TẶNG ƯU ĐÃI</span>
                <span class="gift-content">${quaTang}</span>
            </div>
        </c:if>

        <div class="total-section">
            <div class="total-label">TỔNG CỘNG THANH TOÁN</div>
            <div class="total-amount">
                <fmt:formatNumber value="${total}" pattern="#,###"/> <small style="font-size: 0.8rem">VNĐ</small>
            </div>
        </div>

        <div class="footer">
            <p>Cảm ơn quý khách đã tin tưởng!</p>
            <p>Hóa đơn có giá trị trong ngày.</p>
            <p style="font-weight: bold; margin-top: 8px; font-size: 0.85rem;">HẸN GẶP LẠI QUÝ KHÁCH!</p>
            <div style="margin-top: 10px;">
                <img src="https://api.qrserver.com/v1/create-qr-code/?size=60x60&data=${maHD}" alt="QR" style="opacity: 0.7;">
            </div>
        </div>
    </div>

    <div class="no-print-area">
        <button class="btn btn-print" onclick="window.print()">
            🖨️ In hóa đơn
        </button>
        <a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-back">
            ⬅️ Tiếp tục bán hàng
        </a>
    </div>

</body>
</html>