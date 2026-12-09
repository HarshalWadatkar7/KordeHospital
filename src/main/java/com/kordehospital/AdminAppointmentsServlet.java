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

@WebServlet("/AdminAppointmentsServlet")
public class AdminAppointmentsServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("admin-login.html");
            return;
        }

        String patient = request.getParameter("patient");
        String mobile = request.getParameter("mobile");
        String date = request.getParameter("date");
        String status = request.getParameter("status");
        String updated = request.getParameter("updated");
        String deleted = request.getParameter("deleted");

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        StringBuilder sql = new StringBuilder(
                "SELECT * FROM appointments WHERE 1=1"
        );

        if (patient != null && !patient.trim().isEmpty()) {
            sql.append(" AND patient_name LIKE ?");
        }

        if (mobile != null && !mobile.trim().isEmpty()) {
            sql.append(" AND mobile LIKE ?");
        }

        if (date != null && !date.trim().isEmpty()) {
            sql.append(" AND appointment_date = ?");
        }

        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND status = ?");
        }

        sql.append(" ORDER BY appointment_date DESC, appointment_time DESC");

        try {

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(sql.toString());

            int index = 1;

            if (patient != null && !patient.trim().isEmpty()) {
                ps.setString(index++, "%" + patient + "%");
            }

            if (mobile != null && !mobile.trim().isEmpty()) {
                ps.setString(index++, "%" + mobile + "%");
            }

            if (date != null && !date.trim().isEmpty()) {
                ps.setString(index++, date);
            }

            if (status != null && !status.trim().isEmpty()) {
                ps.setString(index++, status);
            }

            ResultSet rs = ps.executeQuery();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");

            out.println("<head>");
            out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css'>");
            out.println("<link rel='stylesheet' href='css/admin-style.css'>");
            out.println("<script src='js/main.js'></script>");

            out.println("<meta charset='UTF-8'>");

            out.println(
                    "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
            );

            out.println(
                    "<title>Admin Appointments | Korde Multispeciality Hospital</title>"
            );

                                                out.println("</head>");
            out.println("<body>");
            out.println("<header style='background:#075b75; color:white; padding:10px 3%; display:flex; justify-content:space-between; align-items:center; position:sticky; top:0; z-index:1000; box-shadow:0 4px 16px rgba(0,0,0,0.12);'>");
            out.println("<div style='display:flex; align-items:center; gap:12px;'>");
            out.println("<div style='width:42px; height:42px; min-width:42px; max-width:42px; background:white; border-radius:10px; display:flex; align-items:center; justify-content:center; padding:2px; box-shadow:0 2px 8px rgba(0,0,0,0.15); flex-shrink:0;'><img src='images/korde-logo.png' alt='Korde Hospital Logo' style='width:36px; height:36px; max-width:36px; max-height:36px; object-fit:contain; display:block;'></div>");
            out.println("<div>");
            out.println("<h1 style='font-size:18px; font-weight:800; color:white; margin:0; text-transform:uppercase; letter-spacing:-0.2px;'>KORDE MULTISPECIALITY</h1>");
            out.println("<p style='font-size:11px; color:#bfeaf4; margin:1px 0 0; font-weight:600; text-transform:uppercase; letter-spacing:0.3px;'>MOTHER & CHILD CARE UNIT | Warud</p>");
            out.println("</div>");
            out.println("<div style='display:flex; align-items:center; gap:10px;'>");
            out.println("<button type=\'button\' class=\'menu-toggle\' id=\'menuToggle\' onclick=\'toggleMobileMenu(event)\' aria-label=\'Toggle Navigation\'>");
            out.println("<i class=\'fa-solid fa-bars\'></i>");
            out.println("</button>");
            out.println("</div>");
            out.println("<nav id=\'mainNav\'>");
            out.println("<a href=\'AdminDashboardServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-chart-line\'></i> Admin Dashboard</a>");
            out.println("<a href=\'AdminAppointmentsServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; background:rgba(255,255,255,0.22); border-radius:8px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-calendar-check\'></i> Appointments</a>");
            out.println("<a href=\'PatientListServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-users\'></i> Patient Records</a>");
            out.println("<a href=\'patient-entry.html\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-user-plus\'></i> New Patient Registration</a>");
            out.println("<a href=\'AdminContentServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-file-pen\'></i> Content Manager</a> <a href=\'MedicalVisitListServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-notes-medical\'></i> Medical Visit Records</a>");
            out.println("<a href=\'index.html\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-house\'></i> Main Website Home</a>");
            out.println("<a href=\'AdminLogoutServlet\' style=\'background:white; color:#075b75; text-decoration:none; padding:7px 14px; border-radius:8px; font-size:13px; font-weight:700; display:inline-flex; align-items:center; gap:6px; margin-left:6px;\'><i class=\'fa-solid fa-right-from-bracket\'></i> Logout</a>");
            out.println("</nav>");
            out.println("</header>");
            out.println("<script>");
            out.println("function toggleMobileMenu(e){if(e)e.stopPropagation();var m=document.getElementById('mainNav');var b=document.getElementById('menuToggle');if(m){m.classList.toggle('active');if(b){var i=b.querySelector('i');if(i){i.className=m.classList.contains('active')?'fa-solid fa-xmark':'fa-solid fa-bars';}}}}");
            out.println("document.addEventListener('click',function(e){var m=document.getElementById('mainNav');var b=document.getElementById('menuToggle');if(m&&m.classList.contains('active')){if(!m.contains(e.target)&&!b.contains(e.target)){m.classList.remove('active');if(b){var i=b.querySelector('i');if(i)i.className='fa-solid fa-bars';}}}});");
            out.println("</script>");
            out.println("<div class='container'>");

            out.println(
                    "<h2 style='text-align:center;color:#075b75;'>Manage Appointments</h2>"
            );

            if ("success".equals(updated)) {

                out.println(
                        "<div class='success'>"
                        + "Appointment status updated successfully!"
                        + "</div>"
                );
            }

            if ("success".equals(deleted)) {

                out.println(
                        "<div class='success' style='background:#fee2e2; color:#991b1b; border:1px solid #fca5a5;'>"
                        + "Appointment booking deleted permanently!"
                        + "</div>"
                );
            }

            out.println("<div class='filter'>");

            out.println("<h3>Search Appointments</h3>");

            out.println(
                    "<form method='get' action='AdminAppointmentsServlet'>"
            );

            out.println(
                    "<input type='text' name='patient' placeholder='Patient Name' value='"
                    + (patient == null ? "" : patient)
                    + "'>"
            );

            out.println(
                    "<input type='text' name='mobile' placeholder='Mobile Number' value='"
                    + (mobile == null ? "" : mobile)
                    + "'>"
            );

            out.println(
                    "<input type='date' name='date' value='"
                    + (date == null ? "" : date)
                    + "'>"
            );

            out.println("<select name='status'>");

            out.println("<option value=''>All Status</option>");

            out.println(
                    "<option value='Pending' "
                    + ("Pending".equals(status) ? "selected" : "")
                    + ">Pending</option>"
            );

            out.println(
                    "<option value='Confirmed' "
                    + ("Confirmed".equals(status) ? "selected" : "")
                    + ">Confirmed</option>"
            );

            out.println(
                    "<option value='Completed' "
                    + ("Completed".equals(status) ? "selected" : "")
                    + ">Completed</option>"
            );

            out.println(
                    "<option value='Cancelled' "
                    + ("Cancelled".equals(status) ? "selected" : "")
                    + ">Cancelled</option>"
            );

            out.println("</select>");

            out.println("<button type='submit'><i class='fa-solid fa-magnifying-glass'></i> Search</button>");

            out.println(
                    "<a href='AdminAppointmentsServlet' class='clear-btn'><i class='fa-solid fa-rotate-left'></i> Clear</a>"
            );

            out.println("</form>");

            out.println("</div>");

            out.println("<div class='table-box'>");

            out.println("<table>");

            out.println("<tr>");

            out.println("<th>ID</th>");
            out.println("<th>Patient</th>");
            out.println("<th>Mobile</th>");
            out.println("<th>Doctor</th>");
            out.println("<th>Date</th>");
            out.println("<th>Time</th>");
            out.println("<th>Reason</th>");
            out.println("<th>Status</th>");
            out.println("<th>Update</th>");
            out.println("<th>Reminder Notification</th>");
            out.println("<th>Delete</th>");

            out.println("</tr>");

            boolean found = false;

            while (rs.next()) {

                found = true;

                String currentStatus = rs.getString("status");

                String statusClass = "";

                if ("Pending".equals(currentStatus)) {
                    statusClass = "pending";
                } else if ("Confirmed".equals(currentStatus)) {
                    statusClass = "confirmed";
                } else if ("Completed".equals(currentStatus)) {
                    statusClass = "completed";
                } else if ("Cancelled".equals(currentStatus)) {
                    statusClass = "cancelled";
                }

                out.println("<tr>");

                out.println(
                        "<td>" + rs.getInt("id") + "</td>"
                );

                out.println(
                        "<td>" + rs.getString("patient_name") + "</td>"
                );

                out.println(
                        "<td>" + rs.getString("mobile") + "</td>"
                );

                out.println(
                        "<td>" + rs.getString("doctor") + "</td>"
                );

                out.println(
                        "<td>" + rs.getDate("appointment_date") + "</td>"
                );

                out.println(
                        "<td>" + rs.getTime("appointment_time") + "</td>"
                );

                out.println(
                        "<td>" + rs.getString("reason") + "</td>"
                );

                out.println(
                        "<td><span class='status "
                        + statusClass
                        + "'>"
                        + currentStatus
                        + "</span></td>"
                );

                out.println("<td>");

                out.println(
                        "<form method='post' action='UpdateAppointmentStatusServlet'>"
                );

                out.println(
                        "<input type='hidden' name='id' value='"
                        + rs.getInt("id")
                        + "'>"
                );

                out.println("<select name='status'>");

                out.println(
                        "<option value='Pending' "
                        + ("Pending".equals(currentStatus) ? "selected" : "")
                        + ">Pending</option>"
                );

                out.println(
                        "<option value='Confirmed' "
                        + ("Confirmed".equals(currentStatus) ? "selected" : "")
                        + ">Confirmed</option>"
                );

                out.println(
                        "<option value='Completed' "
                        + ("Completed".equals(currentStatus) ? "selected" : "")
                        + ">Completed</option>"
                );

                out.println(
                        "<option value='Cancelled' "
                        + ("Cancelled".equals(currentStatus) ? "selected" : "")
                        + ">Cancelled</option>"
                );

                out.println("</select>");

                out.println("<br><br>");

                out.println(
                        "<button type='submit'>Update</button>"
                );

                out.println("</form>");

                out.println("</td>");

                // Reminder Notification for Backend Admin
                String aMob = rs.getString("mobile");
                String aName = rs.getString("patient_name");
                String aDoc = rs.getString("doctor");
                java.sql.Date aDate = rs.getDate("appointment_date");
                java.sql.Time aTime = rs.getTime("appointment_time");
                int aId = rs.getInt("id");

                String cleanDigits = aMob != null ? aMob.replaceAll("[^0-9]", "") : "";
                String intlMobile = cleanDigits.length() == 10 ? "91" + cleanDigits : cleanDigits;
                String smsMobile = cleanDigits.length() == 10 ? "+91" + cleanDigits : cleanDigits;

                String rMsg = "Namaste " + aName + "! Reminder from KORDE MULTISPECIALITY HOSPITAL, Warud: Your appointment is scheduled with " + aDoc + " on " + aDate + " at " + aTime + ". Booking Token: #" + aId + ". OPD Helpline: 9403106464. Address: Indira Chowk, Ring Road, Warud. Please reach 10-15 mins before your time.";

                String waLink = "https://wa.me/" + intlMobile + "?text=" + java.net.URLEncoder.encode(rMsg, "UTF-8");
                String smsLink = "sms:" + smsMobile + "?body=" + java.net.URLEncoder.encode(rMsg, "UTF-8");

                out.println("<td style='white-space:nowrap;'>");
                out.println("<a href='" + waLink + "' target='_blank' style='background:#25d366; color:white; padding:6px 10px; border-radius:6px; font-size:12px; font-weight:700; text-decoration:none; display:inline-flex; align-items:center; gap:4px; margin-right:4px;' title='Send WhatsApp Reminder to Patient'><i class='fa-brands fa-whatsapp'></i> WhatsApp</a>");
                out.println("<a href='" + smsLink + "' style='background:#0284c7; color:white; padding:6px 8px; border-radius:6px; font-size:12px; font-weight:700; text-decoration:none; display:inline-flex; align-items:center; gap:4px;' title='Send SMS to Patient'><i class='fa-solid fa-comment-sms'></i> SMS</a>");
                out.println("</td>");

                out.println("<td>");
                out.println("<form method='post' action='AppointmentDeleteServlet' style='margin:0;' onsubmit=\"return confirm('Are you sure you want to permanently delete Booking #" + aId + "?');\">");
                out.println("<input type='hidden' name='id' value='" + aId + "'>");
                out.println("<button type='submit' style='background:#dc2626; color:white; border:none; padding:7px 11px; border-radius:6px; font-size:12px; font-weight:700; cursor:pointer; display:inline-flex; align-items:center; gap:4px;' title='Delete Appointment'><i class='fa-solid fa-trash'></i> Delete</button>");
                out.println("</form>");
                out.println("</td>");

                out.println("</tr>");
            }

            if (!found) {

                out.println("<tr>");

                out.println(
                        "<td colspan='11' style='text-align:center;'>"
                        + "No appointments found."
                        + "</td>"
                );

                out.println("</tr>");
            }

            out.println("</table>");

            out.println("</div>");

            out.println("<div class='actions'>");

            out.println(
                    "<a href='AdminDashboardServlet' class='btn'><i class=\'fa-solid fa-chart-line\'></i> Dashboard</a>"
            );

            out.println(
                    "<a href='AdminLogoutServlet' class='btn'>Logout</a>"
            );

            out.println("</div>");

            out.println("</div>");

            out.println("</body>");

            out.println("</html>");

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {

            e.printStackTrace();

            out.println(
                    "<h2>Unable to load appointments.</h2>"
            );
        }
    }
}
