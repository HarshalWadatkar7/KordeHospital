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
import jakarta.servlet.http.HttpSession;

@WebServlet("/AppointmentListServlet")
public class AppointmentListServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("admin-login.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String sql = "SELECT * FROM appointments ORDER BY id DESC";

        try {

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Appointment List</title>");

            out.println("<style>");

            out.println("body{font-family:Arial;margin:0;background:#f5fafa;}");
            out.println("header{background:#0b6e8e;color:white;padding:20px;text-align:center;}");
            out.println("h1{margin:0;}");
            out.println(".container{padding:30px;overflow-x:auto;}");
            out.println("table{width:100%;border-collapse:collapse;background:white;}");
            out.println("th,td{border:1px solid #ccc;padding:10px;text-align:left;}");
            out.println("th{background:#075b75;color:white;}");
            out.println("tr:nth-child(even){background:#f2f2f2;}");
            out.println(".status{font-weight:bold;color:#0b6e8e;}");

            out.println("</style>");

            out.println("</head>");

            out.println("<body>");

            out.println("<header>");
            out.println("<h1>KORDE MULTISPECIALITY HOSPITAL</h1>");
            out.println("<p>Mother & Child Care Unit | Warud</p>");
            out.println("</header>");

            out.println("<div class='container'>");

            out.println("<h2>Appointment List</h2>");

            out.println("<table>");

            out.println("<tr>");
            out.println("<th>ID</th>");
            out.println("<th>Patient Name</th>");
            out.println("<th>Mobile</th>");
            out.println("<th>Email</th>");
            out.println("<th>Doctor</th>");
            out.println("<th>Date</th>");
            out.println("<th>Time</th>");
            out.println("<th>Reason</th>");
            out.println("<th>Status</th>");
            out.println("</tr>");

            while (rs.next()) {

                out.println("<tr>");

                out.println("<td>" + rs.getInt("id") + "</td>");

                out.println("<td>" + rs.getString("patient_name") + "</td>");

                out.println("<td>" + rs.getString("mobile") + "</td>");

                out.println("<td>" + rs.getString("email") + "</td>");

                out.println("<td>" + rs.getString("doctor") + "</td>");

                out.println("<td>" + rs.getDate("appointment_date") + "</td>");

                out.println("<td>" + rs.getTime("appointment_time") + "</td>");

                out.println("<td>" + rs.getString("reason") + "</td>");

                out.println("<td class='status'>" + rs.getString("status") + "</td>");

                out.println("</tr>");
            }

            out.println("</table>");

            out.println("</div>");

            out.println("</body>");

            out.println("</html>");

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h2>Unable to load appointments.</h2>");
        }
    }
}