package com.example.servlet;

import com.example.util.DBConnection;
import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.nio.file.Path;
import java.sql.*;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/generatePass")
public class GeneratePassServlet extends HttpServlet {

    protected void doPost(javax.servlet.http.HttpServletRequest req, javax.servlet.http.HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }

    protected void doGet(javax.servlet.http.HttpServletRequest req, javax.servlet.http.HttpServletResponse resp)
            throws ServletException, IOException {
        Object sidObj = req.getAttribute("student_id");
        Object eidObj = req.getAttribute("event_id");

        if (sidObj == null || eidObj == null) {
            resp.getWriter().println("Missing parameters.");
            return;
        }

        int studentId = (int) sidObj;
        int eventId = (int) eidObj;

        // create unique pass_id
        String passId = "PASS" + studentId + "-" + Instant.now().toEpochMilli();

        // qr text content
        String qrText = "PASS:" + passId;

        // save pass to DB
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO passes(pass_id, student_id, event_id, qr_text, status) VALUES (?, ?, ?, ?, 'valid')";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, passId);
                ps.setInt(2, studentId);
                ps.setInt(3, eventId);
                ps.setString(4, qrText);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.getWriter().println("DB Error: " + e.getMessage());
            return;
        }

        // generate QR image using ZXing
        int width = 300, height = 300;
        String imageFormat = "PNG";

        // ensure passes directory exists under webapp
        String passesDir = getServletContext().getRealPath("/passes");
        File dir = new File(passesDir);
        if (!dir.exists()) dir.mkdirs();

        String fileName = passId + ".png";
        File outFile = new File(dir, fileName);

        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            BitMatrix matrix = new MultiFormatWriter().encode(qrText, BarcodeFormat.QR_CODE, width, height, hints);
            Path path = outFile.toPath();
            MatrixToImageWriter.writeToPath(matrix, imageFormat, path);
        } catch (WriterException e) {
            e.printStackTrace();
            resp.getWriter().println("QR generation error: " + e.getMessage());
            return;
        }

        // forward to JSP to show QR
        req.setAttribute("passId", passId);
        req.setAttribute("qrPath", "passes/" + fileName);
        req.getRequestDispatcher("/generate.jsp").forward(req, resp);
    }
}
