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

@WebServlet("/MedicalVisitEntryServlet")
public class MedicalVisitEntryServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("admin-login.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String patientIdText = request.getParameter("patientId");
        if (patientIdText == null || patientIdText.trim().isEmpty()) {
            patientIdText = request.getParameter("patient_id");
        }
        if (patientIdText == null || patientIdText.trim().isEmpty()) {
            patientIdText = request.getParameter("id");
        }

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
            out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css'>");
            out.println("<link rel='stylesheet' href='css/admin-style.css'>");
            out.println("<script src='js/main.js'></script>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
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
            out.println("<div class='form-card'>");
            out.println("<h2><i class='fa-solid fa-notes-medical'></i> Medical Visit Entry</h2>");
            out.println("<p class='subtitle'>Record clinical visit diagnosis, prescriptions & doctor notes</p>");
            out.println("<form action='MedicalVisitEntryServlet' method='post' class='form-grid'>");
            out.println("<div class='form-group'>");
            out.println("<label>Patient ID <span style='color:red;'>*</span></label>");
            out.println("<input type='number' name='patientId' min='1' value='" + (patientIdText == null ? "" : patientIdText) + "' placeholder='Enter Patient ID' required>");
            out.println("</div>");
            out.println("<div class='form-group'>");
            out.println("<label>Visit Date <span style='color:red;'>*</span></label>");
            out.println("<input type='date' name='visitDate' id='visitDate' required>");
            out.println("</div>");
            out.println("<div class='form-group full-width'>");
            out.println("<label>Diagnosis</label>");
            out.println("<textarea name='diagnosis' maxlength='500' placeholder='Enter clinical diagnosis'></textarea>");
            out.println("</div>");
            out.println("<div class='form-group full-width'>");
            out.println("<label>Prescription & Treatment</label>");
            out.println("<textarea name='prescription' maxlength='1000' placeholder='Enter prescribed medicines, dosage & treatment instructions'></textarea>");
            out.println("</div>");
            out.println("<div class='form-group full-width'>");
            out.println("<label>Doctor Notes</label>");
            out.println("<textarea name='doctorNotes' maxlength='1000' placeholder='Enter additional doctor notes or follow-up advice'></textarea>");
            out.println("</div>");
            out.println("<div class='form-actions'>");
            out.println("<button type='submit' class='submit-btn'><i class='fa-solid fa-floppy-disk'></i> Save Medical Visit</button>");
            out.println("<a href='PatientListServlet' class='cancel-btn'><i class='fa-solid fa-users'></i> Back to Patient Management</a>");
            out.println("</div>");
            out.println("</form>");
            out.println("</div>");
            out.println("</div>");

            out.println("<footer>");
            out.println("<p style='margin:0; font-size:13px; color:#ffffff; font-weight:700;'>&copy; KORDE MULTISPECIALITY MOTHER & CHILD CARE UNIT | Admin Patient Registration System</p>");
            out.println("<p style='margin:4px 0 0; font-size:12px; color:#bfeaf4;'>Warud, District Amravati, Maharashtra | Hospital Reg. No.: WMC/NCR-95/2023</p>");
            out.println("</footer>");

            out.println("<script>");
            out.println("document.getElementById('visitDate').value=new Date().toISOString().split('T')[0];");
            out.println("</script>");
            out.println("</body>");
            out.println("</html>");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("admin-login.html");
            return;
        }

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        try {
            int patientId = Integer.parseInt(request.getParameter("patientId"));
            String visitDate = request.getParameter("visitDate");
            String diagnosis = request.getParameter("diagnosis");
            String prescription = request.getParameter("prescription");
            String doctorNotes = request.getParameter("doctorNotes");

            Connection con = DBConnection.getConnection();

            if (con == null) {
                out.println("<h2>Database connection failed.</h2>");
                return;
            }

            String checkSql = "SELECT id FROM patients WHERE id = ?";
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setInt(1, patientId);
            ResultSet checkRs = checkPs.executeQuery();

            if (!checkRs.next()) {
                checkRs.close();
                checkPs.close();
                con.close();

                out.println("<!DOCTYPE html><html lang='en'><head><link rel='stylesheet' href='css/admin-style.css'></head><body>");
                out.println("<div class='container'><div class='success-card' style='border-top-color:#e53e3e;'>");
                out.println("<div class='success-icon' style='background:#ffe1e1; color:#c53030;'><i class='fa-solid fa-xmark'></i></div>");
                out.println("<h2>Patient ID #" + patientId + " Not Found</h2>");
                out.println("<p class='message'>Please enter a valid existing Patient ID from Patient Management.</p>");
                out.println("<div class='actions-flex'>");
                out.println("<a href='MedicalVisitEntryServlet' class='btn-act btn-primary'>Try Again</a>");
                out.println("<a href='PatientListServlet' class='btn-act btn-secondary'>View Patient List</a>");
                out.println("</div></div></div></body></html>");
                return;
            }

            checkRs.close();
            checkPs.close();

            String sql = "INSERT INTO medical_visits (patient_id, visit_date, diagnosis, prescription, doctor_notes) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, patientId);
            ps.setString(2, visitDate);
            ps.setString(3, diagnosis == null ? "" : diagnosis.trim());
            ps.setString(4, prescription == null ? "" : prescription.trim());
            ps.setString(5, doctorNotes == null ? "" : doctorNotes.trim());

            int rows = ps.executeUpdate();
            int visitId = 0;
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    visitId = keys.getInt(1);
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
            out.println("<title>Medical Visit Saved | KORDE MULTISPECIALITY HOSPITAL</title>");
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

            out.println("<div class='container'>");
            out.println("<div class='success-card'>");

            if (rows > 0) {
                out.println("<div class='success-icon'><i class='fa-solid fa-check'></i></div>");
                out.println("<h2>Medical Visit Saved Successfully</h2>");
                out.println("<p class='message'>Medical visit record has been attached to Patient #" + patientId + ".</p>");
                out.println("<div class='details-box'>");
                out.println("<div class='details-row'><span class='label-text'>Visit ID:</span><span class='value-text'><span class='badge-id'>#" + visitId + "</span></span></div>");
                out.println("<div class='details-row'><span class='label-text'>Patient ID:</span><span class='value-text'>#" + patientId + "</span></div>");
                out.println("<div class='details-row'><span class='label-text'>Visit Date:</span><span class='value-text'>" + visitDate + "</span></div>");
                out.println("</div>");

                out.println("<div class='actions-flex'>");
                out.println("<a href='MedicalVisitPrintServlet?id=" + visitId + "' class='btn-act btn-print'><i class='fa-solid fa-print'></i> Print Prescription Slip</a>");
                out.println("<a href='PatientViewServlet?id=" + patientId + "' class='btn-act btn-primary'><i class='fa-solid fa-eye'></i> View Patient Profile</a>");
                out.println("<a href='MedicalVisitEntryServlet?patientId=" + patientId + "' class='btn-act btn-secondary'><i class='fa-solid fa-notes-medical'></i> Add Another Visit</a>");
                out.println("<a href='AdminDashboardServlet' class='btn-act btn-secondary'><i class='fa-solid fa-gauge'></i> Back to Dashboard</a>");
                out.println("</div>");

            } else {
                out.println("<div class='success-icon' style='background:#ffe1e1; color:#c53030;'><i class='fa-solid fa-xmark'></i></div>");
                out.println("<h2>Medical Visit Could Not Be Saved</h2>");
                out.println("<div class='actions-flex'>");
                out.println("<a href='MedicalVisitEntryServlet?patientId=" + patientId + "' class='btn-act btn-primary'><i class='fa-solid fa-rotate-left'></i> Try Again</a>");
                out.println("</div>");
            }

            out.println("</div></div></body></html>");

        } catch (NumberFormatException e) {
            out.println("<h2>Invalid Patient ID.</h2>");
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h2>Unable to save medical visit.</h2>");
        }
    }
}
