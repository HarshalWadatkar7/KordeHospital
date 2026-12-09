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

@WebServlet("/MedicalVisitDeleteServlet")
public class MedicalVisitDeleteServlet extends HttpServlet {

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
        if (idText == null || idText.trim().isEmpty()) idText = request.getParameter("visitId");
        if (idText == null || idText.trim().isEmpty()) idText = request.getParameter("visit_id");

        String patientIdText = request.getParameter("patientId");
        if (patientIdText == null || patientIdText.trim().isEmpty()) patientIdText = request.getParameter("patient_id");

        if (idText == null || idText.trim().isEmpty()
                || patientIdText == null || patientIdText.trim().isEmpty()) {

            out.println("<h2>Invalid Medical Visit ID.</h2>");
            return;
        }

        try {

            int id = Integer.parseInt(idText);
            int patientId = Integer.parseInt(patientIdText);

            Connection con = DBConnection.getConnection();

            if (con == null) {
                out.println("<h2>Database connection failed.</h2>");
                return;
            }

            String sql =
                    "DELETE FROM medical_visits WHERE id = ? AND patient_id = ?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, id);
            ps.setInt(2, patientId);

            int deleted = ps.executeUpdate();

            ps.close();
            con.close();

            if (deleted > 0) {

                response.sendRedirect(
                        "MedicalVisitHistoryServlet?patientId="
                        + patientId
                );

            } else {

                out.println("<h2>Medical visit record not found.</h2>");

                out.println(
                        "<a href='MedicalVisitHistoryServlet?patientId="
                        + patientId
                        + "'>Back to Medical Visit History</a>"
                );
            }

        } catch (NumberFormatException e) {

            out.println("<h2>Invalid Visit ID or Patient ID.</h2>");

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h2>Unable to delete medical visit record.</h2>");
        }
    }
}