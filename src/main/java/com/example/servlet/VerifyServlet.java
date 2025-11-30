package com.example.servlet;

import com.example.util.DBConnection;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.sql.*;

@MultipartConfig
@WebServlet("/verify")
public class VerifyServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Part filePart = req.getPart("qrfile");
        if (filePart == null) {
            resp.getWriter().println("No file uploaded.");
            return;
        }

        // read image from uploaded file
        BufferedImage image = ImageIO.read(filePart.getInputStream());
        if (image == null) {
            resp.getWriter().println("Uploaded file is not an image.");
            return;
        }

        // decode QR
        String decodedText = null;
        try {
            LuminanceSource source = new BufferedImageLuminanceSource(image);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            Result result = new MultiFormatReader().decode(bitmap);
            decodedText = result.getText();
        } catch (NotFoundException e) {
            resp.getWriter().println("QR code not found or unreadable.");
            return;
        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().println("Error decoding QR: " + e.getMessage());
            return;
        }

        // expected format: PASS:<passId>
        if (decodedText == null || !decodedText.startsWith("PASS:")) {
            resp.getWriter().println("Invalid QR content: " + decodedText);
            return;
        }

        String passId = decodedText.substring(5);

        // validate pass and mark attendance
        try (Connection conn = DBConnection.getConnection()) {
            String check = "SELECT status FROM passes WHERE pass_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(check)) {
                ps.setString(1, passId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        resp.getWriter().println("Pass not found: " + passId);
                        return;
                    } else {
                        String status = rs.getString("status");
                        if (!"valid".equalsIgnoreCase(status)) {
                            String errorMessage = "Pass status is not valid: Already Present";
                            resp.setContentType("text/html");
                            String htmlOutput =
                                    "<!DOCTYPE html>" +
                                    "<html lang=\"en\">" +
                                    "<head>" +
                                    "<meta charset=\"utf-8\">" +
                                    "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">" +
                                    "<title>Verification Failed</title>" +

                                    // Link to Bootstrap CSS
                                    "<link href=\"https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css\" rel=\"stylesheet\" integrity=\"sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH\" crossorigin=\"anonymous\">" +
                                    // Optional: Link for Bootstrap Icons
                                    "<link rel=\"stylesheet\" href=\"https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css\">" +

                                    "<style>" +
                                    "body {" +
                                    "background-color: #e9ecef;" +
                                    "}" +
                                    ".error-box {" +
                                    "max-width: 450px;" +
                                    "margin-top: 100px;" +
                                    "}" +
                                    "</style>" +
                                    "</head>" +
                                    "<body>" +
                                    "<div class=\"container\">" +
                                    // Error Confirmation Box
                                    "<div class=\"card error-box mx-auto shadow-lg border-0\">" +
                                    "<div class=\"card-header bg-danger text-white text-center py-3\">" +
                                    "<h2 class=\"h4 mb-0\">" +
                                    "<i class=\"bi bi-exclamation-octagon-fill me-2 fs-4\"></i> VERIFICATION FAILED" +
                                    "</h2>" +
                                    "</div>" +

                                    "<div class=\"card-body p-5 text-center\">" +
                                    "<i class=\"bi bi-x-circle-fill text-danger\" style=\"font-size: 3rem;\"></i>" +

                                    "<h3 class=\"card-title mt-3 text-danger\">Invalid Pass Status!</h3>" +

                                    // *** DYNAMICALLY INSERTING errorMessage HERE ***
                                    "<p class=\"lead mt-4 mb-4\">" +
                                    "<strong class=\"text-secondary fs-5\">" + errorMessage + "</strong>" +
                                    "</p>" +
                                    "<p class=\"text-muted small\">" +
                                    "This pass has already been used or is otherwise invalid for entry." +
                                    "</p>" +

                                    // Action button to return to verification screen
                                    "<a href=\"verify.html\" class=\"btn btn-outline-info w-75 mt-3\">" +
                                    "<i class=\"bi bi-arrow-left-circle me-1\"></i> Scan Next QR" +
                                    "</a>" +
                                    "</div>" +
                                    "</div>" +
                                    "</div>" +

                                    // Link to Bootstrap JS (Optional)
                                    "<script src=\"https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js\" integrity=\"sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz\" crossorigin=\"anonymous\"></script>" +
                                    "</body>" +
                                    "</html>";

                            resp.getWriter().println(htmlOutput);
                           // resp.getWriter().println("Pass status is not valid: " + status);
                            return;
                        }
                        // mark attendance
                        String ins = "INSERT INTO attendance(pass_id) VALUES (?)";
                        try (PreparedStatement ps2 = conn.prepareStatement(ins)) {
                            ps2.setString(1, passId);
                            ps2.executeUpdate();
                        }
                        // optionally set pass status to 'Present'
                        String upd = "UPDATE passes SET status='Present' WHERE pass_id = ?";
                        try (PreparedStatement ps3 = conn.prepareStatement(upd)) {
                            ps3.setString(1, passId);
                            ps3.executeUpdate();
                        }
                        String Id = passId;
                        String htmlOutput =
                                "<!DOCTYPE html>" +
                                "<html lang=\"en\">" +
                                "<head>" +
                                "<meta charset=\"utf-8\">" +
                                "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">" +
                                "<title>Attendance Verified</title>" +

                                // Link to Bootstrap CSS
                                "<link href=\"https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css\" rel=\"stylesheet\" integrity=\"sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH\" crossorigin=\"anonymous\">" +
                                // Optional: Link for Bootstrap Icons
                                "<link rel=\"stylesheet\" href=\"https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css\">" +

                                "<style>" +
                                "body {" +
                                "background-color: #e9ecef;" +
                                "}" +
                                ".success-box {" +
                                "max-width: 450px;" +
                                "margin-top: 100px;" +
                                "}" +
                                "</style>" +
                                "</head>" +
                                "<body>" +
                                "<div class=\"container\">" +
                                // Success Confirmation Box
                                "<div class=\"card success-box mx-auto shadow-lg border-0\">" +
                                "<div class=\"card-header bg-success text-white text-center py-3\">" +
                                "<h2 class=\"h4 mb-0\">" +
                                "<i class=\"bi bi-person-check-fill me-2 fs-4\"></i> ATTENDANCE SUCCESS" +
                                "</h2>" +
                                "</div>" +

                                "<div class=\"card-body p-5 text-center\">" +
                                "<i class=\"bi bi-check-circle-fill text-success\" style=\"font-size: 3rem;\"></i>" +

                                "<h3 class=\"card-title mt-3 text-success\">Verification Complete!</h3>" +

                                // *** DYNAMICALLY INSERTING passId HERE ***
                                "<p class=\"lead mt-4 mb-4\">" +
                                "Attendance marked for pass: <br><strong class=\"text-primary fs-5\">" + Id + "</strong>" +
                                "</p>" +

                                // Action button to return to verification screen
                                "<a href=\"verify.html\" class=\"btn btn-outline-info w-75\">" +
                                "<i class=\"bi bi-arrow-left-circle me-1\"></i> Scan Next QR" +
                                "</a>" +
                                "</div>" +
                                "</div>" +
                                "</div>" +

                                // Link to Bootstrap JS (Optional)
                                "<script src=\"https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js\" integrity=\"sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz\" crossorigin=\"anonymous\"></script>" +
                                "</body>" +
                                "</html>";
                        resp.setContentType("text/html");
                        resp.getWriter().println(htmlOutput);
                        //resp.getWriter().println("Attendance marked for pass: " + passId);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.getWriter().println("DB Error: " + e.getMessage());
        }
    }
}
