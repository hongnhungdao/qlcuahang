<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>AI Pharmacy Assistant - Vương Hương</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    
    <script src="https://cdn.jsdelivr.net/npm/marked/marked.min.js"></script>
    
    <style>
        /* Khung chat chính */
        #chat-box { 
            height: 480px; 
            overflow-y: auto; 
            background: #ffffff; 
            padding: 25px; 
            border-radius: 15px; 
            display: flex; 
            flex-direction: column; 
            border: 1px solid #eaeaea;
        }

        /* Định dạng bong bóng tin nhắn */
        .message { 
            margin-bottom: 20px; 
            padding: 12px 18px; 
            border-radius: 18px; 
            max-width: 80%; 
            font-size: 14.5px; 
            line-height: 1.6; /* Tăng khoảng cách dòng cho thoáng */
            word-wrap: break-word;
        }

        /* TIN NHẮN NGƯỜI DÙNG (Màu xanh) */
        .user-msg { 
            background: #007bff; 
            color: white; 
            align-self: flex-end; 
            border-bottom-right-radius: 4px;
            display: inline-block; 
            text-align: left;
        }

        .user-msg img {
            display: block;
            max-width: 200px; 
            height: auto;
            border-radius: 10px;
            margin-bottom: 8px;
            border: 1px solid rgba(255,255,255,0.2);
        }

        .user-msg span {
            display: block;
            margin-top: 5px;
        }

        /* --- CHỈNH SỬA TẠI ĐÂY: CSS CHO TIN NHẮN AI --- */
        .ai-msg { 
            background: #f1f3f4; 
            color: #202124; 
            align-self: flex-start; 
            border-bottom-left-radius: 4px;
            text-align: justify; /* Căn lề hai bên cho đều */
        }
        
        /* Căn chỉnh danh sách (các ý gạch đầu dòng) thụt vào đều đặn */
        .ai-msg ul, .ai-msg ol {
            padding-left: 20px;
            margin-top: 5px;
            margin-bottom: 5px;
        }
        
        .ai-msg p {
            margin-bottom: 8px;
        }
        /* ---------------------------------------------- */

        .chat-input-container {
            display: flex;
            align-items: center;
            gap: 12px;
            background: white;
            padding: 10px;
            border-radius: 0 0 20px 20px;
            border: 1px solid #dee2e6;
            border-top: none;
        }
        
        #pending-image-container {
            display: none;
            position: relative;
            padding: 15px;
            background: #f8f9fa;
            border: 1px solid #dee2e6;
            border-bottom: none;
            border-radius: 20px 20px 0 0;
        }
        .pending-preview {
            width: 85px;
            height: 85px;
            object-fit: cover;
            border-radius: 10px;
            border: 2px solid #007bff;
        }
        .btn-remove-img {
            position: absolute;
            top: 5px;
            left: 90px;
            background: #dc3545;
            color: white;
            border-radius: 50%;
            width: 22px;
            height: 22px;
            font-size: 12px;
            display: flex;
            align-items: center;
            justify-content: center;
            cursor: pointer;
            border: none;
        }

        .btn-plus-circle {
            width: 40px; height: 40px; border-radius: 50%;
            display: flex; align-items: center; justify-content: center;
            background: #f8f9fa; border: none; color: #5f6368;
        }
        
        .input-group-custom { flex-grow: 1; }
        .input-group-custom input { border: none; outline: none; width: 100%; padding: 8px 5px; }
        #loading { display: none; color: #5f6368; font-size: 13px; margin: 0 0 10px 20px; }
        #imageInput { display: none; }
        #webcam-view { width: 100%; border-radius: 10px; background: #000; }
    </style>
</head>
<body class="bg-light">
    <%@include file="../common/header.jspf" %>

    <div class="container mt-4 pb-5">
        <div class="row justify-content-center">
            <div class="col-md-10 col-lg-8">
                <div class="card border-0 shadow-sm" style="border-radius: 20px;">
                    <div class="card-header bg-white py-3 border-0">
                        <h5 class="mb-0 text-primary fw-bold"> Trợ lý Dược Khoa Vương Hương</h5>
                    </div>
                    
                    <div class="card-body bg-white p-0">
                        <div id="chat-box" class="border-0">
                            <div class="message ai-msg">Chào bạn! Tôi là PharmacyAI. Bạn có thể chụp ảnh thuốc hoặc nhập câu hỏi để tôi hỗ trợ nhé.</div>
                        </div>
                        <div id="loading"><i class="fas fa-circle-notch fa-spin me-2"></i> AI đang phân tích...</div>
                    </div>

                    <div class="card-footer bg-white border-0 p-3">
                        <div id="pending-image-container">
                            <img id="pending-preview-img" src="" class="pending-preview">
                            <button class="btn-remove-img" onclick="removePendingImage()"><i class="fas fa-times"></i></button>
                            <span class="ms-3 text-muted small">Ảnh đã sẵn sàng. Nhấn nút Gửi để bắt đầu tư vấn.</span>
                        </div>

                        <div class="chat-input-container">
                            <div class="dropdown">
                                <button class="btn-plus-circle" type="button" data-bs-toggle="dropdown">
                                    <i class="fas fa-plus"></i>
                                </button>
                                <ul class="dropdown-menu shadow border-0 mt-2">
                                    <li><a class="dropdown-item py-2" href="#" onclick="startWebcam()"><i class="fas fa-camera me-2 text-primary"></i> Chụp ảnh Webcam</a></li>
                                    <li><a class="dropdown-item py-2" href="#" onclick="document.getElementById('imageInput').click()"><i class="fas fa-image me-2 text-success"></i> Tải ảnh lên</a></li>
                                </ul>
                            </div>

                            <input type="file" id="imageInput" accept="image/*" onchange="handleFileUpload(this)">

                            <div class="input-group-custom">
                                <input type="text" id="userInput" placeholder="Hỏi về giá, liều dùng, thành phần..." onkeypress="if(event.keyCode==13) sendMessage()">
                            </div>

                            <button class="btn btn-primary rounded-circle shadow-sm" style="width: 45px; height: 45px;" onclick="sendMessage()">
                                <i class="fas fa-paper-plane"></i>
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <div class="modal fade" id="cameraModal" tabindex="-1" data-bs-backdrop="static">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content" style="border-radius: 20px;">
                <div class="modal-header border-0 pb-0">
                    <h5 class="modal-title fw-bold">Chụp ảnh thuốc</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" onclick="stopWebcam()"></button>
                </div>
                <div class="modal-body p-3">
                    <video id="webcam-view" autoplay playsinline></video>
                    <canvas id="photo-canvas" style="display:none;"></canvas>
                </div>
                <div class="modal-footer border-0 justify-content-center pb-4">
                    <button type="button" class="btn btn-secondary rounded-pill px-4" data-bs-dismiss="modal" onclick="stopWebcam()">Hủy</button>
                    <button type="button" class="btn btn-primary rounded-pill px-4" onclick="takeSnapshot()">
                        <i class="fas fa-camera me-2"></i> Chụp ảnh
                    </button>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        let stream = null;
        let pendingImageBase64 = null; 

        async function startWebcam() {
            try {
                stream = await navigator.mediaDevices.getUserMedia({ video: true });
                document.getElementById('webcam-view').srcObject = stream;
                new bootstrap.Modal(document.getElementById('cameraModal')).show();
            } catch (err) {
                alert("Lỗi: Không thể truy cập Camera!");
            }
        }

        function stopWebcam() {
            if (stream) stream.getTracks().forEach(t => t.stop());
        }

        function takeSnapshot() {
            const video = document.getElementById('webcam-view');
            const canvas = document.getElementById('photo-canvas');
            canvas.width = video.videoWidth;
            canvas.height = video.videoHeight;
            canvas.getContext('2d').drawImage(video, 0, 0);
            setPendingImage(canvas.toDataURL('image/jpeg'));
            bootstrap.Modal.getInstance(document.getElementById('cameraModal')).hide();
            stopWebcam();
        }

        function handleFileUpload(input) {
            if (input.files && input.files[0]) {
                const reader = new FileReader();
                reader.onload = e => setPendingImage(e.target.result);
                reader.readAsDataURL(input.files[0]);
            }
        }

        function setPendingImage(base64) {
            pendingImageBase64 = base64;
            document.getElementById("pending-preview-img").src = base64;
            document.getElementById("pending-image-container").style.display = "block";
        }

        function removePendingImage() {
            pendingImageBase64 = null;
            document.getElementById("pending-image-container").style.display = "none";
            document.getElementById("imageInput").value = "";
        }

        function sendMessage() {
            const input = document.getElementById("userInput");
            const chatBox = document.getElementById("chat-box");
            const loading = document.getElementById("loading");
            const text = input.value.trim();

            if (!text && !pendingImageBase64) return;

            const userDiv = document.createElement("div");
            userDiv.className = "message user-msg";
            
            if (pendingImageBase64) {
                const img = document.createElement("img");
                img.src = pendingImageBase64;
                userDiv.appendChild(img);
            }
            if (text) {
                const span = document.createElement("span");
                span.textContent = text;
                userDiv.appendChild(span);
            }
            chatBox.appendChild(userDiv);

            const imgToSend = pendingImageBase64;
            input.value = "";
            removePendingImage();
            
            loading.style.display = "block";
            chatBox.scrollTop = chatBox.scrollHeight;

            fetch('${pageContext.request.contextPath}/ConsultationServlet', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: 'question=' + encodeURIComponent(text) + '&image=' + encodeURIComponent(imgToSend || "")
            })
            .then(res => res.json())
            .then(data => {
                loading.style.display = "none";
                const aiDiv = document.createElement("div");
                aiDiv.className = "message ai-msg";
                
                // --- CHỈNH SỬA TẠI ĐÂY: Dùng Marked.js để Format đẹp hơn ---
                let botMessage = data.answer || "Xin lỗi, tôi không có câu trả lời.";
                
                // Thay vì dùng .replace thủ công, thư viện marked sẽ lo toàn bộ danh sách, xuống dòng, in đậm
                aiDiv.innerHTML = marked.parse(botMessage); 
                // -------------------------------------------------------------

                chatBox.appendChild(aiDiv);
                chatBox.scrollTop = chatBox.scrollHeight;
            })
            .catch(err => {
                loading.style.display = "none";
                console.error("Lỗi kết nối:", err);
            });
        }
    </script>
    <%@include file="../common/footer.jspf" %>
</body>
</html>