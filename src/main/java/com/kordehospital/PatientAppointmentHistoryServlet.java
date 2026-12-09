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

@WebServlet("/PatientAppointmentHistoryServlet")
public class PatientAppointmentHistoryServlet extends HttpServlet {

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
            int patientId = Integer.parseInt(idText);
            Connection con = DBConnection.getConnection();

            if (con == null) {
                out.println("<h2>Database connection failed.</h2>");
                return;
            }

            String patientSql = "SELECT id, patient_name, mobile, selected_doctor FROM patients WHERE id = ?";
            PreparedStatement patientPs = con.prepareStatement(patientSql);
            patientPs.setInt(1, patientId);
            ResultSet patientRs = patientPs.executeQuery();

            if (!patientRs.next()) {
                out.println("<h2>Patient record not found.</h2>");
                patientRs.close();
                patientPs.close();
                con.close();
                return;
            }

            String patientName = patientRs.getString("patient_name");
            String mobile = patientRs.getString("mobile");
            String selectedDoctor = patientRs.getString("selected_doctor");

            patientRs.close();
            patientPs.close();

            String appointmentSql =
                    "SELECT id, doctor, appointment_date, appointment_time, reason, status " +
                    "FROM appointments WHERE mobile = ? " +
                    "ORDER BY appointment_date DESC, appointment_time DESC";

            PreparedStatement appointmentPs = con.prepareStatement(appointmentSql);
            appointmentPs.setString(1, mobile);
            ResultSet appointmentRs = appointmentPs.executeQuery();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Appointment History - " + escapeHtml(patientName) + " | KORDE HOSPITAL</title>");
            out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css'>");
            out.println("<link rel='stylesheet' href='css/admin-style.css'>");
            out.println("<script src='js/main.js'></script>");
            out.println("</head>");
            out.println("<body>");

            // Header
            out.println("<header style='background:#075b75; color:white; padding:10px 3%; display:flex; justify-content:space-between; align-items:center; position:sticky; top:0; z-index:1000; box-shadow:0 4px 16px rgba(0,0,0,0.12);'>");
            out.println("<div style='display:flex; align-items:center; gap:12px;'>");
            out.println("<div style='width:42px; height:42px; min-width:42px; max-width:42px; background:white; border-radius:10px; display:flex; align-items:center; justify-content:center; padding:2px; box-shadow:0 2px 8px rgba(0,0,0,0.15); flex-shrink:0;'><img src='images/korde-logo.png' alt='Korde Hospital Logo' style='width:36px; height:36px; max-width:36px; max-height:36px; object-fit:contain; display:block;'></div>");
            out.println("<div>");
            out.println("<h1 style='font-size:18px; font-weight:800; color:white; margin:0; text-transform:uppercase; letter-spacing:-0.2px;'>KORDE MULTISPECIALITY</h1>");
            out.println("<p style='font-size:11px; color:#bfeaf4; margin:1px 0 0; font-weight:600; text-transform:uppercase; letter-spacing:0.3px;'>MOTHER & CHILD CARE UNIT | Warud</p>");
            out.println("</div>");
            out.println("</div>");
            out.println("<button type=\'button\' class=\'menu-toggle\' id=\'menuToggle\' onclick=\'toggleMobileMenu(event)\' aria-label=\'Toggle Navigation\'>");
            out.println("<i class=\'fa-solid fa-bars\'></i>");
            out.println("</button>");
            out.println("<nav id=\'mainNav\'>");
            out.println("<a href=\'AdminDashboardServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-chart-line\'></i> Admin Dashboard</a>");
            out.println("<a href=\'AdminAppointmentsServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-calendar-check\'></i> Appointments</a>");
            out.println("<a href=\'PatientListServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; background:rgba(255,255,255,0.22); border-radius:8px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-users\'></i> Patient Records</a>");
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

            // Patient Info Box
            out.println("<div class='patient-card'>");
            out.println("<h2><i class='fa-solid fa-user'></i> Patient Information</h2>");
            out.println("<div class='patient-info'>");
            out.println("<div class='info-box'><div class='label'>Patient ID</div><div class='value'><span class='badge-id'>#" + patientId + "</span></div></div>");
            out.println("<div class='info-box'><div class='label'>Patient Name</div><div class='value'>" + escapeHtml(patientName) + "</div></div>");
            out.println("<div class='info-box'><div class='label'>Contact Number</div><div class='value'><i class='fa-solid fa-phone'></i> " + escapeHtml(mobile) + "</div></div>");
            out.println("<div class='info-box'><div class='label'>Selected Doctor</div><div class='value'>" + (selectedDoctor == null || selectedDoctor.isEmpty() ? "General OPD" : escapeHtml(selectedDoctor)) + "</div></div>");
            out.println("</div>");
            out.println("</div>");

            // Appointments Table
            out.println("<div class='history-card'>");
            out.println("<h2><i class='fa-solid fa-calendar-check'></i> Appointment Booking History</h2>");

            if (!appointmentRs.isBeforeFirst()) {
                out.println("<div class='no-history'><i class='fa-solid fa-calendar-xmark' style='font-size:28px; color:#94a3b8; display:block; margin-bottom:10px;'></i>No appointment history found for this patient under mobile: " + escapeHtml(mobile) + "</div>");
            } else {
                out.println("<div class='table-wrapper'>");
                out.println("<table style='min-width:900px;'>");
                out.println("<tr>");
                out.println("<th style='width:90px;'>Appt ID</th>");
                out.println("<th>Doctor</th>");
                out.println("<th style='width:120px;'>Date</th>");
                out.println("<th style='width:100px;'>Time</th>");
                out.println("<th>Symptoms / Reason</th>");
                out.println("<th style='width:120px;'>Status</th>");
                out.println("<th style='width:170px;'>Action</th>");
                out.println("</tr>");

                while (appointmentRs.next()) {
                    int appointmentId = appointmentRs.getInt("id");
                    String doctor = appointmentRs.getString("doctor");
                    String appointmentDate = String.valueOf(appointmentRs.getDate("appointment_date"));
                    String appointmentTime = appointmentRs.getString("appointment_time");
                    String reason = appointmentRs.getString("reason");
                    String status = appointmentRs.getString("status");

                    String statusClass = "pending";
                    if ("Confirmed".equalsIgnoreCase(status)) statusClass = "confirmed";
                    else if ("Completed".equalsIgnoreCase(status)) statusClass = "completed";
                    else if ("Cancelled".equalsIgnoreCase(status)) statusClass = "cancelled";

                    out.println("<tr>");
                    out.println("<td><span class='badge-id'>#" + appointmentId + "</span></td>");
                    out.println("<td><i class='fa-solid fa-user-doctor' style='color:#075b75;'></i> " + escapeHtml(doctor) + "</td>");
                    out.println("<td><strong>" + escapeHtml(appointmentDate) + "</strong></td>");
                    out.println("<td>" + escapeHtml(appointmentTime) + "</td>");
                    out.println("<td class='text-cell'>" + (reason == null || reason.isEmpty() ? "General Checkup" : escapeHtml(reason)) + "</td>");
                    out.println("<td><span class='status " + statusClass + "'>" + escapeHtml(status) + "</span></td>");
                    out.println("<td class='action-cell'>");
                    out.println("<div class='action-flex'>");

                    out.println("<form action='AppointmentSlipServlet' method='post' style='margin:0; display:inline;'>");
                    out.println("<input type='hidden' name='appointmentId' value='" + appointmentId + "'>");
                    out.println("<input type='hidden' name='mobile' value='" + escapeHtml(mobile) + "'>");
                    out.println("<button type='submit' class='btn-action print-btn'><i class='fa-solid fa-print'></i> Slip</button>");
                    out.println("</form>");

                    if (!"Cancelled".equalsIgnoreCase(status)) {
                        out.println("<form action='CancelAppointmentServlet' method='post' style='margin:0; display:inline;'>");
                        out.println("<input type='hidden' name='appointmentId' value='" + appointmentId + "'>");
                        out.println("<input type='hidden' name='mobile' value='" + escapeHtml(mobile) + "'>");
                        out.println("<button type='submit' class='btn-action delete-btn' onclick=\"return confirm('Are you sure you want to cancel this appointment?');\"><i class='fa-solid fa-xmark'></i> Cancel</button>");
                        out.println("</form>");
                    }

                    out.println("</div>");
                    out.println("</td>");
                    out.println("</tr>");
                }

                out.println("</table>");
                out.println("</div>");
            }

            out.println("</div>"); // End history-card

            // Bottom Actions
            out.println("<div class='actions'>");
            out.println("<a href='PatientViewServlet?id=" + patientId + "' class='btn primary-btn'><i class='fa-solid fa-user'></i> Patient Profile</a>");
            out.println("<a href='MedicalVisitHistoryServlet?patientId=" + patientId + "' class='btn primary-btn' style='background:#25855a!important;'><i class='fa-solid fa-notes-medical'></i> Visit History</a>");
            out.println("<a href='PatientListServlet' class='btn primary-btn'><i class='fa-solid fa-users'></i> Back to Patient Records</a>");
            out.println("<a href='AdminDashboardServlet' class='btn logout-btn'><i class='fa-solid fa-chart-line'></i> Admin Dashboard</a>");
            out.println("</div>");

            out.println("</div>"); // End container

            out.println("<footer>");
            out.println("<p style='margin:0; font-size:13px; color:#ffffff; font-weight:700;'>&copy; KORDE MULTISPECIALITY MOTHER & CHILD CARE UNIT | Admin Patient Registration System</p>");
            out.println("<p style='margin:4px 0 0; font-size:12px; color:#bfeaf4;'>Warud, District Amravati, Maharashtra | Hospital Reg. No.: WMC/NCR-95/2023</p>");
            out.println("</footer>");

            out.println("</body>");
            out.println("</html>");

            appointmentRs.close();
            appointmentPs.close();
            con.close();

        } catch (NumberFormatException e) {
            out.println("<h2>Invalid Patient ID.</h2>");
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h2>Unable to load appointment history: " + e.getMessage() + "</h2>");
        }
    }

    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
