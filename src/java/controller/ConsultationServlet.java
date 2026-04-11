package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.*;
import dao.ConsultationDAO;
import model.Consultation;

@WebServlet("/ConsultationServlet")
public class ConsultationServlet extends HttpServlet {
    private ConsultationDAO dao = new ConsultationDAO();
    // Địa chỉ Server Python của bạn
    private final String AI_SERVER_URL = "http://localhost:5000/chat";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        model.Employee acc = (model.Employee) session.getAttribute("account");
        String action = request.getParameter("action");

        if (acc == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String targetJSP = ""; 

        // GIỮ NGUYÊN LOGIC ADMIN CỦA BẠN
        if ("Admin".equalsIgnoreCase(acc.getRole())) {
            if ("delete".equals(action)) {
                String id = request.getParameter("id");
                dao.delete(id);
                response.sendRedirect("ConsultationServlet?action=list");
                return;
            } else {
                List<Consultation> list = dao.findAll();
                request.setAttribute("consultations", list);
                targetJSP = "/ai/admin-chat-management.jsp";
            }
        } else {
            targetJSP = "/ai/employee-ai-chat.jsp";
        }

        System.out.println("DEBUG: Forwarding to " + targetJSP);
        if (targetJSP != null && !targetJSP.isEmpty()) {
            request.getRequestDispatcher(targetJSP).forward(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Trang không hợp lệ");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession();
        model.Employee acc = (model.Employee) session.getAttribute("account");
        String empId = (acc != null) ? acc.getEmployeeId() : "NV01";

        // Lấy dữ liệu từ JSP (Text + Ảnh Base64)
        String question = request.getParameter("question");
        String imageBase64 = request.getParameter("image");

        try {
            // 1. GỌI AI ĐỂ LẤY CÂU TRẢ LỜI
            String answerFromAI = callPharmacyAI(question, imageBase64);

            // 2. TỰ ĐỘNG LƯU VÀO DATABASE
            String timeId = new SimpleDateFormat("ddMMyyHHmmss").format(new Date());
            String id = "TV" + timeId;
            String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

            Consultation con = new Consultation(id, empId, question, answerFromAI, now, imageBase64);
            boolean isInserted = dao.insert(con);

            // 3. TRẢ KẾT QUẢ VỀ CHO AJAX BẰNG JSONOBJECT (Tuyệt đối an toàn với ký tự đặc biệt)
            JsonObject jsonResponse = new JsonObject();
            // addProperty sẽ tự động escape toàn bộ \n, ", và các ký tự Markdown
            jsonResponse.addProperty("answer", answerFromAI); 
            jsonResponse.addProperty("status", isInserted ? "success" : "failed");
            jsonResponse.addProperty("newId", id); 
            
            response.getWriter().write(jsonResponse.toString());

        } catch (Exception e) {
            System.err.println("Lỗi hệ thống AI: " + e.getMessage());
            response.setStatus(500);
            
            // Format lỗi thành chuỗi JSON chuẩn
            JsonObject errorJson = new JsonObject();
            errorJson.addProperty("answer", "Lỗi kết nối AI hoặc Database!");
            errorJson.addProperty("status", "error");
            
            response.getWriter().write(errorJson.toString());
        }
    }

    /**
     * Hàm kết nối với app.py
     */
    private String callPharmacyAI(String message, String image) throws Exception {
        URL url = new URL(AI_SERVER_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setDoOutput(true);

        // Sử dụng JsonObject để gửi request đi an toàn
        JsonObject payload = new JsonObject();
        payload.addProperty("message", message);
        payload.addProperty("image", image != null ? image : "");
        
        try (OutputStream os = conn.getOutputStream()) {
            os.write(payload.toString().getBytes("UTF-8"));
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("data: ")) {
                    JsonObject json = new Gson().fromJson(line.substring(6), JsonObject.class);
                    if (json.has("type") && "text".equals(json.get("type").getAsString())) {
                        sb.append(json.get("content").getAsString());
                    }
                }
            }
        }
        return sb.toString().trim();
    }
}