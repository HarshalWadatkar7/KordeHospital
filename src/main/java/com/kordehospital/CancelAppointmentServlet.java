package com.kordehospital;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/CancelAppointmentServlet")
public class CancelAppointmentServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String appointmentId = request.getParameter("appointmentId");
        String mobile = request.getParameter("mobile");

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String checkSql =
                "SELECT status FROM appointments WHERE id = ? AND mobile = ?";

        String updateSql =
                "UPDATE appointments SET status = 'Cancelled' "
                + "WHERE id = ? AND mobile = ? "
                + "AND status <> 'Cancelled'";

        try {

            Connection con = DBConnection.getConnection();

            PreparedStatement checkPs =
                    con.prepareStatement(checkSql);

            checkPs.setInt(1, Integer.parseInt(appointmentId));
            checkPs.setString(2, mobile);

            ResultSet rs = checkPs.executeQuery();

            if (!rs.next()) {

                out.println("<h2>Appointment Not Found</h2>");
                out.println("<p>Please check your Appointment ID and Mobile Number.</p>");

                rs.close();
                checkPs.close();
                con.close();

                return;
            }

            String currentStatus = rs.getString("status");

            rs.close();
            checkPs.close();

            if ("Cancelled".equalsIgnoreCase(currentStatus)) {

                out.println("<h2>Appointment Already Cancelled</h2>");
                out.println("<p>This appointment has already been cancelled.</p>");

                con.close();

                return;
            }

            PreparedStatement updatePs =
                    con.prepareStatement(updateSql);

            updatePs.setInt(1, Integer.parseInt(appointmentId));
            updatePs.setString(2, mobile);

            int updatedRows = updatePs.executeUpdate();

            updatePs.close();
            con.close();

            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");

            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");

            out.println("<title>Appointment Cancellation</title>");

            out.println("<style>");

            out.println("body{font-family:Arial,sans-serif;background:#f5fafa;margin:0;color:#333;text-align:center;}");

            out.println("header{background:#0b6e8e;color:white;padding:20px;}");

            out.println(".container{max-width:600px;margin:60px auto;background:white;padding:35px;border-radius:12px;box-shadow:0 4px 18px #ccc;}");

            out.println(".success{color:#21864a;font-size:24px;font-weight:bold;}");

            out.println(".error{color:#b00020;font-size:22px;font-weight:bold;}");

            out.println(".btn{display:inline-block;background:#0b6e8e;color:white;padding:12px 22px;text-decoration:none;border-radius:5px;margin:10px 5px;}");

            out.println(".btn:hover{background:#075b75;}");

            out.println("</style>");

            out.println("</head>");

            out.println("<body>");

            out.println("<header>");

            out.println("<h1>KORDE MULTISPECIALITY HOSPITAL</h1>");

            out.println("<p>Mother & Child Care Unit | Warud</p>");

            out.println("</header>");

            out.println("<div class='container'>");

            if (updatedRows > 0) {

                out.println("<div class='success'>Appointment Cancelled</div>");

                out.println("<p>Your appointment has been cancelled successfully.</p>");

                out.println("<p><strong>Appointment ID:</strong> "
                        + appointmentId + "</p>");

                out.println("<a href='appointment-status.html' class='btn'>Check Status</a>");

                out.println("<a href='appointment.html' class='btn'>Book New Appointment</a>");

            } else {

                out.println("<div class='error'>Unable to Cancel Appointment</div>");

                out.println("<p>Please try again.</p>");

                out.println("<a href='appointment-status.html' class='btn'>Back to Status</a>");
            }

            out.println("</div>");

            out.println("</body>");

            out.println("</html>");

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h2>Unable to cancel appointment.</h2>");
        }
    }
}