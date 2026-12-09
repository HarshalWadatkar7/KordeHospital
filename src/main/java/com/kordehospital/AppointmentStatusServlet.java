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

@WebServlet("/AppointmentStatusServlet")
public class AppointmentStatusServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String appointmentId = request.getParameter("appointmentId");
        String mobile = request.getParameter("mobile");

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String sql = "SELECT * FROM appointments WHERE id = ? AND mobile = ?";

        try {

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(appointmentId));
            ps.setString(2, mobile);

            ResultSet rs = ps.executeQuery();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");

            out.println("<head>");

            out.println("<meta charset='UTF-8'>");

            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");

            out.println("<title>Appointment Status | KORDE MULTISPECIALITY HOSPITAL</title>");

            out.println("<style>");

            out.println("body{font-family:Arial,sans-serif;background:#f5fafa;margin:0;color:#333;}");

            out.println("header{background:#0b6e8e;color:white;padding:20px;text-align:center;}");

            out.println(".container{max-width:700px;margin:50px auto;background:white;padding:35px;border-radius:12px;box-shadow:0 4px 18px #ccc;}");

            out.println(".details{line-height:2;font-size:17px;}");

            out.println(".status{font-size:22px;font-weight:bold;color:#0b6e8e;}");

            out.println(".buttons{text-align:center;margin-top:25px;}");

            out.println(".btn{display:inline-block;background:#0b6e8e;color:white;padding:12px 22px;text-decoration:none;border-radius:5px;margin:5px;}");

            out.println(".btn:hover{background:#075b75;}");

            out.println(".print-btn{background:#21864a;}");

            out.println(".print-btn:hover{background:#176b39;}");

            out.println("</style>");

            out.println("</head>");

            out.println("<body>");

            out.println("<header>");

            out.println("<h1>KORDE MULTISPECIALITY HOSPITAL</h1>");

            out.println("<p>Mother & Child Care Unit | Warud</p>");

            out.println("</header>");

            out.println("<div class='container'>");

            if (rs.next()) {

                int id = rs.getInt("id");

                String patientName = rs.getString("patient_name");
                String doctor = rs.getString("doctor");
                String date = rs.getDate("appointment_date").toString();
                String time = rs.getTime("appointment_time").toString();
                String reason = rs.getString("reason");
                String status = rs.getString("status");

                out.println("<h2>Appointment Details</h2>");

                out.println("<div class='details'>");

                out.println("<p><strong>Appointment ID:</strong> "
                        + id + "</p>");

                out.println("<p><strong>Patient Name:</strong> "
                        + patientName + "</p>");

                out.println("<p><strong>Doctor:</strong> "
                        + doctor + "</p>");

                out.println("<p><strong>Date:</strong> "
                        + date + "</p>");

                out.println("<p><strong>Time:</strong> "
                        + time + "</p>");

                out.println("<p><strong>Reason:</strong> "
                        + reason + "</p>");

                out.println("<p class='status'><strong>Status:</strong> "
                        + status + "</p>");

                out.println("</div>");

                out.println("<div class='buttons'>");

                out.println(
                        "<form action='AppointmentSlipServlet' method='post' style='display:inline;'>"
                );

                out.println(
                        "<input type='hidden' name='appointmentId' value='"
                        + id + "'>"
                );

                out.println(
                        "<input type='hidden' name='mobile' value='"
                        + mobile + "'>"
                );

                out.println(
                        "<button type='submit' class='btn print-btn'>Print Appointment Slip</button>"
                );

                out.println("</form>");

                out.println(
                        "<a href='appointment-status.html' class='btn'>Check Again</a>"
                );

                out.println(
                        "<a href='index.html' class='btn'>Back to Home</a>"
                );

                out.println("</div>");

            } else {

                out.println("<h2>Appointment Not Found</h2>");

                out.println("<p>");
                out.println("Please check your Appointment ID and Mobile Number.");
                out.println("</p>");

                out.println(
                        "<a href='appointment-status.html' class='btn'>Try Again</a>"
                );
            }

            out.println("</div>");

            out.println("</body>");

            out.println("</html>");

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h2>Unable to check appointment status.</h2>");
        }
    }
}