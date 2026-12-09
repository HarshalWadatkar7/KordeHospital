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

@WebServlet("/PatientEditServlet")
public class PatientEditServlet extends HttpServlet {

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

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");

            out.println("<head>");
            out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css'>");
            out.println("<link rel='stylesheet' href='css/admin-style.css'>");
            out.println("<script src='js/main.js'></script>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Edit Patient | KORDE MULTISPECIALITY HOSPITAL</title>");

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

            out.println("<div class='form-card'>");

            out.println(
                    "<h2>Edit Patient</h2>"
            );

            out.println(
                    "<div class='patient-id'>Patient ID: " + id + "</div>"
            );

            out.println(
                    "<form action='PatientEditServlet' method='post' id='editForm'>"
            );

            out.println(
                    "<input type='hidden' name='id' value='" + id + "'>"
            );

            out.println("<div class='form-grid'>");

            out.println("<div class='form-group'>");
            out.println("<label>Patient Name</label>");
            out.println(
                    "<input type='text' name='patientName' maxlength='100' value='"
                    + patientName
                    + "' required>"
            );
            out.println("</div>");

            out.println("<div class='form-group'>");
            out.println("<label>Guardian / Parent Name</label>");
            out.println(
                    "<input type='text' name='guardianName' maxlength='100' value='"
                    + guardianName
                    + "' required>"
            );
            out.println("</div>");

            out.println("<div class='form-group'>");
            out.println("<label>Age</label>");
            out.println(
                    "<input type='number' name='age' min='0' max='120' step='0.1' value='"
                    + age
                    + "' required>"
            );
            out.println("</div>");

            out.println("<div class='form-group'>");
            out.println("<label>Gender</label>");
            out.println("<select name='gender' required>");
            out.println("<option value=''>Select Gender</option>");
            out.println("<option value='Male'" + ("Male".equals(gender) ? " selected" : "") + ">Male</option>");
            out.println("<option value='Female'" + ("Female".equals(gender) ? " selected" : "") + ">Female</option>");
            out.println("<option value='Other'" + ("Other".equals(gender) ? " selected" : "") + ">Other</option>");
            out.println("</select>");
            out.println("</div>");

            out.println("<div class='form-group'>");
            out.println("<label>Blood Group</label>");
            out.println("<select name='bloodGroup'>");
            out.println("<option value=''>Select Blood Group</option>");
            out.println("<option value='A+'" + ("A+".equals(bloodGroup) ? " selected" : "") + ">A+</option>");
            out.println("<option value='A-'" + ("A-".equals(bloodGroup) ? " selected" : "") + ">A-</option>");
            out.println("<option value='B+'" + ("B+".equals(bloodGroup) ? " selected" : "") + ">B+</option>");
            out.println("<option value='B-'" + ("B-".equals(bloodGroup) ? " selected" : "") + ">B-</option>");
            out.println("<option value='O+'" + ("O+".equals(bloodGroup) ? " selected" : "") + ">O+</option>");
            out.println("<option value='O-'" + ("O-".equals(bloodGroup) ? " selected" : "") + ">O-</option>");
            out.println("<option value='AB+'" + ("AB+".equals(bloodGroup) ? " selected" : "") + ">AB+</option>");
            out.println("<option value='AB-'" + ("AB-".equals(bloodGroup) ? " selected" : "") + ">AB-</option>");
            out.println("</select>");
            out.println("</div>");

            out.println("<div class='form-group'>");
            out.println("<label>Weight (kg)</label>");
            out.println(
                    "<input type='number' name='weight' min='0.1' max='300' step='0.1' value='"
                    + weight
                    + "' required>"
            );
            out.println("</div>");

            out.println("<div class='form-group'>");
            out.println("<label>Contact Number</label>");
            out.println(
                    "<input type='tel' name='mobile' maxlength='10' value='"
                    + mobile
                    + "' required>"
            );
            out.println("</div>");

            out.println("<div class='form-group'>");
            out.println("<label>Selected Doctor</label>");
            out.println("<select name='selectedDoctor' required>");
            out.println("<option value=''>Select Doctor</option>");
            out.println("<option value='Dr. Ankush Ashokrao Korde'"
                    + ("Dr. Ankush Ashokrao Korde".equals(selectedDoctor) ? " selected" : "")
                    + ">Dr. Ankush Ashokrao Korde</option>");
            out.println("<option value='Dr. Shweta Ankush Korde'"
                    + ("Dr. Shweta Ankush Korde".equals(selectedDoctor) ? " selected" : "")
                    + ">Dr. Shweta Ankush Korde</option>");
            out.println("</select>");
            out.println("</div>");

            out.println("<div class='form-group'>");
            out.println("<label>Address</label>");
            out.println(
                    "<textarea name='address' maxlength='300' required>"
                    + address
                    + "</textarea>"
            );
            out.println("</div>");

            out.println("<div class='form-group'>");
            out.println("<label>Allergies</label>");
            out.println(
                    "<textarea name='allergies' maxlength='300'>"
                    + (allergies == null ? "" : allergies)
                    + "</textarea>"
            );
            out.println("</div>");

            out.println("<div class='form-group'>");
            out.println("<label>Medical History</label>");
            out.println(
                    "<textarea name='medicalHistory' maxlength='500'>"
                    + (medicalHistory == null ? "" : medicalHistory)
                    + "</textarea>"
            );
            out.println("</div>");

            out.println("<div class='form-group'>");
            out.println("<label>Current Problem</label>");
            out.println(
                    "<textarea name='currentProblem' maxlength='500'>"
                    + (currentProblem == null ? "" : currentProblem)
                    + "</textarea>"
            );
            out.println("</div>");

            out.println("<div class='form-actions'>");
            out.println("<button type='submit' class='submit-btn'><i class='fa-solid fa-floppy-disk'></i> Update Patient Record</button>");
            out.println("<a href='PatientListServlet' class='cancel-btn'><i class='fa-solid fa-users'></i> Back to Patient List</a>");
            out.println("</div>");

            out.println("</div>");

            out.println("</form>");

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

            out.println("<h2>Invalid Patient ID.</h2>");

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h2>Unable to load patient record.</h2>");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        try {

            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("admin") == null) {
                response.sendRedirect("admin-login.html");
                return;
            }

            int id = Integer.parseInt(request.getParameter("id"));

            String patientName = request.getParameter("patientName");
            String guardianName = request.getParameter("guardianName");
            double age = Double.parseDouble(request.getParameter("age"));
            String gender = request.getParameter("gender");
            String bloodGroup = request.getParameter("bloodGroup");
            double weight = Double.parseDouble(request.getParameter("weight"));
            String mobile = request.getParameter("mobile");
            String address = request.getParameter("address");
            String allergies = request.getParameter("allergies");
            String medicalHistory = request.getParameter("medicalHistory");
            String currentProblem = request.getParameter("currentProblem");
            String selectedDoctor = request.getParameter("selectedDoctor");

            if (patientName == null || patientName.trim().length() < 2 ||
                guardianName == null || guardianName.trim().length() < 2 ||
                age < 0 || age > 120 ||
                gender == null || gender.trim().isEmpty() ||
                weight <= 0 || weight > 300 ||
                mobile == null || !mobile.matches("[6-9][0-9]{9}") ||
                address == null || address.trim().length() < 5 ||
                selectedDoctor == null || selectedDoctor.trim().isEmpty()) {

                out.println("<h2>Invalid patient details.</h2>");
                return;
            }

            Connection con = DBConnection.getConnection();

            if (con == null) {
                out.println("<h2>Database connection failed.</h2>");
                return;
            }

            String sql =
                    "UPDATE patients SET " +
                    "patient_name=?, guardian_name=?, age=?, gender=?, blood_group=?, " +
                    "weight=?, address=?, mobile=?, allergies=?, medical_history=?, " +
                    "current_problem=?, selected_doctor=?, patient_category=? " +
                    "WHERE id=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, patientName.trim());
            ps.setString(2, guardianName.trim());
            ps.setDouble(3, age);
            ps.setString(4, gender);
            ps.setString(5, bloodGroup == null ? "" : bloodGroup);
            ps.setDouble(6, weight);
            ps.setString(7, address.trim());
            ps.setString(8, mobile);
            ps.setString(9, allergies == null ? "" : allergies.trim());
            ps.setString(10, medicalHistory == null ? "" : medicalHistory.trim());
            ps.setString(11, currentProblem == null ? "" : currentProblem.trim());
            ps.setString(12, selectedDoctor);
            String patientCategory = (age < 18.0) ? "Pediatric" : "Adult";
            ps.setString(13, patientCategory);
            ps.setInt(14, id);

            int updated = ps.executeUpdate();

            ps.close();
            con.close();

            if (updated > 0) {
                response.sendRedirect("PatientViewServlet?id=" + id);
            } else {
                out.println("<h2>Patient record was not updated.</h2>");
            }

        } catch (NumberFormatException e) {

            out.println("<h2>Please enter valid age and weight.</h2>");

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h2>Unable to update patient record.</h2>");
        }
    }
}
