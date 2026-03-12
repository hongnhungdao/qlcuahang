<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>In Hóa Đơn - Nhà thuốc Vương Hương</title>
    <style>
        /* Thiết kế giao diện hóa đơn khổ K80 */
        body {
            background-color: #f0f2f5;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            display: flex;
            flex-direction: column;
            align-items: center;
            padding: 20px;
            margin: 0;
        }

        .invoice-card {
            background: white;
            width: 350px; /* Độ rộng chuẩn máy in nhiệt K80 */
            padding: 20px;
            box-shadow: 0 4px 15px rgba(0,0,0,0.1);
            border: 1px solid #ddd;
        }

        .header {
            text-align: center;
            margin-bottom: 15px;
        }
        .shop-name {
            font-size: 1.2rem;
            font-weight: 800;
            color: #2e7d32;
            margin: 0;
            text-transform: uppercase;
        }

        .info-section {
            font-size: 0.85rem;
            margin-bottom: 15px;
            border-bottom: 1px dashed #ccc;
            padding-bottom: 10px;
            line-height: 1.6;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            font-size: 0.85rem;
            margin-bottom: 10px;
        }
        th {
            text-align: left;
            border-bottom: 1px solid #000;
            padding: 5px 0;
        }
        td {
            padding: 8px 0;
            vertical-align: top;
        }
        .text-right { text-align: right; }
        .unit-text { color: #666; font-size: 0.75rem; font-style: italic; }

        /* PHẦN QUÀ TẶNG MỚI */
        .gift-section {
            border-top: 1px dashed #000;
            margin-top: 5px;
            padding: 8px 0;
            font-size: 0.9rem;
            color: #1a1a1a;
        }
        .gift-label { font-weight: bold; font-size: 0.8rem; color: #d32f2f; }
        .gift-content { font-weight: 700; text-transform: uppercase; }

        .total-section {
            border-top: 1px solid #000;
            padding-top: 10px;
            text-align: right;
        }
        .total-amount {
            font-size: 1.1rem;
            font-weight: bold;
            color: #d32f2f;
        }

        .footer {
            text-align: center;
            font-size: 0.8rem;
            font-style: italic;
            margin-top: 15px;
            color: #555;
            border-top: 1px dashed #ccc;
            padding-top: 10px;
        }

        .no-print-area {
            margin-top: 20px;
            display: flex;
            gap: 10px;
        }
        .btn {
            padding: 10px 20px;
            border-radius: 5px;
            cursor: pointer;
            font-weight: bold;
            border: none;
            text-decoration: none;
            font-size: 0.9rem;
        }
        .btn-print { background: #33cccc; color: white; }
        .btn-back { background: #6c757d; color: white; }

        @media print {
            body { background: white; padding: 0; }
            .invoice-card { box-shadow: none; border: none; width: 100%; padding: 0; }
            .no-print-area { display: none; }
        }
    </style>
</head>
<body>

    <div class="invoice-card">
        <div class="header">
            <p class="shop-name">NHÀ THUỐC VƯƠNG HƯƠNG</p>
            <p style="font-size: 0.75rem; color: #666; margin: 5px 0;">ĐC: Số 123 Quảng Ninh | SĐT: 0976.535.189</p>
            <h3 style="margin: 10px 0; font-size: 1.1rem; text-decoration: underline;">HÓA ĐƠN BÁN LẺ</h3>
        </div>

        <div class="info-section">
            <div>Số phiếu: <strong>${maHD}</strong></div>
            <div>Ngày: <fmt:formatDate value="${currentDate}" pattern="dd/MM/yyyy HH:mm:ss"/></div>
            <div style="margin-top: 5px;">Khách hàng: <strong>${tenKH != null && tenKH != '' ? tenKH : 'Khách lẻ'}</strong></div>
            <div>SĐT: ${sdtKH != null && sdtKH != '' ? sdtKH : 'N/A'}</div>
            <div style="border-top: 1px dotted #eee; margin-top: 5px; padding-top: 5px;">
                Nhân viên bán hàng: <strong>${sessionScope.account.fullName}</strong>
            </div>
        </div>

        <table>
            <thead>
                <tr>
                    <th>Sản phẩm</th>
                    <th class="text-right">SL</th>
                    <th class="text-right">T.Tiền</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="item" items="${details}">
                    <tr>
                        <td>
                            <div style="font-weight: bold;">${item.productName}</div>
                            <div class="unit-text">ĐVT: ${item.unit} | Giá: <fmt:formatNumber value="${item.price}" pattern="#,###"/></div>
                        </td>
                        <td class="text-right">${item.quantity}</td>
                        <td class="text-right fw-bold">
                            <fmt:formatNumber value="${item.totalPrice}" pattern="#,###" />
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>

        <c:if test="${not empty quaTang}">
            <div class="gift-section text-center">
                <span class="gift-label">🎁 QUÀ TẶNG ƯU ĐÃI:</span><br>
                <span class="gift-content">${quaTang}</span>
            </div>
        </c:if>

        <div class="total-section">
            <span style="font-size: 0.9rem;">TỔNG CỘNG THANH TOÁN:</span> <br>
            <span class="total-amount">
                <fmt:formatNumber value="${total}" pattern="#,###"/> VND
            </span>
        </div>

        <div class="footer">
            <p>Cảm ơn quý khách đã tin tưởng!</p>
            <p>Hóa đơn có giá trị trong ngày.</p>
            <p style="font-weight: bold; margin-top: 10px;">HẸN GẶP LẠI QUÝ KHÁCH!</p>
        </div>
    </div>

    <div class="no-print-area">
        <button class="btn btn-print" onclick="window.print()">
            In hóa đơn
        </button>
        <a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-back">
            Quay lại bán hàng
        </a>
    </div>

</body>
</html>