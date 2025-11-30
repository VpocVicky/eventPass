package com.example.servlet;

import com.example.util.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    protected void doPost(javax.servlet.http.HttpServletRequest req, javax.servlet.http.HttpServletResponse resp)
            throws ServletException, IOException {
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String dept = req.getParameter("department");
        String mobile = req.getParameter("mobile");
        String eventIdStr = req.getParameter("event_id");

        try (Connection conn = DBConnection.getConnection()) {
            // insert student
            String sql = "INSERT INTO students(name, email, department, mobile) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, dept);
                ps.setString(4, mobile);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int studentId = rs.getInt(1);
                        // forward to pass generator with params
                        req.setAttribute("student_id", studentId);
                        req.setAttribute("event_id", Integer.parseInt(eventIdStr));
                        req.getRequestDispatcher("generatePass").forward(req, resp);
                        return;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.getWriter().println("DB Error: " + e.getMessage());
        }
    }
}
