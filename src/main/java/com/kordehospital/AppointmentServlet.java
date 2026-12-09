package com.kordehospital;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/AppointmentServlet")
public class AppointmentServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String patientName = request.getParameter("patientName");
        String mobile = request.getParameter("mobile");
        String email = request.getParameter("email");
        String doctor = request.getParameter("doctor");
        String appointmentDate = request.getParameter("appointmentDate");
        String appointmentTime = request.getParameter("appointmentTime");
        String reason = request.getParameter("reason");

        String checkSql = "SELECT COUNT(*) FROM appointments "
                + "WHERE doctor = ? "
                + "AND appointment_date = ? "
                + "AND appointment_time = ? "
                + "AND status <> 'Cancelled'";

        String insertSql = "INSERT INTO appointments "
                + "(patient_name, mobile, email, doctor, appointment_date, appointment_time, reason) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {

            Connection con = DBConnection.getConnection();

            PreparedStatement checkPs = con.prepareStatement(checkSql);

            checkPs.setString(1, doctor);
            checkPs.setString(2, appointmentDate);
            checkPs.setString(3, appointmentTime);

            ResultSet rs = checkPs.executeQuery();

            rs.next();

            int count = rs.getInt(1);

            rs.close();
            checkPs.close();

            if (count > 0) {

                response.setContentType("text/html;charset=UTF-8");

                response.getWriter().println("<!DOCTYPE html>");
                response.getWriter().println("<html>");
                response.getWriter().println("<head>");
                response.getWriter().println("<title>Appointment Not Available</title>");
                response.getWriter().println("</head>");
                response.getWriter().println("<body>");

                response.getWriter().println("<h2>Appointment Slot Already Booked</h2>");

                response.getWriter().println(
                        "<p>This doctor already has an appointment at the selected date and time.</p>"
                );

                response.getWriter().println(
                        "<a href='appointment.html'>Choose Another Time</a>"
                );

                response.getWriter().println("</body>");
                response.getWriter().println("</html>");

                con.close();

                return;
            }

            PreparedStatement insertPs = con.prepareStatement(
                    insertSql,
                    Statement.RETURN_GENERATED_KEYS
            );

            insertPs.setString(1, patientName);
            insertPs.setString(2, mobile);
            insertPs.setString(3, email);
            insertPs.setString(4, doctor);
            insertPs.setString(5, appointmentDate);
            insertPs.setString(6, appointmentTime);
            insertPs.setString(7, reason);

            insertPs.executeUpdate();

            ResultSet generatedKeys = insertPs.getGeneratedKeys();

            int appointmentId = 0;

            if (generatedKeys.next()) {
                appointmentId = generatedKeys.getInt(1);
            }

            generatedKeys.close();
            insertPs.close();
            con.close();

            response.setContentType("text/html;charset=UTF-8");

            response.getWriter().println("<!DOCTYPE html>");
            response.getWriter().println("<html>");
            response.getWriter().println("<head>");

            response.getWriter().println(
                    "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
            );

            response.getWriter().println("<title>Appointment Submitted</title>");

            response.getWriter().println("<style>");

            response.getWriter().println(
                    "body{font-family:Arial,sans-serif;background:#f5fafa;margin:0;color:#333;text-align:center;}"
            );

            response.getWriter().println(
                    "header{background:#0b6e8e;color:white;padding:20px;}"
            );

            response.getWriter().println(
                    ".box{max-width:600px;margin:60px auto;background:white;padding:35px;border-radius:10px;box-shadow:0 3px 12px #ccc;}"
            );

            response.getWriter().println(
                    ".id{font-size:30px;font-weight:bold;color:#0b6e8e;margin:20px;}"
            );

            response.getWriter().println(
                    ".btn{display:inline-block;background:#0b6e8e;color:white;padding:12px 22px;text-decoration:none;border-radius:5px;margin:5px;}"
            );

            response.getWriter().println("</style>");

            response.getWriter().println("</head>");

            response.getWriter().println("<body>");

            response.getWriter().println("<header>");

            response.getWriter().println(
                    "<h1>KORDE MULTISPECIALITY HOSPITAL</h1>"
            );

            response.getWriter().println(
                    "<p>Mother & Child Care Unit | Warud</p>"
            );

            response.getWriter().println("</header>");

            
            // Hospital Official Logo Card
            response.getWriter().println("<div style='background:#075b75; color:white; padding:15px; display:flex; align-items:center; justify-content:center; gap:14px;'>");
            response.getWriter().println("<div style='width:46px; height:46px; background:white; border-radius:10px; display:flex; align-items:center; justify-content:center; padding:3px;'><img src='images/korde-logo.png' alt='Logo' style='width:38px; height:38px; object-fit:contain;'></div>");
            response.getWriter().println("<div style='text-align:left;'><h1 style='font-size:19px; margin:0;'>KORDE MULTISPECIALITY HOSPITAL</h1><p style='margin:2px 0 0; font-size:12px; color:#bfeaf4;'>MOTHER &amp; CHILD CARE UNIT | Warud</p></div>");
            response.getWriter().println("</div>");

            response.getWriter().println("<div class='box'>");
            response.getWriter().println("<div style='width:70px; height:70px; background:#dcfce7; color:#15803d; border-radius:50%; display:inline-flex; align-items:center; justify-content:center; font-size:36px; margin-bottom:15px;'>&#10004;</div>");
            response.getWriter().println("<h2 style='color:#075b75; margin-bottom:6px;'>Appointment Booked Successfully!</h2>");
            response.getWriter().println("<p style='color:#64748b; font-size:14px; margin-bottom:20px;'>Your consultation token has been generated.</p>");

            response.getWriter().println("<div style='background:#f0fdf4; border:2px dashed #86efac; border-radius:12px; padding:18px; margin-bottom:22px;'>");
            response.getWriter().println("<div style='font-size:14px; color:#166534; font-weight:700;'>BOOKING REFERENCE TOKEN</div>");
            response.getWriter().println("<div style='font-size:32px; font-weight:800; color:#075b75; margin:6px 0;'>#" + appointmentId + "</div>");
            response.getWriter().println("<div style='font-size:13.5px; color:#334155; line-height:1.7;'>");
            response.getWriter().println("<strong>Patient:</strong> " + patientName + "<br>");
            response.getWriter().println("<strong>Doctor:</strong> " + doctor + "<br>");
            response.getWriter().println("<strong>Date:</strong> " + appointmentDate + " &bull; <strong>Time:</strong> " + appointmentTime + "<br>");
            response.getWriter().println("<strong>OPD Helpline:</strong> 9403106464");
            response.getWriter().println("</div>");
            response.getWriter().println("</div>");

            // Patient Confirmation Next Steps Notice (Clean Frontend)
            response.getWriter().println("<div style='background:#f8fafc; border:1px solid #e2e8f0; border-radius:10px; padding:16px; margin-bottom:24px; text-align:left;'>");
            response.getWriter().println("<div style='font-size:13.5px; color:#0f766e; font-weight:700; margin-bottom:6px;'>&#128276; Registration Confirmed:</div>");
            response.getWriter().println("<p style='font-size:13px; color:#475569; margin:0; line-height:1.6;'>Your consultation request has been recorded in our hospital system. The hospital administration desk will send you appointment confirmation and reminder updates on your mobile number: <strong>" + mobile + "</strong>.</p>");
            response.getWriter().println("</div>");

            response.getWriter().println("<div style='display:flex; gap:10px; justify-content:center; flex-wrap:wrap;'>");
            response.getWriter().println("<a href='appointment-status.html' class='btn'>Check Status &amp; Slip</a>");
            response.getWriter().println("<a href='index.html' class='btn' style='background:#64748b;'>Return to Home</a>");
            response.getWriter().println("</div>");
            response.getWriter().println("</div>");

            response.getWriter().println("</body>");
            response.getWriter().println("</html>");

        } catch (Exception e) {

            e.printStackTrace();

            response.setContentType("text/html;charset=UTF-8");

            response.getWriter().println(
                    "<h2>Appointment booking failed.</h2>"
            );
        }
    }
}