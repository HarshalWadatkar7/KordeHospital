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

@WebServlet("/MedicalVisitEditServlet")
public class MedicalVisitEditServlet extends HttpServlet {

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
            idText = request.getParameter("visitId");
        }
        if (idText == null || idText.trim().isEmpty()) {
            idText = request.getParameter("visit_id");
        }

        if (idText == null || idText.trim().isEmpty()) {
            out.println("<h2>Invalid Visit ID.</h2>");
            return;
        }

        try {

            int visitId = Integer.parseInt(idText);

            Connection con = DBConnection.getConnection();

            if (con == null) {
                out.println("<h2>Database connection failed.</h2>");
                return;
            }

            String sql =
                    "SELECT mv.id, mv.patient_id, mv.visit_date, mv.diagnosis, " +
                    "mv.prescription, mv.doctor_notes, p.patient_name " +
                    "FROM medical_visits mv " +
                    "JOIN patients p ON mv.patient_id = p.id " +
                    "WHERE mv.id = ?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, visitId);

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {

                out.println("<h2>Medical visit record not found.</h2>");

                rs.close();
                ps.close();
                con.close();

                return;
            }

            int patientId = rs.getInt("patient_id");

            String patientName = rs.getString("patient_name");

            String visitDate = String.valueOf(rs.getDate("visit_date"));

            String diagnosis = rs.getString("diagnosis");

            String prescription = rs.getString("prescription");

            String doctorNotes = rs.getString("doctor_notes");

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
                    "<title>Edit Medical Visit | KORDE MULTISPECIALITY HOSPITAL</title>"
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

            out.println("<div class='form-card'>");
            out.println("<h2><i class='fa-solid fa-pen-to-square'></i> Edit Medical Visit</h2>");
            out.println("<p class='subtitle'>Update patient's clinical visit record #" + visitId + "</p>");

            out.println("<div class='details-box'>");
            out.println("<div class='details-row'><span class='label-text'>Visit ID:</span><span class='value-text'><span class='badge-id'>#" + visitId + "</span></span></div>");
            out.println("<div class='details-row'><span class='label-text'>Patient ID:</span><span class='value-text'>#" + patientId + "</span></div>");
            out.println("<div class='details-row'><span class='label-text'>Patient Name:</span><span class='value-text'>" + escapeHtml(patientName) + "</span></div>");
            out.println("</div>");

            out.println("<form action='MedicalVisitEditServlet' method='post' class='form-grid'>");
            out.println("<input type='hidden' name='id' value='" + visitId + "'>");
            out.println("<input type='hidden' name='patientId' value='" + patientId + "'>");

            out.println("<div class='form-group full-width'>");
            out.println("<label>Visit Date <span style='color:red;'>*</span></label>");
            out.println("<input type='date' name='visitDate' value='" + visitDate + "' required>");
            out.println("</div>");

            out.println("<div class='form-group full-width'>");
            out.println("<label>Diagnosis</label>");
            out.println("<textarea name='diagnosis' maxlength='500' placeholder='Enter diagnosis'>" + (diagnosis == null ? "" : escapeHtml(diagnosis)) + "</textarea>");
            out.println("</div>");

            out.println("<div class='form-group full-width'>");
            out.println("<label>Prescription & Treatment</label>");
            out.println("<textarea name='prescription' maxlength='1000' placeholder='Enter prescribed medicines or treatment'>" + (prescription == null ? "" : escapeHtml(prescription)) + "</textarea>");
            out.println("</div>");

            out.println("<div class='form-group full-width'>");
            out.println("<label>Doctor Notes</label>");
            out.println("<textarea name='doctorNotes' maxlength='1000' placeholder='Enter doctor notes'>" + (doctorNotes == null ? "" : escapeHtml(doctorNotes)) + "</textarea>");
            out.println("</div>");

            out.println("<div class='form-actions'>");
            out.println("<button type='submit' class='submit-btn'><i class='fa-solid fa-floppy-disk'></i> Update Medical Visit</button>");
            out.println("<a href='MedicalVisitHistoryServlet?patientId=" + patientId + "' class='cancel-btn'><i class='fa-solid fa-arrow-left'></i> Back to Visit History</a>");
            out.println("</div>");
            out.println("</form>");
            out.println("</div>");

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

            rs.close();
            ps.close();
            con.close();

        } catch (NumberFormatException e) {

            out.println("<h2>Invalid Visit ID.</h2>");

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h2>Unable to load medical visit record.</h2>");
        }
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

            int id =
                    Integer.parseInt(request.getParameter("id"));

            int patientId =
                    Integer.parseInt(request.getParameter("patientId"));

            String visitDate =
                    request.getParameter("visitDate");

            String diagnosis =
                    request.getParameter("diagnosis");

            String prescription =
                    request.getParameter("prescription");

            String doctorNotes =
                    request.getParameter("doctorNotes");

            if (visitDate == null || visitDate.trim().isEmpty()) {
                out.println("<h2>Please select visit date.</h2>");
                return;
            }

            Connection con = DBConnection.getConnection();

            if (con == null) {
                out.println("<h2>Database connection failed.</h2>");
                return;
            }

            String sql =
                    "UPDATE medical_visits SET " +
                    "visit_date=?, diagnosis=?, prescription=?, doctor_notes=? " +
                    "WHERE id=? AND patient_id=?";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, visitDate);
            ps.setString(2, diagnosis == null ? "" : diagnosis.trim());
            ps.setString(3, prescription == null ? "" : prescription.trim());
            ps.setString(4, doctorNotes == null ? "" : doctorNotes.trim());
            ps.setInt(5, id);
            ps.setInt(6, patientId);

            int updated =
                    ps.executeUpdate();

            ps.close();

            con.close();

            if (updated > 0) {

                response.sendRedirect(
                        "MedicalVisitHistoryServlet?patientId="
                        + patientId
                );

            } else {

                out.println("<h2>Medical visit record was not updated.</h2>");

                out.println(
                        "<a href='MedicalVisitHistoryServlet?patientId="
                        + patientId
                        + "'>Back to Medical Visit History</a>"
                );
            }

        } catch (NumberFormatException e) {

            out.println("<h2>Invalid Visit ID or Patient ID.</h2>");

        } catch (Exception e) {

            e.printStackTrace();

            out.println(
                    "<h2>Unable to update medical visit record.</h2>"
            );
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

