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

@WebServlet("/PatientViewServlet")
public class PatientViewServlet extends HttpServlet {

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
            int id = Integer.parseInt(idText);
            Connection con = DBConnection.getConnection();

            if (con == null) {
                out.println("<h2>Database connection failed.</h2>");
                return;
            }

            // 1. Fetch Patient Info
            String sql = "SELECT * FROM patients WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                out.println("<h2>Patient record not found.</h2>");
                rs.close();
                ps.close();
                con.close();
                return;
            }

            String patientName = rs.getString("patient_name");
            String guardianName = rs.getString("guardian_name");
            double age = rs.getDouble("age");
            String gender = rs.getString("gender");
            String bloodGroup = rs.getString("blood_group");
            double weight = rs.getDouble("weight");
            String mobile = rs.getString("mobile");
            String address = rs.getString("address");
            String allergies = rs.getString("allergies");
            String medicalHistory = rs.getString("medical_history");
            String currentProblem = rs.getString("current_problem");
            String selectedDoctor = rs.getString("selected_doctor");
            String createdAt = String.valueOf(rs.getTimestamp("created_at"));

            rs.close();
            ps.close();

            // 2. Total Medical Visits
            int totalVisits = 0;
            String countVisitSql = "SELECT COUNT(*) FROM medical_visits WHERE patient_id = ?";
            PreparedStatement countVisitPs = con.prepareStatement(countVisitSql);
            countVisitPs.setInt(1, id);
            ResultSet countVisitRs = countVisitPs.executeQuery();
            if (countVisitRs.next()) {
                totalVisits = countVisitRs.getInt(1);
            }
            countVisitRs.close();
            countVisitPs.close();

            // 3. Latest Visit
            String latestVisitDate = "No Visits Yet";
            String latestDiagnosis = "No Diagnosis Recorded";
            String latestSql = "SELECT visit_date, diagnosis FROM medical_visits WHERE patient_id = ? ORDER BY visit_date DESC, id DESC LIMIT 1";
            PreparedStatement latestPs = con.prepareStatement(latestSql);
            latestPs.setInt(1, id);
            ResultSet latestRs = latestPs.executeQuery();
            if (latestRs.next()) {
                latestVisitDate = String.valueOf(latestRs.getDate("visit_date"));
                latestDiagnosis = latestRs.getString("diagnosis");
                if (latestDiagnosis == null || latestDiagnosis.trim().isEmpty()) {
                    latestDiagnosis = "Routine Checkup";
                }
            }
            latestRs.close();
            latestPs.close();

            // 4. Total Appointments
            int totalAppointments = 0;
            if (mobile != null && !mobile.trim().isEmpty()) {
                String countApptSql = "SELECT COUNT(*) FROM appointments WHERE mobile = ?";
                PreparedStatement countApptPs = con.prepareStatement(countApptSql);
                countApptPs.setString(1, mobile.trim());
                ResultSet countApptRs = countApptPs.executeQuery();
                if (countApptRs.next()) {
                    totalAppointments = countApptRs.getInt(1);
                }
                countApptRs.close();
                countApptPs.close();
            }

            // HTML Output
            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Patient Profile #" + id + " - " + escapeHtml(patientName) + " | KORDE HOSPITAL</title>");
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

            // 1. HERO PROFILE CARD
            out.println("<div class='patient-profile-card'>");
            out.println("<div class='profile-header-banner'>");
            out.println("<div class='profile-header-info'>");
            out.println("<div class='profile-avatar'><i class='fa-solid fa-user-circle'></i></div>");
            out.println("<div class='profile-name-box'>");
            out.println("<h2>" + escapeHtml(patientName) + "</h2>");
            out.println("<div class='profile-badges'>");
            out.println("<span class='badge-id'><i class='fa-solid fa-id-card'></i> Patient ID: #" + id + "</span>");
            out.println("<span class='badge-gender'><i class='fa-solid fa-venus-mars'></i> " + escapeHtml(gender) + " (" + age + " Yrs)</span>");
            if (bloodGroup != null && !bloodGroup.trim().isEmpty()) {
                out.println("<span class='badge-blood'><i class='fa-solid fa-droplet'></i> " + escapeHtml(bloodGroup) + "</span>");
            }
            out.println("<span class='badge-reg'><i class='fa-solid fa-calendar-plus'></i> Reg: " + escapeHtml(createdAt) + "</span>");
            out.println("</div>");
            out.println("</div>");
            out.println("</div>");

            // Header Action Buttons
            out.println("<div style='display:flex; gap:10px; flex-wrap:wrap;'>");
            out.println("<a href='MedicalVisitEntryServlet?patientId=" + id + "' class='btn-action' style='background:#25855a!important; color:#fff!important; padding:8px 14px!important;'><i class='fa-solid fa-plus'></i> Add Visit</a>");
            out.println("<a href='PatientEditServlet?id=" + id + "' class='btn-action edit-btn' style='padding:8px 14px!important;'><i class='fa-solid fa-pen-to-square'></i> Edit</a>");
            out.println("<a href='PatientPrintServlet?id=" + id + "' class='btn-action print-btn' style='padding:8px 14px!important;'><i class='fa-solid fa-print'></i> Print Slip</a>");
            out.println("</div>");
            out.println("</div>"); // End profile-header-banner

            // 2. KPI STATISTICS SUMMARY CARDS
            out.println("<div class='summary-grid'>");
            
            out.println("<div class='summary-box'>");
            out.println("<div class='label'><i class='fa-solid fa-notes-medical'></i> Total Medical Visits</div>");
            out.println("<div class='summary-number'>" + totalVisits + "</div>");
            out.println("</div>");

            out.println("<div class='summary-box' style='border-left-color:#3182ce;'>");
            out.println("<div class='label'><i class='fa-solid fa-calendar-check'></i> Booked Appointments</div>");
            out.println("<div class='summary-number' style='color:#3182ce;'>" + totalAppointments + "</div>");
            out.println("</div>");

            out.println("<div class='summary-box' style='border-left-color:#d69e2e;'>");
            out.println("<div class='label'><i class='fa-solid fa-calendar-day'></i> Latest Visit Date</div>");
            out.println("<div class='summary-text'>" + escapeHtml(latestVisitDate) + "</div>");
            out.println("</div>");

            out.println("<div class='summary-box' style='border-left-color:#805ad5;'>");
            out.println("<div class='label'><i class='fa-solid fa-stethoscope'></i> Latest Diagnosis</div>");
            out.println("<div class='summary-text' style='color:#6b46c1;'>" + escapeHtml(latestDiagnosis) + "</div>");
            out.println("</div>");

            out.println("</div>"); // End summary-grid

            // 3. TWO-COLUMN PATIENT INFORMATION GRID
            out.println("<div class='details-grid-2'>");

            // Left Card: Demographics & Contact
            out.println("<div class='profile-section-card'>");
            out.println("<div class='profile-section-title'><i class='fa-solid fa-id-badge'></i> Personal & Contact Details</div>");
            out.println("<div class='details'>");

            out.println("<div class='item'>");
            out.println("<div class='label'>Patient Name</div>");
            out.println("<div class='value'>" + escapeHtml(patientName) + "</div>");
            out.println("</div>");

            out.println("<div class='item'>");
            out.println("<div class='label'>Guardian / Parent</div>");
            out.println("<div class='value'>" + (guardianName == null || guardianName.isEmpty() ? "Not Provided" : escapeHtml(guardianName)) + "</div>");
            out.println("</div>");

            out.println("<div class='item'>");
            out.println("<div class='label'>Age</div>");
            out.println("<div class='value'>" + age + " Years</div>");
            out.println("</div>");

            out.println("<div class='item'>");
            out.println("<div class='label'>Gender</div>");
            out.println("<div class='value'>" + escapeHtml(gender) + "</div>");
            out.println("</div>");

            out.println("<div class='item'>");
            out.println("<div class='label'>Blood Group</div>");
            out.println("<div class='value'>" + (bloodGroup == null || bloodGroup.isEmpty() ? "Not Provided" : "<span class='badge-blood'>" + escapeHtml(bloodGroup) + "</span>") + "</div>");
            out.println("</div>");

            out.println("<div class='item'>");
            out.println("<div class='label'>Weight</div>");
            out.println("<div class='value'>" + weight + " kg</div>");
            out.println("</div>");

            out.println("<div class='item full'>");
            out.println("<div class='label'>Contact Mobile Number</div>");
            out.println("<div class='value' style='display:flex; align-items:center; gap:12px;'>");
            out.println("<span><i class='fa-solid fa-phone'></i> " + escapeHtml(mobile) + "</span>");
            if (mobile != null && !mobile.trim().isEmpty()) {
                out.println("<a href='tel:" + escapeHtml(mobile.trim()) + "' class='btn-action' style='background:#075b75!important; color:#fff!important; padding:4px 10px!important; font-size:11px!important;'><i class='fa-solid fa-phone'></i> Call</a>");
                out.println("<a href='https://wa.me/91" + escapeHtml(mobile.trim()) + "' target='_blank' class='btn-action' style='background:#25d366!important; color:#fff!important; padding:4px 10px!important; font-size:11px!important;'><i class='fa-brands fa-whatsapp'></i> WhatsApp</a>");
            }
            out.println("</div>");
            out.println("</div>");

            out.println("<div class='item full'>");
            out.println("<div class='label'>Assigned Doctor / Department</div>");
            out.println("<div class='value' style='color:#075b75;'><i class='fa-solid fa-user-doctor'></i> " + (selectedDoctor == null || selectedDoctor.isEmpty() ? "General OPD" : escapeHtml(selectedDoctor)) + "</div>");
            out.println("</div>");

            out.println("<div class='item full'>");
            out.println("<div class='label'>Residential Address</div>");
            out.println("<div class='value'><i class='fa-solid fa-location-dot' style='color:#dc2626;'></i> " + (address == null || address.isEmpty() ? "Not Provided" : escapeHtml(address)) + "</div>");
            out.println("</div>");

            out.println("</div>"); // End details
            out.println("</div>"); // End profile-section-card

            // Right Card: Clinical & Medical Background
            out.println("<div class='profile-section-card'>");
            out.println("<div class='profile-section-title'><i class='fa-solid fa-heart-pulse'></i> Clinical & Medical History</div>");
            out.println("<div class='details'>");

            // Allergies
            out.println("<div class='item full'>");
            out.println("<div class='label'>Known Allergies</div>");
            if (allergies != null && !allergies.trim().isEmpty() && !allergies.equalsIgnoreCase("None") && !allergies.equalsIgnoreCase("No")) {
                out.println("<div class='value' style='color:#b91c1c; background:#fee2e2; padding:8px 12px; border-radius:6px; border:1px solid #fca5a5;'><i class='fa-solid fa-triangle-exclamation'></i> " + escapeHtml(allergies) + "</div>");
            } else {
                out.println("<div class='value' style='color:#15803d;'><i class='fa-solid fa-check-circle'></i> No Allergies Reported</div>");
            }
            out.println("</div>");

            // Past Medical History
            out.println("<div class='item full'>");
            out.println("<div class='label'>Past Medical History</div>");
            out.println("<div class='value' style='background:#f8fafc; padding:8px 12px; border-radius:6px;'>" + (medicalHistory == null || medicalHistory.trim().isEmpty() || medicalHistory.equalsIgnoreCase("None") ? "No significant past medical conditions reported." : escapeHtml(medicalHistory)) + "</div>");
            out.println("</div>");

            // Current Problem / Chief Complaints
            out.println("<div class='item full'>");
            out.println("<div class='label'>Current Health Problem / Symptoms</div>");
            out.println("<div class='value' style='background:#f0fdf4; color:#166534; padding:8px 12px; border-radius:6px; border:1px solid #bbf7d0;'><i class='fa-solid fa-notes-medical'></i> " + (currentProblem == null || currentProblem.trim().isEmpty() ? "No active complaints recorded." : escapeHtml(currentProblem)) + "</div>");
            out.println("</div>");

            // Registered Timestamp
            out.println("<div class='item full'>");
            out.println("<div class='label'>Patient Registration Timestamp</div>");
            out.println("<div class='value' style='font-size:12.5px; color:#64748b;'><i class='fa-solid fa-clock'></i> " + escapeHtml(createdAt) + "</div>");
            out.println("</div>");

            out.println("</div>"); // End details
            out.println("</div>"); // End profile-section-card

            out.println("</div>"); // End details-grid-2

            // 4. EMBEDDED MEDICAL VISITS HISTORY SECTION
            out.println("<div class='embedded-table-card'>");
            out.println("<div class='embedded-table-header'>");
            out.println("<h3><i class='fa-solid fa-notes-medical'></i> Recent Medical Visits for this Patient</h3>");
            out.println("<div>");
            out.println("<a href='MedicalVisitEntryServlet?patientId=" + id + "' class='btn-action' style='background:#25855a!important; color:#fff!important;'><i class='fa-solid fa-plus'></i> Add New Visit</a>");
            out.println("<a href='MedicalVisitHistoryServlet?patientId=" + id + "' class='btn-action history-btn' style='margin-left:6px;'><i class='fa-solid fa-list'></i> Full Visit History (" + totalVisits + ")</a>");
            out.println("</div>");
            out.println("</div>");

            String visitListSql = "SELECT id, visit_date, diagnosis, prescription, doctor_notes FROM medical_visits WHERE patient_id = ? ORDER BY visit_date DESC, id DESC LIMIT 5";
            PreparedStatement visitListPs = con.prepareStatement(visitListSql);
            visitListPs.setInt(1, id);
            ResultSet visitListRs = visitListPs.executeQuery();

            if (!visitListRs.isBeforeFirst()) {
                out.println("<div class='no-visit'><i class='fa-solid fa-clipboard-question' style='font-size:24px; color:#94a3b8; display:block; margin-bottom:8px;'></i>No medical visits have been recorded for this patient yet.<br><a href='MedicalVisitEntryServlet?patientId=" + id + "' style='color:#075b75; font-weight:700; margin-top:8px; display:inline-block;'><i class='fa-solid fa-plus'></i> Record First Medical Visit</a></div>");
            } else {
                out.println("<div style='overflow-x:auto;'>");
                out.println("<table style='min-width:850px;'>");
                out.println("<tr>");
                out.println("<th style='width:90px;'>Visit ID</th>");
                out.println("<th style='width:120px;'>Visit Date</th>");
                out.println("<th>Diagnosis</th>");
                out.println("<th>Prescription</th>");
                out.println("<th>Doctor Notes</th>");
                out.println("<th style='width:160px;'>Actions</th>");
                out.println("</tr>");

                while (visitListRs.next()) {
                    int vId = visitListRs.getInt("id");
                    String vDate = String.valueOf(visitListRs.getDate("visit_date"));
                    String vDiag = visitListRs.getString("diagnosis");
                    String vPres = visitListRs.getString("prescription");
                    String vNotes = visitListRs.getString("doctor_notes");

                    out.println("<tr>");
                    out.println("<td><span class='badge-id'>#" + vId + "</span></td>");
                    out.println("<td><strong>" + escapeHtml(vDate) + "</strong></td>");
                    out.println("<td class='text-cell'>" + (vDiag == null || vDiag.isEmpty() ? "Not Provided" : escapeHtml(vDiag)) + "</td>");
                    out.println("<td class='text-cell'>" + (vPres == null || vPres.isEmpty() ? "Not Provided" : escapeHtml(vPres)) + "</td>");
                    out.println("<td class='text-cell'>" + (vNotes == null || vNotes.isEmpty() ? "Not Provided" : escapeHtml(vNotes)) + "</td>");
                    out.println("<td class='action-cell'>");
                    out.println("<div class='action-flex'>");
                    out.println("<a href='MedicalVisitEditServlet?id=" + vId + "' class='btn-action edit-btn'><i class='fa-solid fa-pen-to-square'></i> Edit</a>");
                    out.println("<a href='MedicalVisitPrintServlet?id=" + vId + "' class='btn-action print-btn'><i class='fa-solid fa-print'></i> Print</a>");
                    out.println("</div>");
                    out.println("</td>");
                    out.println("</tr>");
                }
                out.println("</table>");
                out.println("</div>");
            }
            visitListRs.close();
            visitListPs.close();
            out.println("</div>"); // End embedded-table-card

            // 5. EMBEDDED APPOINTMENTS HISTORY SECTION
            out.println("<div class='embedded-table-card'>");
            out.println("<div class='embedded-table-header'>");
            out.println("<h3><i class='fa-solid fa-calendar-check'></i> Appointments Booked by this Patient</h3>");
            if (mobile != null && !mobile.trim().isEmpty()) {
                out.println("<a href='PatientAppointmentHistoryServlet?id=" + id + "' class='btn-action' style='background:#3182ce!important; color:#fff!important;'><i class='fa-solid fa-list'></i> All Appointments (" + totalAppointments + ")</a>");
            }
            out.println("</div>");

            if (mobile == null || mobile.trim().isEmpty()) {
                out.println("<div class='no-history'>No mobile number available to query appointment records.</div>");
            } else {
                String apptSql = "SELECT id, doctor, appointment_date, appointment_time, reason, status FROM appointments WHERE mobile = ? ORDER BY appointment_date DESC, appointment_time DESC LIMIT 5";
                PreparedStatement apptPs = con.prepareStatement(apptSql);
                apptPs.setString(1, mobile.trim());
                ResultSet apptRs = apptPs.executeQuery();

                if (!apptRs.isBeforeFirst()) {
                    out.println("<div class='no-history'><i class='fa-solid fa-calendar-xmark' style='font-size:24px; color:#94a3b8; display:block; margin-bottom:8px;'></i>No appointments booked under mobile number: " + escapeHtml(mobile) + "</div>");
                } else {
                    out.println("<div style='overflow-x:auto;'>");
                    out.println("<table style='min-width:850px;'>");
                    out.println("<tr>");
                    out.println("<th style='width:90px;'>Appt ID</th>");
                    out.println("<th>Consulting Doctor</th>");
                    out.println("<th style='width:120px;'>Date</th>");
                    out.println("<th style='width:100px;'>Time</th>");
                    out.println("<th>Symptoms / Reason</th>");
                    out.println("<th style='width:120px;'>Status</th>");
                    out.println("</tr>");

                    while (apptRs.next()) {
                        int aId = apptRs.getInt("id");
                        String aDoc = apptRs.getString("doctor");
                        String aDate = String.valueOf(apptRs.getDate("appointment_date"));
                        String aTime = apptRs.getString("appointment_time");
                        String aReason = apptRs.getString("reason");
                        String aStatus = apptRs.getString("status");

                        String statusClass = "pending";
                        if ("Confirmed".equalsIgnoreCase(aStatus)) statusClass = "confirmed";
                        else if ("Completed".equalsIgnoreCase(aStatus)) statusClass = "completed";
                        else if ("Cancelled".equalsIgnoreCase(aStatus)) statusClass = "cancelled";

                        out.println("<tr>");
                        out.println("<td><span class='badge-id'>#" + aId + "</span></td>");
                        out.println("<td><i class='fa-solid fa-user-doctor' style='color:#075b75;'></i> " + escapeHtml(aDoc) + "</td>");
                        out.println("<td><strong>" + escapeHtml(aDate) + "</strong></td>");
                        out.println("<td>" + escapeHtml(aTime) + "</td>");
                        out.println("<td class='text-cell'>" + (aReason == null || aReason.isEmpty() ? "General Consultation" : escapeHtml(aReason)) + "</td>");
                        out.println("<td><span class='status " + statusClass + "'>" + escapeHtml(aStatus) + "</span></td>");
                        out.println("</tr>");
                    }
                    out.println("</table>");
                    out.println("</div>");
                }
                apptRs.close();
                apptPs.close();
            }
            out.println("</div>"); // End embedded-table-card

            // 6. BOTTOM NAVIGATION ACTION BUTTONS
            out.println("<div class='actions'>");
            out.println("<a href='MedicalVisitEntryServlet?patientId=" + id + "' class='btn primary-btn' style='background:#25855a!important;'><i class='fa-solid fa-plus'></i> Add Medical Visit</a>");
            out.println("<a href='MedicalVisitHistoryServlet?patientId=" + id + "' class='btn primary-btn'><i class='fa-solid fa-notes-medical'></i> Visit History (" + totalVisits + ")</a>");
            out.println("<a href='PatientPrintServlet?id=" + id + "' class='btn primary-btn' style='background:#0d9488!important;'><i class='fa-solid fa-print'></i> Print Patient Slip</a>");
            out.println("<a href='PatientAppointmentHistoryServlet?id=" + id + "' class='btn primary-btn' style='background:#3182ce!important;'><i class='fa-solid fa-calendar-check'></i> Appointment History</a>");
            out.println("<a href='PatientEditServlet?id=" + id + "' class='btn primary-btn' style='background:#d69e2e!important;'><i class='fa-solid fa-pen-to-square'></i> Edit Patient Details</a>");
            out.println("<a href='PatientListServlet' class='btn primary-btn'><i class='fa-solid fa-users'></i> Back to Patient Records</a>");
            out.println("<a href='AdminDashboardServlet' class='btn logout-btn'><i class='fa-solid fa-chart-line'></i> Admin Dashboard</a>");
            out.println("</div>");

            out.println("</div>"); // End patient-profile-card
            out.println("</div>"); // End container

            // Footer
            out.println("<footer>");
            out.println("<p style='margin:0; font-size:13px; color:#ffffff; font-weight:700;'>&copy; KORDE MULTISPECIALITY MOTHER & CHILD CARE UNIT | Admin Patient Registration System</p>");
            out.println("<p style='margin:4px 0 0; font-size:12px; color:#bfeaf4;'>Warud, District Amravati, Maharashtra | Hospital Reg. No.: WMC/NCR-95/2023</p>");
            out.println("</footer>");

            out.println("</body>");
            out.println("</html>");

            con.close();

        } catch (NumberFormatException e) {
            out.println("<h2>Invalid Patient ID.</h2>");
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h2>Unable to load patient details: " + e.getMessage() + "</h2>");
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
