<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>AI Pharmacy Assistant</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    
    <style>
        #chat-box { 
            height: 500px; 
            overflow-y: auto; 
            background: #ffffff; 
            padding: 25px; 
            border-radius: 15px; 
            display: flex; 
            flex-direction: column; 
            border: 1px solid #eaeaea;
        }
        .message { 
            margin-bottom: 20px; 
            padding: 12px 18px; 
            border-radius: 18px; 
            max-width: 75%; 
            font-size: 14.5px; 
            line-height: 1.5;
        }
        .user-msg { 
            background: #007bff; 
            color: white; 
            align-self: flex-end; 
            border-bottom-right-radius: 4px; 
        }
        .ai-msg { 
            background: #f1f3f4; 
            color: #202124; 
            align-self: flex-start; 
            border-bottom-left-radius: 4px;
        }
        
        /* Style cho thanh nhập liệu kiểu Gemini */
        .chat-input-container {
            display: flex;
            align-items: center;
            gap: 12px;
            background: white;
            padding: 10px;
            border-radius: 30px;
            box-shadow: 0 2px 6px rgba(0,0,0,0.05);
            border: 1px solid #dee2e6;
        }
        
        .btn-plus-circle {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            background: #f8f9fa;
            border: none;
            color: #5f6368;
            transition: all 0.2s;
        }
        
        .btn-plus-circle:hover {
            background: #e8eaed;
            color: #202124;
        }
        
        .input-group-custom {
            flex-grow: 1;
            display: flex;
            align-items: center;
        }
        
        .input-group-custom input {
            border: none;
            outline: none;
            width: 100%;
            padding: 8px 15px;
        }

        #loading { display: none; color: #5f6368; font-size: 13px; margin-left: 20px; margin-bottom: 10px; }
        
        /* Ẩn input file */
        #imageInput, #cameraInput { display: none; }
        
        .preview-img {
            max-width: 250px;
            border-radius: 12px;
            margin-top: 5px;
            border: 2px solid #007bff;
        }
    </style>
</head>
<body class="bg-light">
    <%@include file="../common/header.jspf" %>

    <div class="container mt-4">
        <div class="row justify-content-center">
            <div class="col-md-9 col-lg-8">
                <div class="card border-0 shadow-sm" style="border-radius: 20px;">
                    <div class="card-header bg-white py-3 border-0">
                        <h5 class="mb-0 text-primary"><i class="fas fa- wand-magic-sparkles me-2"></i> Trợ lý AI Nhà thuốc Vương Hương</h5>
                    </div>
                    
                    <div class="card-body bg-white">
                        <div id="chat-box">
                            <div class="message ai-msg">Chào bạn! Hôm nay bạn cần tư vấn về loại thuốc hay triệu chứng nào không? Bạn có thể gửi ảnh thuốc để tôi hỗ trợ nhé.</div>
                        </div>
                        <div id="loading"><i class="fas fa-circle-notch fa-spin me-2"></i> AI đang phân tích...</div>
                    </div>

                    <div class="card-footer bg-white border-0 p-4">
                        <div class="chat-input-container">
                            <div class="dropdown">
                                <button class="btn-plus-circle" type="button" data-bs-toggle="dropdown" aria-expanded="false">
                                    <i class="fas fa-plus"></i>
                                </button>
                                <ul class="dropdown-menu shadow border-0 mt-2">
                                    <li>
                                        <a class="dropdown-item py-2" href="#" onclick="document.getElementById('cameraInput').click()">
                                            <i class="fas fa-camera me-2 text-primary"></i> Chụp ảnh
                                        </a>
                                    </li>
                                    <li>
                                        <a class="dropdown-item py-2" href="#" onclick="document.getElementById('imageInput').click()">
                                            <i class="fas fa-image me-2 text-success"></i> Tải ảnh lên
                                        </a>
                                    </li>
                                </ul>
                            </div>

                            <input type="file" id="imageInput" accept="image/*" onchange="handleFileUpload(this)">
                            <input type="file" id="cameraInput" accept="image/*" capture="environment" onchange="handleFileUpload(this)">

                            <div class="input-group-custom">
                                <input type="text" id="userInput" placeholder="Nhập câu hỏi tại đây..." onkeypress="if(event.keyCode==13) sendMessage()">
                            </div>

                            <button class="btn btn-primary rounded-circle" style="width: 40px; height: 40px;" onclick="sendMessage()">
                                <i class="fas fa-arrow-up"></i>
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        function sendMessage() {
            const input = document.getElementById("userInput");
            const chatBox = document.getElementById("chat-box");
            const loading = document.getElementById("loading");
            const text = input.value.trim();

            if (!text) return;

            // Hiển thị tin nhắn người dùng
            const userDiv = document.createElement("div");
            userDiv.className = "message user-msg";
            userDiv.textContent = text;
            chatBox.appendChild(userDiv);

            input.value = "";
            loading.style.display = "block";
            chatBox.scrollTop = chatBox.scrollHeight;

            // Gửi AJAX
            fetch('${pageContext.request.contextPath}/ConsultationServlet', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: 'question=' + encodeURIComponent(text)
            })
            .then(res => res.json())
            .then(data => {
                loading.style.display = "none";
                const aiDiv = document.createElement("div");
                aiDiv.className = "message ai-msg";
                aiDiv.textContent = data.answer;
                chatBox.appendChild(aiDiv);
                chatBox.scrollTop = chatBox.scrollHeight;
            })
            .catch(err => {
                loading.style.display = "none";
                console.error(err);
            });
        }

        // Xử lý khi chọn File ảnh
        function handleFileUpload(input) {
            if (input.files && input.files[0]) {
                const file = input.files[0];
                const chatBox = document.getElementById("chat-box");
                
                const reader = new FileReader();
                reader.onload = function(e) {
                    // Tạo khung hiển thị ảnh vừa tải lên
                    const userImgDiv = document.createElement("div");
                    userImgDiv.className = "message user-msg bg-transparent p-0";
                    userImgDiv.innerHTML = `<img src="${e.target.result}" class="preview-img" alt="Uploaded Image">`;
                    chatBox.appendChild(userImgDiv);
                    chatBox.scrollTop = chatBox.scrollHeight;
                    
                    // Giả lập AI phản hồi sau khi nhận ảnh
                    setTimeout(() => {
                        const aiDiv = document.createElement("div");
                        aiDiv.className = "message ai-msg";
                        aiDiv.textContent = "Tôi đã thấy hình ảnh này. Đây có vẻ là đơn thuốc hoặc hình ảnh triệu chứng, bạn cần tôi tư vấn chi tiết gì không?";
                        chatBox.appendChild(aiDiv);
                        chatBox.scrollTop = chatBox.scrollHeight;
                    }, 1500);
                };
                reader.readAsDataURL(file);
            }
        }
    </script>

    <%@include file="../common/footer.jspf" %>
</body>
</html>
