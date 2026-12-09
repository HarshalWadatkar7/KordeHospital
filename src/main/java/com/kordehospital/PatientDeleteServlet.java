package com.kordehospital;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/PatientDeleteServlet")
public class PatientDeleteServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("admin-login.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String idText = request.getParameter("id");
        if (idText == null || idText.trim().isEmpty()) {
            idText = request.getParameter("patientId");
        }
        if (idText == null || idText.trim().isEmpty()) {
            idText = request.getParameter("patient_id");
        }

        if (idText == null || idText.trim().isEmpty()) {
            out.println("<h2>Invalid Patient ID.</h2>");
            return;
        }

        try {

            int id = Integer.parseInt(idText);

            Connection con = DBConnection.getConnection();

            if (con == null) {
                out.println("<h2>Database connection failed.</h2>");
                return;
            }

            String sql = "DELETE FROM patients WHERE id = ?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, id);

            int deleted = ps.executeUpdate();

            ps.close();
            con.close();

            if (deleted > 0) {
                response.sendRedirect("PatientListServlet");
            } else {

                out.println("<!DOCTYPE html>");
                out.println("<html lang='en'>");
                out.println("<head>");
                out.println("<meta charset='UTF-8'>");
                out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                out.println("<title>Delete Patient</title>");
                out.println("</head>");
                out.println("<body>");
                out.println("<h2>Patient record not found.</h2>");
                out.println("<a href='PatientListServlet'>Back to Patient List</a>");
                out.println("</body>");
                out.println("</html>");
            }

        } catch (NumberFormatException e) {

            out.println("<h2>Invalid Patient ID.</h2>");

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h2>Unable to delete patient record.</h2>");
        }
    }
}