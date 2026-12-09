package com.kordehospital;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/CheckAvailableSlotsServlet")
public class CheckAvailableSlotsServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String doctor = request.getParameter("doctor");
        String date = request.getParameter("date");

        response.setContentType("application/json;charset=UTF-8");

        PrintWriter out = response.getWriter();

        if (doctor == null || doctor.trim().isEmpty()
                || date == null || date.trim().isEmpty()) {

            out.print("[]");
            return;
        }

        String sql = "SELECT appointment_time FROM appointments "
                + "WHERE doctor = ? "
                + "AND appointment_date = ? "
                + "AND status <> 'Cancelled'";

        try {

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, doctor);
            ps.setString(2, date);

            ResultSet rs = ps.executeQuery();

            StringBuilder json = new StringBuilder();

            json.append("[");

            boolean first = true;

            while (rs.next()) {

                if (!first) {
                    json.append(",");

                }

                String time = rs.getString("appointment_time");

                if (time.length() >= 5) {
                    time = time.substring(0, 5);
                }

                json.append("\"");
                json.append(time);
                json.append("\"");

                first = false;
            }

            json.append("]");

            out.print(json.toString());

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            out.print("[]");
        }
    }
}