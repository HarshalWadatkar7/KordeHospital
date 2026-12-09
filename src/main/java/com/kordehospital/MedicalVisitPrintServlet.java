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

@WebServlet("/MedicalVisitPrintServlet")
public class MedicalVisitPrintServlet extends HttpServlet {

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
                    "SELECT mv.id, mv.patient_id, mv.visit_date, " +
                    "mv.diagnosis, mv.prescription, mv.doctor_notes, " +
                    "p.patient_name, p.guardian_name, p.age, p.gender, " +
                    "p.blood_group, p.weight, p.mobile, p.address, " +
                    "p.selected_doctor " +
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

            String patientName =
                    rs.getString("patient_name");

            String guardianName =
                    rs.getString("guardian_name");

            double age =
                    rs.getDouble("age");

            String gender =
                    rs.getString("gender");

            String bloodGroup =
                    rs.getString("blood_group");

            double weight =
                    rs.getDouble("weight");

            String mobile =
                    rs.getString("mobile");

            String address =
                    rs.getString("address");

            String selectedDoctor =
                    rs.getString("selected_doctor");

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

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");

            out.println("<head>");

            out.println("<meta charset='UTF-8'>");

            out.println(
                    "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
            );

            out.println(
                    "<title>Medical Visit Record | KORDE MULTISPECIALITY HOSPITAL</title>"
            );

            out.println("<style>");

            out.println(
                    "*{box-sizing:border-box;margin:0;padding:0;}"
            );

            out.println(
                    "body{font-family:Arial,sans-serif;background:#f2f5f7;color:#222;}"
            );

            out.println(
                    ".page{max-width:900px;margin:30px auto;background:white;padding:35px;box-shadow:0 3px 15px #ccc;}"
            );

            out.println(
                    ".hospital{text-align:center;border-bottom:2px solid #075b75;padding-bottom:18px;margin-bottom:25px;}"
            );

            out.println(
                    ".hospital h1{color:#075b75;font-size:25px;margin-bottom:7px;}"
            );

            out.println(
                    ".hospital p{font-size:14px;margin-top:4px;}"
            );

            out.println(
                    ".title{text-align:center;font-size:24px;color:#333;margin-bottom:18px;}"
            );

            out.println(
                    ".visit-id{text-align:center;background:#eaf6f9;color:#075b75;font-weight:bold;padding:12px;border-radius:6px;margin-bottom:22px;}"
            );

            out.println(
                    ".section-title{color:#075b75;font-size:18px;margin:22px 0 12px;border-bottom:1px solid #ddd;padding-bottom:7px;}"
            );

            out.println(
                    ".details{display:grid;grid-template-columns:1fr 1fr;gap:12px;}"
            );

            out.println(
                    ".item{border:1px solid #ddd;padding:12px;border-radius:6px;background:#fbfdfe;}"
            );

            out.println(
                    ".full{grid-column:1 / -1;}"
            );

            out.println(
                    ".label{font-size:12px;color:#777;margin-bottom:4px;}"
            );

            out.println(
                    ".value{font-size:14px;font-weight:bold;word-break:break-word;line-height:1.6;}"
            );

            out.println(
                    ".print-area{text-align:center;margin-top:30px;}"
            );

            out.println(
                    ".print-btn{background:#0b6e8e;color:white;border:none;padding:12px 24px;border-radius:6px;font-size:15px;cursor:pointer;}"
            );

            out.println(
                    ".print-btn:hover{background:#075b75;}"
            );

            out.println(
                    ".back-btn{display:inline-block;background:#777;color:white;padding:12px 24px;border-radius:6px;text-decoration:none;font-size:15px;margin-left:8px;}"
            );

            out.println(
                    ".back-btn:hover{background:#555;}"
            );

            out.println(
                    ".footer{text-align:center;margin-top:30px;padding-top:18px;border-top:1px solid #ddd;font-size:12px;line-height:1.7;color:#555;}"
            );

            out.println(
                    "@media(max-width:700px){"
                    + ".page{margin:10px;padding:20px;}"
                    + ".details{grid-template-columns:1fr;}"
                    + ".full{grid-column:auto;}"
                    + ".print-btn,.back-btn{display:block;width:100%;margin:8px 0;}"
                    + "}"
            );

            out.println(
                    "@media print{"
                    + "body{background:white;}"
                    + ".page{margin:0;box-shadow:none;max-width:none;}"
                    + ".print-area{display:none;}"
                    + "}"
            );

            out.println("</style>");

            out.println("</head>");

            out.println("<body>");

            out.println("<div class='page'>");

            out.println("<div class='hospital'>");

            out.println(
                    "<h1>KORDE MULTISPECIALITY HOSPITAL & RESEARCH CENTER</h1>"
            );

            out.println(
                    "<p>Mother & Child Care Unit</p>"
            );

            out.println(
                    "<p>Warud, District Amravati, Maharashtra</p>"
            );

            out.println(
                    "<p>Hospital Reg. No.: WMC/NCR-95/2023</p>"
            );

            out.println("</div>");

            out.println(
                    "<div class='title'>Medical Visit Record</div>"
            );

            out.println(
                    "<div class='visit-id'>Visit ID: "
                    + visitId
                    + " | Patient ID: "
                    + patientId
                    + "</div>"
            );

            out.println(
                    "<div class='section-title'>Patient Information</div>"
            );

            out.println("<div class='details'>");

            out.println(
                    "<div class='item'>"
                    + "<div class='label'>Patient Name</div>"
                    + "<div class='value'>"
                    + patientName
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='item'>"
                    + "<div class='label'>Guardian / Parent</div>"
                    + "<div class='value'>"
                    + (guardianName == null || guardianName.isEmpty()
                            ? "Not Provided"
                            : guardianName)
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='item'>"
                    + "<div class='label'>Age</div>"
                    + "<div class='value'>"
                    + age
                    + " years</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='item'>"
                    + "<div class='label'>Gender</div>"
                    + "<div class='value'>"
                    + gender
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='item'>"
                    + "<div class='label'>Blood Group</div>"
                    + "<div class='value'>"
                    + (bloodGroup == null || bloodGroup.isEmpty()
                            ? "Not Provided"
                            : bloodGroup)
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='item'>"
                    + "<div class='label'>Weight</div>"
                    + "<div class='value'>"
                    + weight
                    + " kg</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='item'>"
                    + "<div class='label'>Contact Number</div>"
                    + "<div class='value'>"
                    + mobile
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='item'>"
                    + "<div class='label'>Selected Doctor</div>"
                    + "<div class='value'>"
                    + (selectedDoctor == null || selectedDoctor.isEmpty()
                            ? "Not Provided"
                            : selectedDoctor)
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='item full'>"
                    + "<div class='label'>Address</div>"
                    + "<div class='value'>"
                    + address
                    + "</div>"
                    + "</div>"
            );

            out.println("</div>");

            out.println(
                    "<div class='section-title'>Medical Visit Details</div>"
            );

            out.println("<div class='details'>");

            out.println(
                    "<div class='item'>"
                    + "<div class='label'>Visit Date</div>"
                    + "<div class='value'>"
                    + visitDate
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='item'>"
                    + "<div class='label'>Selected Doctor</div>"
                    + "<div class='value'>"
                    + (selectedDoctor == null || selectedDoctor.isEmpty()
                            ? "Not Provided"
                            : selectedDoctor)
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='item full'>"
                    + "<div class='label'>Diagnosis</div>"
                    + "<div class='value'>"
                    + (diagnosis == null || diagnosis.isEmpty()
                            ? "Not Provided"
                            : diagnosis)
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='item full'>"
                    + "<div class='label'>Prescription</div>"
                    + "<div class='value'>"
                    + (prescription == null || prescription.isEmpty()
                            ? "Not Provided"
                            : prescription)
                    + "</div>"
                    + "</div>"
            );

            out.println(
                    "<div class='item full'>"
                    + "<div class='label'>Doctor Notes</div>"
                    + "<div class='value'>"
                    + (doctorNotes == null || doctorNotes.isEmpty()
                            ? "Not Provided"
                            : doctorNotes)
                    + "</div>"
                    + "</div>"
            );

            out.println("</div>");

            out.println("<div class='print-area'>");

            out.println(
                    "<button class='print-btn' onclick='window.print()'>Print Medical Visit Record</button>"
            );

            out.println(
                    "<a href='MedicalVisitHistoryServlet?patientId="
                    + patientId
                    + "' class='back-btn'>Back to Medical Visit History</a>"
            );

            out.println("</div>");

            out.println("<div class='footer'>");

            out.println(
                    "<p>KORDE MULTISPECIALITY HOSPITAL & RESEARCH CENTER</p>"
            );

            out.println(
                    "<p>Mother & Child Care Unit | Warud, District Amravati, Maharashtra</p>"
            );

            out.println("</div>");

            out.println("</div>");

            out.println("</body>");

            out.println("</html>");

            rs.close();
            ps.close();
            con.close();

        } catch (NumberFormatException e) {

            out.println("<h2>Invalid Visit ID.</h2>");

        } catch (Exception e) {

            e.printStackTrace();

            out.println(
                    "<h2>Unable to load medical visit record.</h2>"
            );
        }
    }
}