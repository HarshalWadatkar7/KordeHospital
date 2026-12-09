package com.kordehospital;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/PatientEntryServlet")
public class PatientEntryServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String patientName = request.getParameter("patientName");
        String guardianName = request.getParameter("guardianName");
        String ageText = request.getParameter("age");
        String gender = request.getParameter("gender");
        String bloodGroup = request.getParameter("bloodGroup");
        String weightText = request.getParameter("weight");
        String mobile = request.getParameter("mobile");
        String address = request.getParameter("address");
        String allergies = request.getParameter("allergies");
        String medicalHistory = request.getParameter("medicalHistory");
        String currentProblem = request.getParameter("currentProblem");
        String selectedDoctor = request.getParameter("selectedDoctor");
        String patientCategory = request.getParameter("patientCategory");

        PrintWriter out = response.getWriter();

        try {

            if (patientName == null || patientName.trim().length() < 2) {
                out.println("<h2>Invalid patient name.</h2>");
                return;
            }

            if (guardianName == null || guardianName.trim().length() < 2) {
                out.println("<h2>Invalid guardian or parent name.</h2>");
                return;
            }

            if (gender == null || gender.trim().isEmpty()) {
                out.println("<h2>Please select gender.</h2>");
                return;
            }

            if (weightText == null || weightText.trim().isEmpty()) {
                out.println("<h2>Please enter weight.</h2>");
                return;
            }

            if (mobile == null || !mobile.matches("[6-9][0-9]{9}")) {
                out.println("<h2>Invalid contact number.</h2>");
                return;
            }

            if (address == null || address.trim().length() < 5) {
                out.println("<h2>Invalid address.</h2>");
                return;
            }

            if (selectedDoctor == null || selectedDoctor.trim().isEmpty()) {
                out.println("<h2>Please select a doctor.</h2>");
                return;
            }

            double age = Double.parseDouble(ageText);
            double weight = Double.parseDouble(weightText);

            if (age < 0 || age > 120) {
                out.println("<h2>Invalid age.</h2>");
                return;
            }

            if (weight <= 0 || weight > 300) {
                out.println("<h2>Invalid weight.</h2>");
                return;
            }

            String sql =
                    "INSERT INTO patients " +
                    "(patient_name, guardian_name, age, gender, blood_group, weight, address, mobile, allergies, medical_history, current_problem, selected_doctor, patient_category) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            Connection con = DBConnection.getConnection();

            if (con == null) {
                out.println("<h2>Database connection failed.</h2>");
                return;
            }

            PreparedStatement ps = con.prepareStatement(
                    sql,
                    java.sql.Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, patientName.trim());
            ps.setString(2, guardianName.trim());
            ps.setDouble(3, age);
            ps.setString(4, gender);
            ps.setString(5, bloodGroup);
            ps.setDouble(6, weight);
            ps.setString(7, address.trim());
            ps.setString(8, mobile);
            ps.setString(9, allergies == null ? "" : allergies.trim());
            ps.setString(10, medicalHistory == null ? "" : medicalHistory.trim());
            ps.setString(11, currentProblem == null ? "" : currentProblem.trim());
            ps.setString(12, selectedDoctor);
            // STRICT RULE: Age < 18 is Pediatric, Age >= 18 is Adult
            patientCategory = (age < 18.0) ? "Pediatric" : "Adult";
            ps.setString(13, patientCategory);

            int rows = ps.executeUpdate();

            int patientId = 0;

            if (rows > 0) {

                java.sql.ResultSet keys = ps.getGeneratedKeys();

                if (keys.next()) {
                    patientId = keys.getInt(1);
                }

                keys.close();
            }

            ps.close();
            con.close();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");
            out.println("<head>");
            out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css'>");
            out.println("<link rel='stylesheet' href='css/admin-style.css'>");
            out.println("<script src='js/main.js'></script>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Patient Registration Confirmation | KORDE MULTISPECIALITY HOSPITAL</title>");
            out.println("<style>");
            out.println("body{font-family:Arial,sans-serif;background:#f4f8fa;color:#333;margin:0;padding:0;}");
            out.println(".container{max-width:750px;margin:30px auto;padding:0 20px;}");
            out.println(".success-card{background:white;border-radius:16px;padding:35px 40px;box-shadow:0 6px 24px rgba(7,91,117,0.1);border-top:6px solid #075b75;text-align:center;}");
            out.println(".success-icon{width:64px;height:64px;background:#def7e8;color:#25855a;border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:30px;font-weight:bold;margin:0 auto 15px;}");
            out.println(".success-card h2{color:#075b75;font-size:24px;margin:0 0 6px;font-weight:800;}");
            out.println(".message{color:#666;font-size:14px;margin-bottom:25px;}");
            out.println(".details-box{background:#f8fafc;border:1px solid #e2e8f0;border-radius:12px;padding:20px 25px;text-align:left;margin-bottom:30px;}");
            out.println(".details-row{display:flex;justify-content:space-between;align-items:center;padding:12px 0;border-bottom:1px solid #e2e8f0;}");
            out.println(".details-row:last-child{border-bottom:none;}");
            out.println(".label-text{font-size:14px;color:#64748b;font-weight:600;}");
            out.println(".value-text{font-size:14px;color:#0f172a;font-weight:700;text-align:right;}");
            out.println(".badge-id{background:#075b75;color:white;padding:4px 12px;border-radius:6px;font-size:14px;font-weight:bold;}");
            out.println(".actions-flex{display:flex;justify-content:center;gap:12px;flex-wrap:wrap;margin-top:20px;}");
            out.println(".btn-act{padding:11px 20px;border-radius:8px;font-size:13px;font-weight:700;text-decoration:none;display:inline-flex;align-items:center;gap:7px;cursor:pointer;border:none;transition:0.2s;}");
            out.println(".btn-primary{background:#075b75;color:white;}");
            out.println(".btn-primary:hover{background:#054559;}");
            out.println(".btn-secondary{background:#e2e8f0;color:#334155;}");
            out.println(".btn-secondary:hover{background:#cbd5e1;}");
            out.println(".btn-print{background:#25855a;color:white;}");
            out.println(".btn-print:hover{background:#1c6846;}");
            out.println("@media print{header,footer,.actions-flex{display:none!important;}body{background:white;}.container{margin:0;max-width:100%;padding:0;}.success-card{box-shadow:none;border:1px solid #ccc;}}");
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
            out.println("<button type=\'button\' class=\'menu-toggle\' id=\'menuToggle\' onclick=\'toggleMobileMenu(event)\' aria-label=\'Toggle Navigation\'>");
            out.println("<i class=\'fa-solid fa-bars\'></i>");
            out.println("</button>");
            out.println("<nav id=\'mainNav\'>");
            out.println("<a href=\'AdminDashboardServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-chart-line\'></i> Admin Dashboard</a>");
            out.println("<a href=\'AdminAppointmentsServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-calendar-check\'></i> Appointments</a>");
            out.println("<a href=\'PatientListServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-users\'></i> Patient Records</a>");
            out.println("<a href=\'patient-entry.html\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; background:rgba(255,255,255,0.22); border-radius:8px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-user-plus\'></i> New Patient Registration</a>");
            out.println("<a href=\'AdminContentServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-file-pen\'></i> Content Manager</a> <a href=\'MedicalVisitListServlet\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-notes-medical\'></i> Medical Visit Records</a>");
            out.println("<a href=\'index.html\' style=\'color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;\'><i class=\'fa-solid fa-house\'></i> Main Website Home</a>");
            out.println("<a href=\'AdminLogoutServlet\' style=\'background:white; color:#075b75; text-decoration:none; padding:7px 14px; border-radius:8px; font-size:13px; font-weight:700; display:inline-flex; align-items:center; gap:6px; margin-left:6px;\'><i class=\'fa-solid fa-right-from-bracket\'></i> Logout</a>");
            out.println("</nav>");
            out.println("</header>");
            out.println("<div class='container'>");

            out.println("<div class='success-card'>");

            if (rows > 0) {
                out.println("<div class='success-icon'><i class='fa-solid fa-check'></i></div>");
                out.println("<h2>Patient Registered Successfully</h2>");
                out.println("<p class='message'>Patient record has been saved to hospital database.</p>");

                out.println("<div class='details-box'>");
                out.println("<div class='details-row'><span class='label-text'>Patient ID:</span><span class='value-text'><span class='badge-id'>#" + patientId + "</span></span></div>");
                out.println("<div class='details-row'><span class='label-text'>Patient Name:</span><span class='value-text'>" + escapeHtml(patientName) + "</span></div>");
                out.println("<div class='details-row'><span class='label-text'>Guardian / Parent:</span><span class='value-text'>" + escapeHtml(guardianName) + "</span></div>");
                out.println("<div class='details-row'><span class='label-text'>Age:</span><span class='value-text'>" + age + " years</span></div>");
                out.println("<div class='details-row'><span class='label-text'>Gender:</span><span class='value-text'>" + escapeHtml(gender) + "</span></div>");
                out.println("<div class='details-row'><span class='label-text'>Blood Group:</span><span class='value-text'>" + (bloodGroup == null || bloodGroup.isEmpty() ? "Not Provided" : escapeHtml(bloodGroup)) + "</span></div>");
                out.println("<div class='details-row'><span class='label-text'>Weight:</span><span class='value-text'>" + weight + " kg</span></div>");
                out.println("<div class='details-row'><span class='label-text'>Contact Mobile:</span><span class='value-text'>" + escapeHtml(mobile) + "</span></div>");
                out.println("<div class='details-row'><span class='label-text'>Selected Doctor:</span><span class='value-text'>" + escapeHtml(selectedDoctor) + "</span></div>");
                out.println("<div class='details-row'><span class='label-text'>Address:</span><span class='value-text'>" + escapeHtml(address) + "</span></div>");
                out.println("</div>");

                out.println("<div class='actions-flex'>");
                out.println("<button onclick='window.print()' class='btn-act btn-print'><i class='fa-solid fa-print'></i> Print Registration Slip</button>");
                out.println("<a href='PatientViewServlet?id=" + patientId + "' class='btn-act btn-primary'><i class='fa-solid fa-eye'></i> View Patient Profile</a>");
                out.println("<a href='patient-entry.html' class='btn-act btn-secondary'><i class='fa-solid fa-user-plus'></i> Add Another Patient</a>");
                out.println("<a href='AdminDashboardServlet' class='btn-act btn-secondary'><i class='fa-solid fa-gauge'></i> Back to Dashboard</a>");
                out.println("</div>");

            } else {
                out.println("<div class='success-icon' style='background:#ffe1e1; color:#c53030;'><i class='fa-solid fa-xmark'></i></div>");
                out.println("<h2>Patient Registration Failed</h2>");
                out.println("<p class='message'>Patient record could not be saved.</p>");
                out.println("<div class='actions-flex'>");
                out.println("<a href='patient-entry.html' class='btn-act btn-primary'><i class='fa-solid fa-rotate-left'></i> Try Again</a>");
                out.println("</div>");
            }

            out.println("</div>");

            out.println("</div>");

                                    out.println("<footer>");
            out.println("<p style='margin:0; font-size:13px; color:#ffffff; font-weight:700;'>&copy; KORDE MULTISPECIALITY MOTHER & CHILD CARE UNIT | Admin Patient Registration System</p>");
            out.println("<p style='margin:4px 0 0; font-size:12px; color:#bfeaf4;'>Warud, District Amravati, Maharashtra | Hospital Reg. No.: WMC/NCR-95/2023</p>");
            out.println("</footer>");

            out.println("</body>");
            out.println("</html>");

        } catch (NumberFormatException e) {

            out.println("<h2>Please enter valid age and weight.</h2>");

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h2>Unable to register patient.</h2>");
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
