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

@WebServlet("/MedicalVisitListServlet")
public class MedicalVisitListServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("admin-login.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String search = request.getParameter("search");

        if (search == null) {
            search = "";
        }

        String sql =
                "SELECT mv.id, mv.patient_id, p.patient_name, " +
                "mv.visit_date, mv.diagnosis, mv.prescription, mv.doctor_notes " +
                "FROM medical_visits mv " +
                "INNER JOIN patients p ON mv.patient_id = p.id " +
                "WHERE p.patient_name LIKE ? " +
                "OR CAST(mv.patient_id AS CHAR) LIKE ? " +
                "OR CAST(mv.id AS CHAR) LIKE ? " +
                "ORDER BY mv.visit_date DESC, mv.id DESC";

        try {

            Connection con = DBConnection.getConnection();

            if (con == null) {
                out.println("<h2>Database connection failed.</h2>");
                return;
            }

            PreparedStatement ps = con.prepareStatement(sql);

            String keyword = "%" + search.trim() + "%";

            ps.setString(1, keyword);
            ps.setString(2, keyword);
            ps.setString(3, keyword);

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
                    "<title>Medical Visits | KORDE MULTISPECIALITY HOSPITAL</title>"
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
            out.println("</div>");
            out.println("<button type=\'button\' class=\'menu-toggle\' id=\'menuToggle\' onclick=\'toggleMobileMenu(event)\' aria-label=\'Toggle Navigation\'>");
            out.println("<i class=\'fa-solid fa-bars\'></i>");
            out.println("</button>");
            out.println("<nav id=\'mainNav\'>");
            out.println("<a href=\'AdminDashboardServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-chart-line\'></i> Admin Dashboard</a>");
            out.println("<a href=\'AdminAppointmentsServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-calendar-check\'></i> Appointments</a>");
            out.println("<a href=\'PatientListServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-users\'></i> Patient Records</a>");
            out.println("<a href=\'patient-entry.html\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-user-plus\'></i> New Patient Registration</a>");
            out.println("<a href=\'AdminContentServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-file-pen\'></i> Content Manager</a> <a href=\'MedicalVisitListServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; background:rgba(255,255,255,0.22); border-radius:8px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-notes-medical\'></i> Medical Visit Records</a>");
            out.println("<a href=\'index.html\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-house\'></i> Main Website Home</a>");
            out.println("<a href=\'AdminLogoutServlet\' style=\'background:white; color:#075b75; text-decoration:none; padding:7px 14px; border-radius:8px; font-size:13px; font-weight:700; display:inline-flex; align-items:center; gap:6px; margin-left:6px;\'><i class=\'fa-solid fa-right-from-bracket\'></i> Logout</a>");
            out.println("</nav>");
            out.println("</header>");
            out.println("<script>");
            out.println("function toggleMobileMenu(e){if(e)e.stopPropagation();var m=document.getElementById('mainNav');var b=document.getElementById('menuToggle');if(m){m.classList.toggle('active');if(b){var i=b.querySelector('i');if(i){i.className=m.classList.contains('active')?'fa-solid fa-xmark':'fa-solid fa-bars';}}}}");
            out.println("document.addEventListener('click',function(e){var m=document.getElementById('mainNav');var b=document.getElementById('menuToggle');if(m&&m.classList.contains('active')){if(!m.contains(e.target)&&!b.contains(e.target)){m.classList.remove('active');if(b){var i=b.querySelector('i');if(i)i.className='fa-solid fa-bars';}}}});");
            out.println("</script>");
            out.println("<main class='container'>");

            out.println(
                    "<h2 class='title'>Medical Visits Management</h2>"
            );

            out.println(
                    "<p class='subtitle'>View and manage patient medical visit records</p>"
            );

            out.println("<div class='filter'>");

            out.println(
                    "<form method='get' action='MedicalVisitListServlet' class='filter-form'>"
            );

            out.println(
                    "<input type='text' name='search' class='filter-input' placeholder='Search by Patient Name, Patient ID or Visit ID' value='"
                    + search.replace("'", "&#39;")
                    + "'>"
            );

            out.println(
                    "<button type='submit' class='search-btn'><i class='fa-solid fa-magnifying-glass'></i> Search</button>"
            );

            out.println(
                    "<a href='MedicalVisitListServlet' class='clear-btn'><i class='fa-solid fa-rotate-left'></i> Clear</a>"
            );

            out.println("</form>");

            out.println("</div>");

            out.println("<div class='table-box'>");

            if (!rs.isBeforeFirst()) {

                out.println(
                        "<div class='empty'>No medical visits found.</div>"
                );

            } else {

                out.println("<table style='min-width:1050px;'>");

                out.println("<tr>");

                out.println("<th>Visit ID</th>");
                out.println("<th>Patient ID</th>");
                out.println("<th>Patient Name</th>");
                out.println("<th>Visit Date</th>");
                out.println("<th>Diagnosis</th>");
                out.println("<th>Prescription</th>");
                out.println("<th>Doctor Notes</th>");
                out.println("<th>Action</th>");

                out.println("</tr>");

                while (rs.next()) {

                    int visitId =
                            rs.getInt("id");

                    int patientId =
                            rs.getInt("patient_id");

                    String patientName =
                            rs.getString("patient_name");

                    String visitDate =
                            String.valueOf(
                                    rs.getDate("visit_date")
                            );

                    String diagnosis =
                            rs.getString("diagnosis");

                    String prescription =
                            rs.getString("prescription");

                    String doctorNotes =
                            rs.getString("doctor_notes");

                    if (diagnosis == null ||
                            diagnosis.trim().isEmpty()) {

                        diagnosis = "Not Provided";
                    }

                    if (prescription == null ||
                            prescription.trim().isEmpty()) {

                        prescription = "Not Provided";
                    }

                    if (doctorNotes == null ||
                            doctorNotes.trim().isEmpty()) {

                        doctorNotes = "Not Provided";
                    }

                    out.println("<tr>");

                    out.println(
                            "<td>"
                            + visitId
                            + "</td>"
                    );

                    out.println(
                            "<td>"
                            + patientId
                            + "</td>"
                    );

                    out.println(
                            "<td>"
                            + patientName
                            + "</td>"
                    );

                    out.println(
                            "<td>"
                            + visitDate
                            + "</td>"
                    );

                    out.println(
                            "<td>"
                            + diagnosis
                            + "</td>"
                    );

                    out.println(
                            "<td>"
                            + prescription
                            + "</td>"
                    );

                    out.println(
                            "<td>"
                            + doctorNotes
                            + "</td>"
                    );

                    out.println("<td class='action-cell'>");
                    out.println("<div class='action-flex'>");
                    out.println("<a href='PatientViewServlet?id=" + patientId + "' class='btn-action view-btn'><i class='fa-solid fa-user'></i> Profile</a>");
                    out.println("<a href='MedicalVisitHistoryServlet?patientId=" + patientId + "' class='btn-action history-btn'><i class='fa-solid fa-notes-medical'></i> History</a>");
                    out.println("<a href='MedicalVisitEditServlet?id=" + visitId + "' class='btn-action edit-btn'><i class='fa-solid fa-pen-to-square'></i> Edit</a>");
                    out.println("<a href='MedicalVisitPrintServlet?id=" + visitId + "' class='btn-action print-btn'><i class='fa-solid fa-print'></i> Print</a>");
                    out.println("<a href='MedicalVisitDeleteServlet?id=" + visitId + "&patientId=" + patientId + "' class='btn-action delete-btn' onclick=\"return confirm('Are you sure you want to delete this medical visit?');\"><i class='fa-solid fa-trash'></i> Delete</a>");
                    out.println("</div>");
                    out.println("</td>");

                    out.println("</tr>");
                }

                out.println("</table>");
            }

            out.println("</div>");

            out.println("<div class='bottom-actions'>");

            out.println(
                    "<a href='MedicalVisitEntryServlet' class='main-btn'><i class=\'fa-solid fa-plus\'></i> Add Medical Visit</a>"
            );

            out.println(
                    "<a href='PatientListServlet' class='main-btn'><i class=\'fa-solid fa-users\'></i> Patient Management</a>"
            );

            out.println(
                    "<a href='AdminDashboardServlet' class='main-btn'><i class=\'fa-solid fa-chart-line\'></i> Dashboard</a>"
            );

            out.println(
                    "<a href='AdminLogoutServlet' class='main-btn dashboard-btn'>Logout</a>"
            );

            out.println("</div>");

            out.println("</main>");

                                    out.println("<footer>");
            out.println("<p style='margin:0; font-size:13px; color:#ffffff; font-weight:700;'>&copy; KORDE MULTISPECIALITY MOTHER & CHILD CARE UNIT | Admin Patient Registration System</p>");
            out.println("<p style='margin:4px 0 0; font-size:12px; color:#bfeaf4;'>Warud, District Amravati, Maharashtra | Hospital Reg. No.: WMC/NCR-95/2023</p>");
            out.println("</footer>");

            out.println("<script type='text/javascript'>");
            out.println("</script>");
            out.println("</body>");

            out.println("</html>");

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {

            e.printStackTrace();

            out.println(
                    "<h2>Unable to load medical visits.</h2>"
            );
        }
    }
}
