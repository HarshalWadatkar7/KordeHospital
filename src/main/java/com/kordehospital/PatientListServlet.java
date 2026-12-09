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

@WebServlet("/PatientListServlet")
public class PatientListServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("admin-login.html");
            return;
        }

        String patientIdText = request.getParameter("patientId");
        String patientName = request.getParameter("patientName");
        String mobile = request.getParameter("mobile");
        String category = request.getParameter("category");

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        StringBuilder sql = new StringBuilder(
                "SELECT * FROM patients WHERE 1=1"
        );

        Integer patientId = null;

        try {

            if (patientIdText != null && !patientIdText.trim().isEmpty()) {
                patientId = Integer.parseInt(patientIdText.trim());
                sql.append(" AND id = ?");
            }

            if (patientName != null && !patientName.trim().isEmpty()) {
                sql.append(" AND patient_name LIKE ?");
            }

            if (mobile != null && !mobile.trim().isEmpty()) {
                sql.append(" AND mobile LIKE ?");
            }

            
        if ("pediatric".equalsIgnoreCase(category)) {
            sql.append(" AND (age < 18.0 OR patient_category = 'Pediatric')");
        } else if ("adult".equalsIgnoreCase(category)) {
            sql.append(" AND (age >= 18.0 OR patient_category = 'Adult')");
        }

        sql.append(" ORDER BY id DESC");

            Connection con = DBConnection.getConnection();

            if (con == null) {
                out.println("<h2>Database connection failed.</h2>");
                return;
            }

            PreparedStatement ps = con.prepareStatement(sql.toString());

            int index = 1;

            if (patientId != null) {
                ps.setInt(index++, patientId);
            }

            if (patientName != null && !patientName.trim().isEmpty()) {
                ps.setString(
                        index++,
                        "%" + patientName.trim() + "%"
                );
            }

            if (mobile != null && !mobile.trim().isEmpty()) {
                ps.setString(
                        index++,
                        "%" + mobile.trim() + "%"
                );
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
                    "<title>Patient Management | KORDE MULTISPECIALITY HOSPITAL</title>"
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

            out.println(
                    "<h2 class='title'>Patient Management</h2>"
            );

            
            // Database Category Filter Tabs
            int totalAll = 0;
            int totalPed = 0;
            int totalAd = 0;
            try (java.sql.Statement cstmt = con.createStatement()) {
                java.sql.ResultSet crs1 = cstmt.executeQuery("SELECT COUNT(*) FROM patients");
                if (crs1.next()) totalAll = crs1.getInt(1);
                crs1.close();
                java.sql.ResultSet crs2 = cstmt.executeQuery("SELECT COUNT(*) FROM patients WHERE age < 18.0 OR patient_category = 'Pediatric'");
                if (crs2.next()) totalPed = crs2.getInt(1);
                crs2.close();
                java.sql.ResultSet crs3 = cstmt.executeQuery("SELECT COUNT(*) FROM patients WHERE age >= 18.0 OR patient_category = 'Adult'");
                if (crs3.next()) totalAd = crs3.getInt(1);
                crs3.close();
            } catch(Exception ignored) {}

            out.println("<div style='display:flex; gap:12px; margin-bottom:22px; flex-wrap:wrap;'>");
            out.println("<a href='PatientListServlet' style='background:" + (category==null||category.isEmpty()?"#075b75":"#ffffff") + "; color:" + (category==null||category.isEmpty()?"#ffffff":"#075b75") + "; border:2px solid #075b75; padding:10px 18px; border-radius:10px; text-decoration:none; font-weight:700; font-size:14px; display:inline-flex; align-items:center; gap:8px;'><i class=\'fa-solid fa-users\'></i> All Patients (" + totalAll + ")</a>");
            out.println("<a href='PatientListServlet?category=pediatric' style='background:" + ("pediatric".equalsIgnoreCase(category)?"#0284c7":"#ffffff") + "; color:" + ("pediatric".equalsIgnoreCase(category)?"#ffffff":"#0284c7") + "; border:2px solid #0284c7; padding:10px 18px; border-radius:10px; text-decoration:none; font-weight:700; font-size:14px; display:inline-flex; align-items:center; gap:8px;'><i class=\'fa-solid fa-baby\'></i> 👶 Pediatric Database (" + totalPed + ")</a>");
            out.println("<a href='PatientListServlet?category=adult' style='background:" + ("adult".equalsIgnoreCase(category)?"#be185d":"#ffffff") + "; color:" + ("adult".equalsIgnoreCase(category)?"#ffffff":"#be185d") + "; border:2px solid #be185d; padding:10px 18px; border-radius:10px; text-decoration:none; font-weight:700; font-size:14px; display:inline-flex; align-items:center; gap:8px;'><i class=\'fa-solid fa-person-pregnant\'></i> Adult Database (" + totalAd + ")</a>");
            out.println("</div>");

            out.println("<div class='filter'>");

            out.println(
                    "<h3>Search Patients</h3>"
            );

            out.println(
                    "<form method='get' action='PatientListServlet'>"
            );

            out.println(
                    "<input type='text' name='patientId' placeholder='Patient ID' value='"
                    + (patientIdText == null ? "" : patientIdText)
                    + "'>"
            );

            out.println(
                    "<input type='text' name='patientName' placeholder='Patient Name' value='"
                    + (patientName == null ? "" : patientName)
                    + "'>"
            );

            out.println(
                    "<input type='text' name='mobile' placeholder='Contact Number' value='"
                    + (mobile == null ? "" : mobile)
                    + "'>"
            );

            out.println(
                    "<button type='submit'><i class='fa-solid fa-magnifying-glass'></i> Search</button>"
            );

            out.println(
                    "<a href='PatientListServlet' class='clear-btn'><i class='fa-solid fa-rotate-left'></i> Clear</a>"
            );

            out.println("</form>");

            out.println("</div>");

            out.println("<div class='table-box'>");

            out.println("<table style='min-width:1450px;'>");

            out.println("<tr>");

            out.println("<th>ID</th>");
            out.println("<th>Patient Name</th>");
            out.println("<th>Category</th>");
            out.println("<th>Guardian / Parent</th>");
            out.println("<th>Age</th>");
            out.println("<th>Gender</th>");
            out.println("<th>Blood Group</th>");
            out.println("<th>Weight (kg)</th>");
            out.println("<th>Contact Number</th>");
            out.println("<th>Selected Doctor</th>");
            out.println("<th>Allergies</th>");
            out.println("<th>Medical History</th>");
            out.println("<th>Current Problem</th>");
            out.println("<th>Address</th>");
            out.println("<th>Registered On</th>");
            out.println("<th>Action</th>");

            out.println("</tr>");

            boolean found = false;

            while (rs.next()) {

                found = true;

                int currentPatientId = rs.getInt("id");

                double age = rs.getDouble("age");

                String guardianName = rs.getString("guardian_name");
                String bloodGroup = rs.getString("blood_group");
                String allergies = rs.getString("allergies");
                String medicalHistory = rs.getString("medical_history");
                String currentProblem = rs.getString("current_problem");
                String selectedDoctor = rs.getString("selected_doctor");

                out.println("<tr>");

                out.println(
                        "<td>" + currentPatientId + "</td>"
                );

                out.println(
                        "<td class='text-cell'>"
                        + rs.getString("patient_name")
                        + "</td>"
                );

                String cat = rs.getString("patient_category");
                if (cat == null || cat.trim().isEmpty()) {
                    cat = (age < 18.0) ? "Pediatric" : "Adult";
                }
                String catBadge = ("Pediatric".equalsIgnoreCase(cat) || age < 18.0)
                        ? "<span style='background:#e0f2fe; color:#0369a1; padding:4px 9px; border-radius:6px; font-weight:700; font-size:12px; display:inline-flex; align-items:center; gap:5px; white-space:nowrap;'><i class=\'fa-solid fa-baby\'></i> Pediatric</span>"
                        : "<span style='background:#fdf2f8; color:#be185d; padding:4px 9px; border-radius:6px; font-weight:700; font-size:12px; display:inline-flex; align-items:center; gap:5px; white-space:nowrap;'><i class=\'fa-solid fa-person-pregnant\'></i> Adult</span>";

                out.println(
                        "<td>" + catBadge + "</td>"
                );

                out.println(
                        "<td class='text-cell'>"
                        + (guardianName == null || guardianName.trim().isEmpty()
                                ? "Not Provided"
                                : guardianName)
                        + "</td>"
                );

                out.println(
                        "<td>"
                        + age
                        + "</td>"
                );

                out.println(
                        "<td>"
                        + rs.getString("gender")
                        + "</td>"
                );

                out.println(
                        "<td>"
                        + (bloodGroup == null || bloodGroup.trim().isEmpty()
                                ? "Not Provided"
                                : bloodGroup)
                        + "</td>"
                );

                out.println(
                        "<td>"
                        + rs.getDouble("weight")
                        + "</td>"
                );

                out.println(
                        "<td>"
                        + rs.getString("mobile")
                        + "</td>"
                );

                out.println(
                        "<td class='doctor-cell'>"
                        + (selectedDoctor == null || selectedDoctor.trim().isEmpty()
                                ? "Not Provided"
                                : selectedDoctor)
                        + "</td>"
                );

                out.println(
                        "<td class='text-cell'>"
                        + (allergies == null || allergies.trim().isEmpty()
                                ? "None"
                                : allergies)
                        + "</td>"
                );

                out.println(
                        "<td class='text-cell'>"
                        + (medicalHistory == null || medicalHistory.trim().isEmpty()
                                ? "None"
                                : medicalHistory)
                        + "</td>"
                );

                out.println(
                        "<td class='text-cell'>"
                        + (currentProblem == null || currentProblem.trim().isEmpty()
                                ? "Not Provided"
                                : currentProblem)
                        + "</td>"
                );

                out.println(
                        "<td class='text-cell'>"
                        + rs.getString("address")
                        + "</td>"
                );

                out.println(
                        "<td>"
                        + rs.getTimestamp("created_at")
                        + "</td>"
                );

                out.println("<td class='action-cell'>");
                out.println("<div class='action-flex'>");
                out.println("<a href='PatientViewServlet?id=" + currentPatientId + "' class='btn-action view-btn'><i class='fa-solid fa-user'></i> Profile</a>");
                out.println("<a href='MedicalVisitHistoryServlet?patientId=" + currentPatientId + "' class='btn-action history-btn'><i class='fa-solid fa-notes-medical'></i> History</a>");
                out.println("<a href='PatientEditServlet?id=" + currentPatientId + "' class='btn-action edit-btn'><i class='fa-solid fa-pen-to-square'></i> Edit</a>");
                out.println("<a href='PatientPrintServlet?id=" + currentPatientId + "' class='btn-action print-btn'><i class='fa-solid fa-print'></i> Print</a>");
                out.println("<a href='PatientDeleteServlet?id=" + currentPatientId + "' class='btn-action delete-btn' onclick=\"return confirm('Are you sure you want to delete this patient record?');\"><i class='fa-solid fa-trash'></i> Delete</a>");
                out.println("</div>");
                out.println("</td>");

                out.println("</tr>");
            }

            if (!found) {

                out.println("<tr>");

                out.println(
                        "<td colspan='16' class='status-box'>No patients found.</td>"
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
                    "<a href='patient-entry.html' class='btn'>Add Patient</a>"
            );

            out.println(
                    "<a href='AdminLogoutServlet' class='btn logout-btn'><i class=\'fa-solid fa-right-from-bracket\'></i> Logout</a>"
            );

            out.println("</div>");

            out.println("</div>");

                                    out.println("<footer>");
            out.println("<p style='margin:0; font-size:13px; color:#ffffff; font-weight:700;'>&copy; KORDE MULTISPECIALITY MOTHER & CHILD CARE UNIT | Admin Patient Registration System</p>");
            out.println("<p style='margin:4px 0 0; font-size:12px; color:#bfeaf4;'>Warud, District Amravati, Maharashtra | Hospital Reg. No.: WMC/NCR-95/2023</p>");
            out.println("</footer>");


            out.println("</body>");

            out.println("</html>");

            rs.close();
            ps.close();
            con.close();

        } catch (NumberFormatException e) {

            out.println("<h2>Patient ID must be a number.</h2>");

            out.println(
                    "<a href='PatientListServlet'>Back to Patient List</a>"
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.setContentType("text/html;charset=UTF-8");

            out.println(
                    "<h2>Unable to load patient records.</h2>"
            );

            out.println(
                    "<a href='AdminDashboardServlet'>Back to Dashboard</a>"
            );
        }
    }
}
