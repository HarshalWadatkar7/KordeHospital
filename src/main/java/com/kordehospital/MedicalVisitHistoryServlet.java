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

@WebServlet("/MedicalVisitHistoryServlet")
public class MedicalVisitHistoryServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("admin-login.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String idText = request.getParameter("patientId");
        if (idText == null || idText.trim().isEmpty()) {
            idText = request.getParameter("patient_id");
        }
        if (idText == null || idText.trim().isEmpty()) {
            idText = request.getParameter("id");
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

            String patientSql =
                    "SELECT patient_name, mobile, selected_doctor " +
                    "FROM patients WHERE id = ?";

            PreparedStatement patientPs =
                    con.prepareStatement(patientSql);

            patientPs.setInt(1, patientId);

            ResultSet patientRs =
                    patientPs.executeQuery();

            if (!patientRs.next()) {

                out.println("<h2>Patient record not found.</h2>");

                patientRs.close();
                patientPs.close();
                con.close();

                return;
            }

            String patientName =
                    patientRs.getString("patient_name");

            String mobile =
                    patientRs.getString("mobile");

            String selectedDoctor =
                    patientRs.getString("selected_doctor");

            patientRs.close();
            patientPs.close();

            String visitSql =
                    "SELECT id, visit_date, diagnosis, prescription, doctor_notes " +
                    "FROM medical_visits " +
                    "WHERE patient_id = ? " +
                    "ORDER BY visit_date DESC, id DESC";

            PreparedStatement visitPs =
                    con.prepareStatement(visitSql);

            visitPs.setInt(1, patientId);

            ResultSet visitRs =
                    visitPs.executeQuery();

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
                    "<title>Medical Visit History | KORDE MULTISPECIALITY HOSPITAL</title>"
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
            out.println("<div class='container'>");

            out.println("<div class='patient-card'>");

            out.println(
                    "<h2>Patient Information</h2>"
            );

            out.println("<div class='patient-info'>");

            out.println(
                    "<div class='info-box'>"
                    + "<div class='label'>Patient ID</div>"
                    + "<div class='value'>"
                    + patientId
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='info-box'>"
                    + "<div class='label'>Patient Name</div>"
                    + "<div class='value'>"
                    + patientName
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='info-box'>"
                    + "<div class='label'>Contact Number</div>"
                    + "<div class='value'>"
                    + mobile
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='info-box'>"
                    + "<div class='label'>Selected Doctor</div>"
                    + "<div class='value'>"
                    + (selectedDoctor == null || selectedDoctor.isEmpty()
                            ? "Not Provided"
                            : selectedDoctor)
                    + "</div>"
                    + "</div>"
            );

            out.println("</div>");

            out.println("</div>");

            out.println("<div class='history-card'>");

            out.println(
                    "<h2>Medical Visit History</h2>"
            );

            if (!visitRs.isBeforeFirst()) {

                out.println(
                        "<div class='no-record'>No medical visit records found for this patient.</div>"
                );

            } else {

                out.println("<div class='table-wrapper'>");

                out.println("<table style='min-width:850px;'>");

                out.println("<tr>");

                out.println("<th>Visit ID</th>");
                out.println("<th>Visit Date</th>");
                out.println("<th>Diagnosis</th>");
                out.println("<th>Prescription</th>");
                out.println("<th>Doctor Notes</th>");
                out.println("<th>Action</th>");

                out.println("</tr>");

                while (visitRs.next()) {

                    int visitId =
                            visitRs.getInt("id");

                    String visitDate =
                            String.valueOf(
                                    visitRs.getDate("visit_date")
                            );

                    String diagnosis =
                            visitRs.getString("diagnosis");

                    String prescription =
                            visitRs.getString("prescription");

                    String doctorNotes =
                            visitRs.getString("doctor_notes");

                    out.println("<tr>");

                    out.println(
                            "<td>"
                            + visitId
                            + "</td>"
                    );

                    out.println(
                            "<td>"
                            + visitDate
                            + "</td>"
                    );

                    out.println(
                            "<td class='text-cell'>"
                            + (diagnosis == null || diagnosis.isEmpty()
                                    ? "Not Provided"
                                    : diagnosis)
                            + "</td>"
                    );

                    out.println(
                            "<td class='text-cell'>"
                            + (prescription == null || prescription.isEmpty()
                                    ? "Not Provided"
                                    : prescription)
                            + "</td>"
                    );

                    out.println(
                            "<td class='text-cell'>"
                            + (doctorNotes == null || doctorNotes.isEmpty()
                                    ? "Not Provided"
                                    : doctorNotes)
                            + "</td>"
                    );

                    out.println("<td class='action-cell'>");
                    out.println("<div class='action-flex'>");
                    out.println("<a href='MedicalVisitEditServlet?id=" + visitId + "' class='btn-action edit-btn'><i class='fa-solid fa-pen-to-square'></i> Edit</a>");
                    out.println("<a href='MedicalVisitPrintServlet?id=" + visitId + "' class='btn-action print-btn'><i class='fa-solid fa-print'></i> Print</a>");
                    out.println("<a href='MedicalVisitDeleteServlet?id=" + visitId + "&patientId=" + patientId + "' class='btn-action delete-btn' onclick=\"return confirm('Are you sure you want to delete this medical visit record?');\"><i class='fa-solid fa-trash'></i> Delete</a>");
                    out.println("</div>");
                    out.println("</td>");

                    out.println("</tr>");
                }

                out.println("</table>");

                out.println("</div>");
            }

            out.println("</div>");

            out.println("<div class='actions'>");

            out.println(
                    "<a href='MedicalVisitEntryServlet?patientId="
                    + patientId
                    + "' class='btn add-btn'><i class=\'fa-solid fa-plus\'></i> Add Medical Visit</a>"
            );

            out.println(
                    "<a href='PatientViewServlet?id="
                    + patientId
                    + "' class='btn'>View Patient</a>"
            );

            out.println(
                    "<a href='PatientAppointmentHistoryServlet?id="
                    + patientId
                    + "' class='btn'>Appointment History</a>"
            );

            out.println(
                    "<a href='PatientListServlet' class='btn back'>Back to Patient List</a>"
            );

            out.println(
                    "<a href='AdminDashboardServlet' class='btn'><i class=\'fa-solid fa-chart-line\'></i> Dashboard</a>"
            );

            out.println("</div>");

            out.println("</div>");

                                    out.println("<footer>");
            out.println("<p style='margin:0; font-size:13px; color:#ffffff; font-weight:700;'>&copy; KORDE MULTISPECIALITY MOTHER & CHILD CARE UNIT | Admin Patient Registration System</p>");
            out.println("<p style='margin:4px 0 0; font-size:12px; color:#bfeaf4;'>Warud, District Amravati, Maharashtra | Hospital Reg. No.: WMC/NCR-95/2023</p>");
            out.println("</footer>");

            out.println("<script type='text/javascript'>");
            out.println("</script>");
            out.println("</body>");

            out.println("</html>");

            visitRs.close();
            visitPs.close();
            con.close();

        } catch (NumberFormatException e) {

            out.println("<h2>Invalid Patient ID.</h2>");

        } catch (Exception e) {

            e.printStackTrace();

            out.println(
                    "<h2>Unable to load medical visit history.</h2>"
            );
        }
    }
}
