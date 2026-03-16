package controller;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import dao.ConsultationDAO;
import model.Consultation;

@WebServlet("/ConsultationServlet")
public class ConsultationServlet extends HttpServlet {
    private ConsultationDAO dao = new ConsultationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        model.Employee acc = (model.Employee) session.getAttribute("account");
        String action = request.getParameter("action");

        // 1. Kiểm tra đăng nhập
        if (acc == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String targetJSP = ""; 

        // 2. Phân luồng xử lý dựa trên Role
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
            // Dành cho nhân viên
            targetJSP = "/ai/employee-ai-chat.jsp";
        }

        // 3. Debug và Forward (Vô cùng quan trọng để sửa lỗi "null")
        System.out.println("DEBUG: Forwarding to " + targetJSP);
        if (targetJSP != null && !targetJSP.isEmpty()) {
            // Kiểm tra file thực tế có tồn tại trong build không
            String realPath = getServletContext().getRealPath(targetJSP);
            if (realPath == null || !(new java.io.File(realPath).exists())) {
                System.err.println("LỖI: Không tìm thấy file tại: " + realPath);
            }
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

        String question = request.getParameter("question");
        String empId = (acc != null) ? acc.getEmployeeId() : "NV01";

        // 1. Tạo ID tự động
        String datePart = new SimpleDateFormat("ddMMyy").format(new Date());
        String id = "TV" + datePart + String.format("%04d", System.currentTimeMillis() % 10000);

        // 2. Lấy thời gian hiện tại dưới dạng STRING (để khớp với model của Minh)
        String currentTimeStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        // 3. Giả lập gọi AI
        String aiAnswer = "Hệ thống AI nhận được câu hỏi: \"" + question + "\". Tôi đang xử lý...";

        // 4. Lưu vào DB - Dòng này hết lỗi rồi nè!
        try {
            // Thứ tự tham số: id, employeeId, question, answer, createdAt (tất cả đều là String)
            Consultation con = new Consultation(id, empId, question, aiAnswer, currentTimeStr);
            dao.insert(con);
        } catch (Exception e) {
            System.out.println("Lỗi Insert DB: " + e.getMessage());
        }

        // 5. Trả về JSON
        Map<String, String> data = new HashMap<>();
        data.put("answer", aiAnswer);
        response.getWriter().write(new com.google.gson.Gson().toJson(data));
    }
}
