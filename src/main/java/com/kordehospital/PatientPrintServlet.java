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

@WebServlet("/PatientPrintServlet")
public class PatientPrintServlet extends HttpServlet {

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
            String createdAt = String.valueOf(rs.getTimestamp("created_at"));

            rs.close();
            ps.close();

            int totalVisits = 0;
            String latestVisitDate = "No Visit";
            String latestDiagnosis = "No diagnosis recorded";

            String countSql =
                    "SELECT COUNT(*) FROM medical_visits WHERE patient_id = ?";

            PreparedStatement countPs = con.prepareStatement(countSql);
            countPs.setInt(1, id);

            ResultSet countRs = countPs.executeQuery();

            if (countRs.next()) {
                totalVisits = countRs.getInt(1);
            }

            countRs.close();
            countPs.close();

            String latestSql =
                    "SELECT visit_date, diagnosis " +
                    "FROM medical_visits " +
                    "WHERE patient_id = ? " +
                    "ORDER BY visit_date DESC, id DESC " +
                    "LIMIT 1";

            PreparedStatement latestPs = con.prepareStatement(latestSql);
            latestPs.setInt(1, id);

            ResultSet latestRs = latestPs.executeQuery();

            if (latestRs.next()) {

                latestVisitDate =
                        String.valueOf(latestRs.getDate("visit_date"));

                latestDiagnosis =
                        latestRs.getString("diagnosis");

                if (latestDiagnosis == null ||
                        latestDiagnosis.trim().isEmpty()) {

                    latestDiagnosis = "No diagnosis recorded";
                }
            }

            latestRs.close();
            latestPs.close();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");

            out.println("<head>");

            out.println("<meta charset='UTF-8'>");

            out.println(
                    "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
            );

            out.println(
                    "<title>Patient Medical Record | KORDE MULTISPECIALITY HOSPITAL</title>"
            );

            out.println("<style>");

            out.println(
                    "*{box-sizing:border-box;}"
            );

            out.println(
                    "body{font-family:Arial,sans-serif;background:white;color:#222;margin:0;padding:0;}"
            );

            out.println(
                    ".print-container{max-width:950px;margin:30px auto;padding:30px;border:1px solid #ddd;}"
            );

            out.println(
                    ".hospital{text-align:center;border-bottom:2px solid #075b75;padding-bottom:18px;margin-bottom:20px;}"
            );

            out.println(
                    ".hospital h1{margin:0;color:#075b75;font-size:28px;}"
            );

            out.println(
                    ".hospital h2{margin:7px 0;font-size:18px;color:#444;}"
            );

            out.println(
                    ".hospital p{margin:4px 0;font-size:14px;color:#555;}"
            );

            out.println(
                    ".record-title{text-align:center;font-size:23px;font-weight:bold;color:#075b75;margin:20px 0;}"
            );

            out.println(
                    ".patient-id{text-align:center;font-size:16px;font-weight:bold;background:#eef7fa;padding:10px;border:1px solid #c9e2e9;margin-bottom:20px;}"
            );

            out.println(
                    ".section-title{font-size:18px;font-weight:bold;color:#075b75;border-bottom:1px solid #ccc;padding-bottom:7px;margin-top:24px;margin-bottom:12px;}"
            );

            out.println(
                    "table{width:100%;border-collapse:collapse;margin-bottom:15px;}"
            );

            out.println(
                    "th,td{border:1px solid #ccc;padding:10px;text-align:left;vertical-align:top;font-size:14px;}"
            );

            out.println(
                    "th{width:28%;background:#f5f8f9;color:#444;}"
            );

            out.println(
                    ".summary{display:grid;grid-template-columns:1fr 1fr 1fr;gap:12px;margin-top:10px;}"
            );

            out.println(
                    ".summary-box{border:1px solid #ccc;padding:15px;text-align:center;}"
            );

            out.println(
                    ".summary-label{font-size:12px;color:#777;margin-bottom:7px;}"
            );

            out.println(
                    ".summary-value{font-size:18px;font-weight:bold;color:#075b75;line-height:1.4;word-break:break-word;}"
            );

            out.println(
                    ".visit-table th{width:auto;background:#075b75;color:white;}"
            );

            out.println(
                    ".visit-table td{font-size:13px;line-height:1.5;}"
            );

            out.println(
                    ".no-visit{text-align:center;padding:15px;background:#fff8e6;border:1px solid #ecd99c;color:#806000;font-size:14px;}"
            );

            out.println(
                    ".buttons{text-align:center;margin-top:30px;}"
            );

            out.println(
                    ".buttons button,.buttons a{display:inline-block;padding:11px 18px;margin:5px;border:none;border-radius:6px;text-decoration:none;background:#075b75;color:white;font-size:14px;cursor:pointer;}"
            );

            out.println(
                    ".buttons a{background:#777;}"
            );

            out.println(
                    ".footer{border-top:1px solid #ccc;margin-top:30px;padding-top:15px;text-align:center;font-size:12px;color:#666;line-height:1.7;}"
            );

            out.println(
                    "@media(max-width:800px){"
                    + ".print-container{padding:15px;margin:10px;border:none;}"
                    + ".summary{grid-template-columns:1fr;}"
                    + ".visit-table{display:block;overflow-x:auto;white-space:normal;}"
                    + "th,td{font-size:12px;padding:8px;}"
                    + ".hospital h1{font-size:22px;}"
                    + "}"
            );

            out.println(
                    "@media print{"
                    + "body{background:white;}"
                    + ".print-container{border:none;margin:0;max-width:none;padding:10px;}"
                    + ".buttons{display:none;}"
                    + ".visit-table{width:100%;}"
                    + "}"
            );

            out.println("</style>");

            out.println("</head>");

            out.println("<body>");

            out.println("<div class='print-container'>");

            out.println("<div class='hospital'>");

            out.println(
                    "<h1>KORDE MULTISPECIALITY HOSPITAL & RESEARCH CENTER</h1>"
            );

            out.println(
                    "<h2>Mother & Child Care Unit</h2>"
            );

            out.println(
                    "<p>Warud, District Amravati, Maharashtra</p>"
            );

            out.println(
                    "<p>Hospital Reg. No.: WMC/NCR-95/2023</p>"
            );

            out.println("</div>");

            out.println(
                    "<div class='record-title'>PATIENT MEDICAL RECORD</div>"
            );

            out.println(
                    "<div class='patient-id'>Patient ID: "
                    + id
                    + "</div>"
            );

            out.println(
                    "<div class='section-title'>Patient Information</div>"
            );

            out.println("<table>");

            out.println(
                    "<tr><th>Patient Name</th><td>"
                    + patientName
                    + "</td></tr>"
            );

            out.println(
                    "<tr><th>Guardian / Parent</th><td>"
                    + (guardianName == null || guardianName.isEmpty()
                            ? "Not Provided"
                            : guardianName)
                    + "</td></tr>"
            );

            out.println(
                    "<tr><th>Age</th><td>"
                    + age
                    + " years</td></tr>"
            );

            out.println(
                    "<tr><th>Gender</th><td>"
                    + gender
                    + "</td></tr>"
            );

            out.println(
                    "<tr><th>Blood Group</th><td>"
                    + (bloodGroup == null || bloodGroup.isEmpty()
                            ? "Not Provided"
                            : bloodGroup)
                    + "</td></tr>"
            );

            out.println(
                    "<tr><th>Weight</th><td>"
                    + weight
                    + " kg</td></tr>"
            );

            out.println(
                    "<tr><th>Contact Number</th><td>"
                    + mobile
                    + "</td></tr>"
            );

            out.println(
                    "<tr><th>Selected Doctor</th><td>"
                    + (selectedDoctor == null || selectedDoctor.isEmpty()
                            ? "Not Provided"
                            : selectedDoctor)
                    + "</td></tr>"
            );

            out.println(
                    "<tr><th>Address</th><td>"
                    + address
                    + "</td></tr>"
            );

            out.println(
                    "<tr><th>Registered On</th><td>"
                    + createdAt
                    + "</td></tr>"
            );

            out.println("</table>");

            out.println(
                    "<div class='section-title'>Medical Information</div>"
            );

            out.println("<table>");

            out.println(
                    "<tr><th>Allergies</th><td>"
                    + (allergies == null || allergies.isEmpty()
                            ? "None"
                            : allergies)
                    + "</td></tr>"
            );

            out.println(
                    "<tr><th>Medical History</th><td>"
                    + (medicalHistory == null || medicalHistory.isEmpty()
                            ? "None"
                            : medicalHistory)
                    + "</td></tr>"
            );

            out.println(
                    "<tr><th>Current Problem</th><td>"
                    + (currentProblem == null || currentProblem.isEmpty()
                            ? "Not Provided"
                            : currentProblem)
                    + "</td></tr>"
            );

            out.println("</table>");

            out.println(
                    "<div class='section-title'>Medical Visit Summary</div>"
            );

            out.println("<div class='summary'>");

            out.println(
                    "<div class='summary-box'>"
                    + "<div class='summary-label'>Total Medical Visits</div>"
                    + "<div class='summary-value'>"
                    + totalVisits
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='summary-box'>"
                    + "<div class='summary-label'>Latest Visit Date</div>"
                    + "<div class='summary-value'>"
                    + latestVisitDate
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='summary-box'>"
                    + "<div class='summary-label'>Latest Diagnosis</div>"
                    + "<div class='summary-value'>"
                    + latestDiagnosis
                    + "</div>"
                    + "</div>"
            );

            out.println("</div>");

            out.println(
                    "<div class='section-title'>Complete Medical Visit History</div>"
            );

            if (totalVisits > 0) {

                String visitSql =
                        "SELECT id, visit_date, diagnosis, prescription, doctor_notes " +
                        "FROM medical_visits " +
                        "WHERE patient_id = ? " +
                        "ORDER BY visit_date DESC, id DESC";

                PreparedStatement visitPs =
                        con.prepareStatement(visitSql);

                visitPs.setInt(1, id);

                ResultSet visitRs =
                        visitPs.executeQuery();

                out.println("<table class='visit-table'>");

                out.println("<tr>");

                out.println("<th>Visit ID</th>");
                out.println("<th>Visit Date</th>");
                out.println("<th>Diagnosis</th>");
                out.println("<th>Prescription</th>");
                out.println("<th>Doctor Notes</th>");

                out.println("</tr>");

                while (visitRs.next()) {

                    int visitId = visitRs.getInt("id");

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

                    out.println("</tr>");
                }

                out.println("</table>");

                visitRs.close();
                visitPs.close();

            } else {

                out.println(
                        "<div class='no-visit'>No medical visit has been recorded for this patient yet.</div>"
                );
            }

            out.println(
                    "<div class='section-title'>Record Note</div>"
            );

            out.println(
                    "<table>"
                    + "<tr><td>"
                    + "This record contains patient information, medical information and complete medical visit history available in the hospital system."
                    + "</td></tr>"
                    + "</table>"
            );

            out.println("<div class='buttons'>");

            out.println(
                    "<button onclick='window.print()'>Print Record</button>"
            );

            out.println(
                    "<a href='PatientViewServlet?id="
                    + id
                    + "'>Back to Patient Details</a>"
            );

            out.println("</div>");

            out.println("<div class='footer'>");

            out.println(
                    "<p>KORDE MULTISPECIALITY HOSPITAL & RESEARCH CENTER</p>"
            );

            out.println(
                    "<p>Mother & Child Care Unit | Warud, District Amravati, Maharashtra</p>"
            );

            out.println(
                    "<p>Hospital Reg. No.: WMC/NCR-95/2023</p>"
            );

            out.println("</div>");

            out.println("</div>");

            out.println("</body>");

            out.println("</html>");

            con.close();

        } catch (NumberFormatException e) {

            out.println("<h2>Invalid Patient ID.</h2>");

        } catch (Exception e) {

            e.printStackTrace();

            out.println(
                    "<h2>Unable to generate patient record.</h2>"
            );
        }
    }
}