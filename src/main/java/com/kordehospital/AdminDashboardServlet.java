package com.kordehospital;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/AdminDashboardServlet")
public class AdminDashboardServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("admin-login.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        PrintWriter out = response.getWriter();

        int total = 0;
        int pending = 0;
        int confirmed = 0;
        int completed = 0;
        int cancelled = 0;
        int todayAppointments = 0;
        int totalPatients = 0;
        int totalMedicalVisits = 0;

        Map<String, Integer> doctorCounts = new LinkedHashMap<>();
        Map<String, Integer> genderCounts = new LinkedHashMap<>();

        String statusSql =
                "SELECT status, COUNT(*) AS count " +
                "FROM appointments GROUP BY status";

        String todayCountSql =
                "SELECT COUNT(*) FROM appointments " +
                "WHERE appointment_date = CURDATE()";

        String doctorCountSql =
                "SELECT doctor, COUNT(*) AS count " +
                "FROM appointments " +
                "GROUP BY doctor";

        String patientCountSql =
                "SELECT COUNT(*) FROM patients";

        String genderCountSql =
                "SELECT gender, COUNT(*) AS count " +
                "FROM patients " +
                "GROUP BY gender";

        String medicalVisitCountSql =
                "SELECT COUNT(*) FROM medical_visits";

        String recentPatientsSql =
                "SELECT id, patient_name, guardian_name, age, gender, selected_doctor, created_at " +
                "FROM patients " +
                "ORDER BY id DESC " +
                "LIMIT 5";

        String todayListSql =
                "SELECT id, patient_name, doctor, appointment_time, status " +
                "FROM appointments " +
                "WHERE appointment_date = CURDATE() " +
                "ORDER BY appointment_time ASC";

        try {

            Connection con = DBConnection.getConnection();

            if (con == null) {
                out.println("<h2>Database connection failed.</h2>");
                return;
            }

            PreparedStatement ps =
                    con.prepareStatement(statusSql);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {

                String status = rs.getString("status");
                int count = rs.getInt("count");

                total += count;

                if ("Pending".equals(status)) {
                    pending = count;
                }

                if ("Confirmed".equals(status)) {
                    confirmed = count;
                }

                if ("Completed".equals(status)) {
                    completed = count;
                }

                if ("Cancelled".equals(status)) {
                    cancelled = count;
                }
            }

            rs.close();
            ps.close();

            PreparedStatement todayCountPs =
                    con.prepareStatement(todayCountSql);

            ResultSet todayCountRs =
                    todayCountPs.executeQuery();

            if (todayCountRs.next()) {
                todayAppointments = todayCountRs.getInt(1);
            }

            todayCountRs.close();
            todayCountPs.close();

            PreparedStatement doctorCountPs =
                    con.prepareStatement(doctorCountSql);

            ResultSet doctorCountRs =
                    doctorCountPs.executeQuery();

            while (doctorCountRs.next()) {

                String doctor =
                        doctorCountRs.getString("doctor");

                int count =
                        doctorCountRs.getInt("count");

                if (doctor == null || doctor.trim().isEmpty()) {
                    doctor = "Not Provided";
                }

                doctorCounts.put(doctor, count);
            }

            doctorCountRs.close();
            doctorCountPs.close();

            PreparedStatement patientCountPs =
                    con.prepareStatement(patientCountSql);

            ResultSet patientCountRs =
                    patientCountPs.executeQuery();

            if (patientCountRs.next()) {
                totalPatients = patientCountRs.getInt(1);
            }

            patientCountRs.close();
            patientCountPs.close();

            PreparedStatement genderCountPs =
                    con.prepareStatement(genderCountSql);

            ResultSet genderCountRs =
                    genderCountPs.executeQuery();

            while (genderCountRs.next()) {

                String gender =
                        genderCountRs.getString("gender");

                int count =
                        genderCountRs.getInt("count");

                if (gender == null || gender.trim().isEmpty()) {
                    gender = "Not Provided";
                }

                genderCounts.put(gender, count);
            }

            genderCountRs.close();
            genderCountPs.close();

            PreparedStatement medicalVisitCountPs =
                    con.prepareStatement(medicalVisitCountSql);

            ResultSet medicalVisitCountRs =
                    medicalVisitCountPs.executeQuery();

            if (medicalVisitCountRs.next()) {
                totalMedicalVisits =
                        medicalVisitCountRs.getInt(1);
            }

            medicalVisitCountRs.close();
            medicalVisitCountPs.close();

            PreparedStatement recentPatientsPs =
                    con.prepareStatement(recentPatientsSql);

            ResultSet recentPatientsRs =
                    recentPatientsPs.executeQuery();

            PreparedStatement todayListPs =
                    con.prepareStatement(todayListSql);

            ResultSet todayListRs =
                    todayListPs.executeQuery();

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
                    "<title>Admin Dashboard | KORDE MULTISPECIALITY HOSPITAL</title>"
            );

            out.println("<script src='js/chart.min.js'></script>");

            out.println("<style>");
            out.println("*{box-sizing:border-box;margin:0;padding:0;}");
            out.println("body{font-family:Arial,sans-serif;background:#f4f8fa;color:#333;overflow-x:hidden;}");
            out.println(".container{max-width:1350px;margin:auto;padding:35px 25px 50px;}");
            out.println(".welcome{margin-bottom:30px;}");
            out.println(".welcome h2{color:#075b75;font-size:30px;margin-bottom:8px;}");
            out.println(".welcome p{color:#666;font-size:15px;}");
            out.println(".stats{display:grid;grid-template-columns:repeat(4,1fr);gap:20px;margin-bottom:35px;}");
            out.println(".stat-link{text-decoration:none;color:inherit;display:block;}");
            out.println(".stat-card{background:white;border-radius:12px;padding:25px;box-shadow:0 3px 15px #d8e0e3;border-left:5px solid #0b6e8e;transition:.2s;}");
            out.println(".stat-link .stat-card:hover{transform:translateY(-2px);box-shadow:0 6px 18px #c8d4d8;}");
            out.println(".stat-card h3{font-size:15px;color:#666;font-weight:normal;margin-bottom:12px;}");
            out.println(".stat-card .number{font-size:34px;font-weight:bold;color:#075b75;}");
            out.println(".today-card{border-left-color:#0b6e8e;}");
            out.println(".pending-card{border-left-color:#d69e2e;}");
            out.println(".confirmed-card{border-left-color:#25855a;}");
            out.println(".completed-card{border-left-color:#3182ce;}");
            out.println(".cancelled-card{border-left-color:#c53030;}");
            out.println(".patient-card{border-left-color:#805ad5;}");
            out.println(".visit-card{border-left-color:#319795;}");
            out.println(".charts{display:grid;grid-template-columns:repeat(3,1fr);gap:25px;margin-bottom:35px;}");
            out.println(".chart-card{background:white;border-radius:14px;padding:25px;box-shadow:0 3px 15px #d8e0e3;min-width:0;display:flex;flex-direction:column;}");
            out.println(".chart-card h2{color:#075b75;font-size:21px;margin-bottom:20px;text-align:center;}");
            out.println(".chart-box{height:280px;position:relative;width:100%;min-height:250px;}");
            out.println(".chart-box canvas{display:block;width:100%!important;height:100%!important;}");
            out.println(".quick-actions{background:white;border-radius:14px;padding:25px;box-shadow:0 3px 15px #d8e0e3;margin-bottom:35px;}");
            out.println(".quick-actions h2{color:#075b75;text-align:center;font-size:23px;margin-bottom:20px;}");
            out.println(".quick-grid{display:grid;grid-template-columns:repeat(4,1fr);gap:15px;}");
            out.println(".quick-btn{display:block;text-align:center;padding:14px 10px;border-radius:7px;text-decoration:none;color:white;font-size:14px;font-weight:bold;transition:.2s;}");
            out.println(".quick-btn:hover{transform:translateY(-2px);}");
            out.println(".add-patient-btn{background:#805ad5;}");
            out.println(".add-visit-btn{background:#25855a;}");
            out.println(".manage-patient-btn{background:#0b6e8e;}");
            out.println(".manage-visit-btn{background:#3182ce;}");
            out.println(".section-box{background:white;border-radius:14px;padding:25px;box-shadow:0 3px 15px #d8e0e3;margin-bottom:35px;overflow-x:auto;}");
            out.println(".section-header{display:flex;justify-content:space-between;align-items:center;gap:15px;margin-bottom:20px;}");
            out.println(".section-header h2{color:#075b75;font-size:23px;}");
            out.println(".date-label{color:#777;font-size:14px;}");
            out.println(".status{display:inline-block;padding:6px 12px;border-radius:20px;font-size:12px;font-weight:bold;}");
            out.println(".pending{background:#fff4d6;color:#946200;}");
            out.println(".confirmed{background:#def7e8;color:#176b3a;}");
            out.println(".completed{background:#e0efff;color:#1761a0;}");
            out.println(".cancelled{background:#ffe1e1;color:#a51d1d;}");
            out.println(".default-status{background:#eeeeee;color:#555;}");
            out.println(".view-btn{display:inline-block;background:#0b6e8e;color:white;text-decoration:none;padding:8px 13px;border-radius:5px;font-size:13px;}");
            out.println(".view-btn:hover{background:#075b75;}");
            out.println(".update-form{display:flex;align-items:center;gap:8px;}");
            out.println(".update-select{padding:8px;border:1px solid #ccc;border-radius:5px;background:white;font-size:13px;}");
            out.println(".update-btn{padding:8px 13px;border:none;border-radius:5px;background:#0b6e8e;color:white;cursor:pointer;font-size:13px;}");
            out.println(".update-btn:hover{background:#075b75;}");
            out.println(".no-data{text-align:center;padding:30px;color:#777;}");
            out.println(".actions{display:flex;justify-content:center;gap:15px;flex-wrap:wrap;margin-top:10px;margin-bottom:30px;}");
            out.println("@media screen and (max-width:1000px){.stats{grid-template-columns:repeat(2,1fr);}.charts{grid-template-columns:1fr 1fr;}.quick-grid{grid-template-columns:repeat(2,1fr);}}");
            out.println("@media screen and (max-width:768px){.container{padding:30px 15px 40px;}.welcome h2{font-size:26px;}.stats{grid-template-columns:1fr;}.charts{grid-template-columns:1fr;}.chart-card{padding:18px;}.chart-box{height:280px;}.quick-grid{grid-template-columns:1fr;}.section-box{padding:18px;}.section-header{flex-direction:column;align-items:flex-start;}.update-form{flex-direction:column;align-items:stretch;}.update-select{width:100%;}.update-btn{width:100%;}.actions{flex-direction:column;}}");
            out.println("</style>");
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
            out.println("<a href=\'AdminDashboardServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; background:rgba(255,255,255,0.22); border-radius:8px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-chart-line\'></i> Admin Dashboard</a>");
            out.println("<a href=\'AdminAppointmentsServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-calendar-check\'></i> Appointments</a>");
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
            out.println("<main class='container'>");

            out.println("<div class='welcome'>");

            out.println(
                    "<h2>Admin Dashboard</h2>"
            );

            out.println(
                    "<p>Manage and monitor hospital records from one place.</p>"
            );

            out.println("</div>");

            out.println("<div class='stats'>");

            out.println("<div class='stat-card'>");

            out.println(
                    "<h3>Total Appointments</h3>"
            );

            out.println(
                    "<div class='number'>" + total + "</div>"
            );

            out.println("</div>");

            out.println("<div class='stat-card today-card'>");

            out.println(
                    "<h3>Today's Appointments</h3>"
            );

            out.println(
                    "<div class='number'>" + todayAppointments + "</div>"
            );

            out.println("</div>");

            out.println("<div class='stat-card pending-card'>");

            out.println(
                    "<h3>Pending</h3>"
            );

            out.println(
                    "<div class='number'>" + pending + "</div>"
            );

            out.println("</div>");

            out.println("<div class='stat-card confirmed-card'>");

            out.println(
                    "<h3>Confirmed</h3>"
            );

            out.println(
                    "<div class='number'>" + confirmed + "</div>"
            );

            out.println("</div>");

            out.println("<div class='stat-card completed-card'>");

            out.println(
                    "<h3>Completed</h3>"
            );

            out.println(
                    "<div class='number'>" + completed + "</div>"
            );

            out.println("</div>");

            out.println("<div class='stat-card cancelled-card'>");

            out.println(
                    "<h3>Cancelled</h3>"
            );

            out.println(
                    "<div class='number'>" + cancelled + "</div>"
            );

            out.println("</div>");

            out.println(
                    "<a href='PatientListServlet' class='stat-link'>"
            );

            out.println("<div class='stat-card patient-card'>");

            out.println(
                    "<h3>Total Patients</h3>"
            );

            out.println(
                    "<div class='number'>" + totalPatients + "</div>"
            );

            out.println("</div>");

            out.println("</a>");

            out.println(
                    "<a href='MedicalVisitListServlet' class='stat-link'>"
            );

            out.println("<div class='stat-card visit-card'>");

            out.println(
                    "<h3>Total Medical Visits</h3>"
            );

            out.println(
                    "<div class='number'>" + totalMedicalVisits + "</div>"
            );

            out.println("</div>");

            out.println("</a>");

            out.println("</div>");

            out.println("<div class='charts'>");

            out.println("<div class='chart-card'>");

            out.println(
                    "<h2>Appointment Status</h2>"
            );

            out.println("<div class='chart-box'>");

            out.println(
                    "<canvas id='statusChart'></canvas>"
            );

            out.println("</div>");

            out.println("</div>");

            out.println("<div class='chart-card'>");

            out.println(
                    "<h2>Doctor-wise Appointments</h2>"
            );

            out.println("<div class='chart-box'>");

            out.println(
                    "<canvas id='doctorChart'></canvas>"
            );

            out.println("</div>");

            out.println("</div>");

            out.println("<div class='chart-card'>");

            out.println(
                    "<h2>Patient Gender</h2>"
            );

            out.println("<div class='chart-box'>");

            out.println(
                    "<canvas id='genderChart'></canvas>"
            );

            out.println("</div>");

            out.println("</div>");

            out.println("</div>");

            out.println("<div class='quick-actions'>");

            out.println(
                    "<h2>Quick Actions</h2>"
            );

            out.println("<div class='quick-grid'>");

            out.println(
                    "<a href='patient-entry.html' class='quick-btn add-patient-btn'>Add Patient</a>"
            );

            out.println(
                    "<a href='MedicalVisitEntryServlet' class='quick-btn add-visit-btn'><i class=\'fa-solid fa-plus\'></i> Add Medical Visit</a>"
            );

            out.println(
                    "<a href='PatientListServlet' class='quick-btn manage-patient-btn'><i class=\'fa-solid fa-users\'></i> Patient Management</a>"
            );

            out.println(
                    "<a href='MedicalVisitListServlet' class='quick-btn manage-visit-btn'><i class=\'fa-solid fa-notes-medical\'></i> Medical Visits</a>"
            );

            out.println("</div>");

            out.println("</div>");

            out.println("<div class='section-box'>");

            out.println("<div class='section-header'>");

            out.println(
                    "<h2>Recent Patients</h2>"
            );

            out.println(
                    "<span class='date-label'>Latest 5 Registrations</span>"
            );

            out.println("</div>");

            if (!recentPatientsRs.isBeforeFirst()) {

                out.println(
                        "<div class='no-data'>No patient records found.</div>"
                );

            } else {

                out.println("<table>");

                out.println("<tr>");

                out.println("<th>Patient ID</th>");
                out.println("<th>Patient Name</th>");
                out.println("<th>Guardian / Parent</th>");
                out.println("<th>Age</th>");
                out.println("<th>Gender</th>");
                out.println("<th>Doctor</th>");
                out.println("<th>Registered On</th>");
                out.println("<th>Action</th>");

                out.println("</tr>");

                while (recentPatientsRs.next()) {

                    int patientId =
                            recentPatientsRs.getInt("id");

                    String patientName =
                            recentPatientsRs.getString("patient_name");

                    String guardianName =
                            recentPatientsRs.getString("guardian_name");

                    double age =
                            recentPatientsRs.getDouble("age");

                    String gender =
                            recentPatientsRs.getString("gender");

                    String doctor =
                            recentPatientsRs.getString("selected_doctor");

                    String registeredOn =
                            String.valueOf(
                                    recentPatientsRs.getTimestamp("created_at")
                            );

                    if (guardianName == null || guardianName.trim().isEmpty()) {
                        guardianName = "Not Provided";
                    }

                    if (gender == null || gender.trim().isEmpty()) {
                        gender = "Not Provided";
                    }

                    if (doctor == null || doctor.trim().isEmpty()) {
                        doctor = "Not Provided";
                    }

                    out.println("<tr>");

                    out.println(
                            "<td>" + patientId + "</td>"
                    );

                    out.println(
                            "<td>" + escapeHtml(patientName) + "</td>"
                    );

                    out.println(
                            "<td>" + escapeHtml(guardianName) + "</td>"
                    );

                    out.println(
                            "<td>" + age + "</td>"
                    );

                    out.println(
                            "<td>" + escapeHtml(gender) + "</td>"
                    );

                    out.println(
                            "<td>" + escapeHtml(doctor) + "</td>"
                    );

                    out.println(
                            "<td>" + registeredOn + "</td>"
                    );

                    out.println(
                            "<td><a href='PatientViewServlet?id=" +
                            patientId +
                            "' class='view-btn'>View</a></td>"
                    );

                    out.println("</tr>");
                }

                out.println("</table>");
            }

            out.println("</div>");

            out.println("<div class='section-box'>");

            out.println("<div class='section-header'>");

            out.println(
                    "<h2>Today's Appointments</h2>"
            );

            out.println(
                    "<span class='date-label'>Today's Schedule</span>"
            );

            out.println("</div>");

            if (!todayListRs.isBeforeFirst()) {

                out.println(
                        "<div class='no-data'>No appointments scheduled for today.</div>"
                );

            } else {

                out.println("<table>");

                out.println("<tr>");

                out.println("<th>ID</th>");
                out.println("<th>Patient Name</th>");
                out.println("<th>Doctor</th>");
                out.println("<th>Time</th>");
                out.println("<th>Status</th>");
                out.println("<th>Update</th>");

                out.println("</tr>");

                while (todayListRs.next()) {

                    int appointmentId =
                            todayListRs.getInt("id");

                    String status =
                            todayListRs.getString("status");

                    String statusClass =
                            "default-status";

                    if ("Pending".equals(status)) {
                        statusClass = "pending";
                    }

                    if ("Confirmed".equals(status)) {
                        statusClass = "confirmed";
                    }

                    if ("Completed".equals(status)) {
                        statusClass = "completed";
                    }

                    if ("Cancelled".equals(status)) {
                        statusClass = "cancelled";
                    }

                    out.println("<tr>");

                    out.println(
                            "<td>" + appointmentId + "</td>"
                    );

                    out.println(
                            "<td>" +
                            escapeHtml(
                                    todayListRs.getString("patient_name")
                            ) +
                            "</td>"
                    );

                    out.println(
                            "<td>" +
                            escapeHtml(
                                    todayListRs.getString("doctor")
                            ) +
                            "</td>"
                    );

                    out.println(
                            "<td>" +
                            todayListRs.getTime("appointment_time") +
                            "</td>"
                    );

                    out.println(
                            "<td><span class='status " +
                            statusClass +
                            "'>" +
                            escapeHtml(status) +
                            "</span></td>"
                    );

                    out.println("<td>");

                    out.println(
                            "<form action='UpdateAppointmentStatusServlet' method='post' class='update-form'>"
                    );

                    out.println(
                            "<input type='hidden' name='appointmentId' value='" +
                            appointmentId +
                            "'>"
                    );

                    out.println(
                            "<select name='status' class='update-select'>"
                    );

                    out.println(
                            "<option value='Pending'" +
                            ("Pending".equals(status) ? " selected" : "") +
                            ">Pending</option>"
                    );

                    out.println(
                            "<option value='Confirmed'" +
                            ("Confirmed".equals(status) ? " selected" : "") +
                            ">Confirmed</option>"
                    );

                    out.println(
                            "<option value='Completed'" +
                            ("Completed".equals(status) ? " selected" : "") +
                            ">Completed</option>"
                    );

                    out.println(
                            "<option value='Cancelled'" +
                            ("Cancelled".equals(status) ? " selected" : "") +
                            ">Cancelled</option>"
                    );

                    out.println("</select>");

                    out.println(
                            "<button type='submit' class='update-btn'>Update</button>"
                    );

                    out.println("</form>");

                    out.println("</td>");

                    out.println("</tr>");
                }

                out.println("</table>");
            }

            out.println("</div>");

            out.println("<div class='actions'>");

            out.println(
                    "<a href='AdminAppointmentsServlet' class='btn primary-btn'><i class=\'fa-solid fa-calendar-check\'></i> View All Appointments</a>"
            );

            out.println(
                    "<a href='PatientListServlet' class='btn primary-btn'><i class=\'fa-solid fa-users\'></i> Patient Management</a>"
            );

            out.println(
                    "<a href='MedicalVisitListServlet' class='btn primary-btn'><i class=\'fa-solid fa-notes-medical\'></i> Medical Visits</a>"
            );

            out.println(
                    "<a href='AdminLogoutServlet' class='btn logout-btn'><i class=\'fa-solid fa-right-from-bracket\'></i> Logout</a>"
            );

            out.println("</div>");

            out.println("</main>");

                                    out.println("<footer>");
            out.println("<p style='margin:0; font-size:13px; color:#ffffff; font-weight:700;'>&copy; KORDE MULTISPECIALITY MOTHER & CHILD CARE UNIT | Admin Patient Registration System</p>");
            out.println("<p style='margin:4px 0 0; font-size:12px; color:#bfeaf4;'>Warud, District Amravati, Maharashtra | Hospital Reg. No.: WMC/NCR-95/2023</p>");
            out.println("</footer>");

            String doctorLabels = toJsStringArray(doctorCounts.keySet());
            String doctorData = toJsIntArray(doctorCounts.values());
            String genderLabels = toJsStringArray(genderCounts.keySet());
            String genderData = toJsIntArray(genderCounts.values());

            out.println("<script>");
            out.println("function renderSingleChart(id, config) {");
            out.println("    try {");
            out.println("        var canvas = document.getElementById(id);");
            out.println("        if (!canvas) return;");
            out.println("        if (window.Chart && typeof window.Chart.getChart === 'function') {");
            out.println("            var existing = window.Chart.getChart(canvas);");
            out.println("            if (existing) { existing.destroy(); }");
            out.println("        }");
            out.println("        new Chart(canvas, config);");
            out.println("    } catch (e) { console.error('Error rendering chart ' + id + ':', e); }");
            out.println("}");
            out.println("function initAdminCharts() {");
            out.println("    if (typeof Chart === 'undefined') {");
            out.println("        console.error('Chart.js library is missing or failed to load.');");
            out.println("        return;");
            out.println("    }");
            out.println("    renderSingleChart('statusChart', {");
            out.println("        type: 'doughnut',");
            out.println("        data: {");
            out.println("            labels: ['Pending', 'Confirmed', 'Completed', 'Cancelled'],");
            out.println("            datasets: [{");
            out.println("                data: [" + pending + ", " + confirmed + ", " + completed + ", " + cancelled + "],");
            out.println("                backgroundColor: ['#d69e2e', '#25855a', '#3182ce', '#c53030'],");
            out.println("                borderWidth: 1");
            out.println("            }]");
            out.println("        },");
            out.println("        options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { position: 'bottom' } } }");
            out.println("    });");
            out.println("    renderSingleChart('doctorChart', {");
            out.println("        type: 'bar',");
            out.println("        data: {");
            out.println("            labels: " + doctorLabels + ",");
            out.println("            datasets: [{");
            out.println("                label: 'Appointments',");
            out.println("                data: " + doctorData + ",");
            out.println("                backgroundColor: '#0b6e8e',");
            out.println("                borderColor: '#075b75',");
            out.println("                borderWidth: 1");
            out.println("            }]");
            out.println("        },");
            out.println("        options: { responsive: true, maintainAspectRatio: false, scales: { y: { beginAtZero: true, ticks: { stepSize: 1 } } } }");
            out.println("    });");
            out.println("    renderSingleChart('genderChart', {");
            out.println("        type: 'doughnut',");
            out.println("        data: {");
            out.println("            labels: " + genderLabels + ",");
            out.println("            datasets: [{");
            out.println("                data: " + genderData + ",");
            out.println("                backgroundColor: ['#3182ce', '#d53f8c', '#805ad5', '#718096'],");
            out.println("                borderWidth: 1");
            out.println("            }]");
            out.println("        },");
            out.println("        options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { position: 'bottom' } } }");
            out.println("    });");
            out.println("}");
            out.println("if (document.readyState === 'complete' || document.readyState === 'interactive') {");
            out.println("    setTimeout(initAdminCharts, 50);");
            out.println("} else {");
            out.println("    document.addEventListener('DOMContentLoaded', initAdminCharts);");
            out.println("}");
            out.println("window.addEventListener('load', initAdminCharts);");
            out.println("</script>");

            out.println("</body>");

            out.println("</html>");

            recentPatientsRs.close();
            recentPatientsPs.close();

            todayListRs.close();
            todayListPs.close();

            con.close();

        } catch (Exception e) {

            e.printStackTrace();

            out.println(
                    "<h2>Unable to load dashboard.</h2>"
            );
        }
    }

    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String escapeJs(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", " ");
    }

    private String toJsStringArray(Iterable<String> items) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (String item : items) {
            if (!first) sb.append(",");
            String clean = (item == null || item.trim().isEmpty()) ? "Unspecified" : escapeJs(item);
            sb.append("'").append(clean).append("'");
            first = false;
        }
        sb.append("]");
        return sb.toString();
    }

    private String toJsIntArray(Iterable<Integer> items) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Integer item : items) {
            if (!first) sb.append(",");
            sb.append(item == null ? 0 : item);
            first = false;
        }
        sb.append("]");
        return sb.toString();
    }
}
