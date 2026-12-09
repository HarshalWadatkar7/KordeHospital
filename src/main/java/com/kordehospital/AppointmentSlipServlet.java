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

@WebServlet("/AppointmentSlipServlet")
public class AppointmentSlipServlet extends HttpServlet {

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

            out.println("<title>Appointment Slip | KORDE MULTISPECIALITY HOSPITAL</title>");

            out.println("<style>");

            out.println("body{font-family:Arial,sans-serif;background:#f5fafa;margin:0;color:#333;}");

            out.println(".page{padding:50px 20px;}");

            out.println(".slip{max-width:700px;margin:auto;background:white;padding:35px;border:2px solid #075b75;border-radius:10px;box-shadow:0 4px 18px #ccc;}");

            out.println(".hospital{text-align:center;border-bottom:2px solid #075b75;padding-bottom:20px;margin-bottom:25px;}");

            out.println(".hospital h1{color:#075b75;margin:0 0 8px;font-size:28px;}");

            out.println(".hospital p{margin:4px 0;color:#555;}");

            out.println(".title{text-align:center;color:#075b75;margin-bottom:25px;}");

            out.println(".details{border:1px solid #ddd;border-radius:8px;overflow:hidden;}");

            out.println(".row{display:flex;border-bottom:1px solid #ddd;}");

            out.println(".row:last-child{border-bottom:none;}");

            out.println(".label{width:40%;padding:13px;background:#eaf7fb;font-weight:bold;color:#075b75;}");

            out.println(".value{width:60%;padding:13px;color:#333;}");

            out.println(".status{font-weight:bold;color:#0b6e8e;}");

            out.println(".buttons{text-align:center;margin-top:30px;}");

            out.println(".btn{display:inline-block;background:#0b6e8e;color:white;padding:12px 22px;text-decoration:none;border-radius:5px;margin:5px;border:none;cursor:pointer;font-size:15px;}");

            out.println(".btn:hover{background:#075b75;}");

            out.println(".print-btn{background:#21864a;}");

            out.println(".print-btn:hover{background:#176b39;}");

            out.println(".hospital-info{text-align:center;margin-top:25px;padding-top:20px;border-top:1px solid #ddd;color:#555;line-height:1.6;}");

            out.println(".error{text-align:center;color:#b00020;font-size:20px;}");

            out.println("@media print{");

            out.println("body{background:white;}");

            out.println(".page{padding:0;}");

            out.println(".slip{box-shadow:none;border:2px solid #075b75;}");

            out.println(".buttons{display:none;}");

            out.println("}");

            out.println("@media screen and (max-width:600px){");

            out.println(".slip{padding:22px;}");

            out.println(".hospital h1{font-size:22px;}");

            out.println(".row{flex-direction:column;}");

            out.println(".label,.value{width:auto;}");

            out.println("}");

            out.println("</style>");

            out.println("</head>");

            out.println("<body>");

            out.println("<div class='page'>");

            if (rs.next()) {

                out.println("<div class='slip'>");

                out.println("<div class='hospital'>");

                out.println("<h1>KORDE MULTISPECIALITY HOSPITAL</h1>");

                out.println("<p><strong>& RESEARCH CENTER</strong></p>");

                out.println("<p>Mother & Child Care Unit</p>");

                out.println("<p>Warud, District Amravati, Maharashtra</p>");

                out.println("</div>");

                out.println("<h2 class='title'>Appointment Slip</h2>");

                out.println("<div class='details'>");

                out.println("<div class='row'>");

                out.println("<div class='label'>Appointment ID</div>");

                out.println("<div class='value'>"
                        + rs.getInt("id") + "</div>");

                out.println("</div>");

                out.println("<div class='row'>");

                out.println("<div class='label'>Patient Name</div>");

                out.println("<div class='value'>"
                        + rs.getString("patient_name") + "</div>");

                out.println("</div>");

                out.println("<div class='row'>");

                out.println("<div class='label'>Mobile Number</div>");

                out.println("<div class='value'>"
                        + rs.getString("mobile") + "</div>");

                out.println("</div>");

                out.println("<div class='row'>");

                out.println("<div class='label'>Doctor</div>");

                out.println("<div class='value'>"
                        + rs.getString("doctor") + "</div>");

                out.println("</div>");

                out.println("<div class='row'>");

                out.println("<div class='label'>Appointment Date</div>");

                out.println("<div class='value'>"
                        + rs.getDate("appointment_date") + "</div>");

                out.println("</div>");

                out.println("<div class='row'>");

                out.println("<div class='label'>Appointment Time</div>");

                out.println("<div class='value'>"
                        + rs.getTime("appointment_time") + "</div>");

                out.println("</div>");

                out.println("<div class='row'>");

                out.println("<div class='label'>Reason for Visit</div>");

                out.println("<div class='value'>"
                        + rs.getString("reason") + "</div>");

                out.println("</div>");

                out.println("<div class='row'>");

                out.println("<div class='label'>Appointment Status</div>");

                out.println("<div class='value status'>"
                        + rs.getString("status") + "</div>");

                out.println("</div>");

                out.println("</div>");

                out.println("<div class='hospital-info'>");

                out.println("<strong>Hospital Reg. No.:</strong> WMC/NCR-95/2023");

                out.println("<br>");

                out.println("Hospital Contact: 9404064640");

                out.println("</div>");

                out.println("<div class='buttons'>");

                out.println("<button class='btn print-btn' onclick='window.print()'>Print Appointment Slip</button>");

                out.println("<a href='appointment-status.html' class='btn'>Check Status</a>");

                out.println("<a href='index.html' class='btn'>Back to Home</a>");

                out.println("</div>");

                out.println("</div>");

            } else {

                out.println("<div class='slip'>");

                out.println("<div class='error'>");

                out.println("<h2>Appointment Not Found</h2>");

                out.println("<p>Please check your Appointment ID and Mobile Number.</p>");

                out.println("<a href='appointment-status.html' class='btn'>Check Again</a>");

                out.println("</div>");

                out.println("</div>");
            }

            out.println("</div>");

            out.println("</body>");

            out.println("</html>");

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h2>Unable to generate appointment slip.</h2>");
        }
    }
}