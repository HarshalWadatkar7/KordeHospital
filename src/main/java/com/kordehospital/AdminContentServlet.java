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

@WebServlet("/AdminContentServlet")
public class AdminContentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("admin-login.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String tab = request.getParameter("tab");
        if (tab == null || tab.trim().isEmpty()) {
            tab = "blogs";
        }
        String msg = request.getParameter("msg");

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Content Manager | KORDE MULTISPECIALITY HOSPITAL</title>");
        out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css'>");
        out.println("<link rel='stylesheet' href='css/admin-style.css'>");
        out.println("<style>");
        out.println("*{box-sizing:border-box;margin:0;padding:0;}");
        out.println("body{font-family:Arial,sans-serif;background:#f4f8fa;color:#333;}");
        out.println(".content-container{max-width:1300px;margin:25px auto 50px;padding:0 20px;}");
        out.println(".tab-bar{display:flex;gap:12px;margin-bottom:25px;border-bottom:2px solid #e2e8f0;padding-bottom:12px;}");
        out.println(".tab-btn{display:inline-flex;align-items:center;gap:8px;padding:12px 24px;border-radius:10px;text-decoration:none;font-weight:700;font-size:15px;color:#475569;background:#ffffff;border:1px solid #cbd5e1;transition:all .2s;}");
        out.println(".tab-btn.active{background:#075b75;color:#ffffff;border-color:#075b75;box-shadow:0 4px 12px rgba(7,91,117,0.25);}");
        out.println(".card-box{background:#ffffff;border-radius:14px;padding:28px;box-shadow:0 4px 16px rgba(0,0,0,0.06);margin-bottom:30px;border:1px solid #e2e8f0;}");
        out.println(".form-grid{display:grid;grid-template-columns:repeat(2,1fr);gap:18px;}");
        out.println(".form-group{display:flex;flex-direction:column;gap:6px;}");
        out.println(".form-group.full{grid-column:span 2;}");
        out.println(".form-group label{font-size:13px;font-weight:700;color:#075b75;}");
        out.println(".form-group input,.form-group select,.form-group textarea{padding:10px 14px;border:1px solid #cbd5e1;border-radius:8px;font-size:14px;outline:none;}");
        out.println(".form-group input:focus,.form-group select:focus,.form-group textarea:focus{border-color:#075b75;box-shadow:0 0 0 3px rgba(7,91,117,0.15);}");
        out.println(".submit-btn{background:#0d9488;color:#ffffff;font-size:15px;font-weight:700;padding:12px 28px;border:none;border-radius:8px;cursor:pointer;display:inline-flex;align-items:center;gap:8px;transition:all .2s;margin-top:10px;}");
        out.println(".submit-btn:hover{background:#0f766e;transform:translateY(-1px);}");
        out.println("table{width:100%;border-collapse:collapse;margin-top:15px;}");
        out.println("th,td{padding:12px 14px;text-align:left;border-bottom:1px solid #e2e8f0;font-size:13.5px;}");
        out.println("th{background:#f1f5f9;color:#075b75;font-weight:700;}");
        out.println(".del-btn{background:#fee2e2;color:#b91c1c;padding:6px 12px;border-radius:6px;text-decoration:none;font-weight:700;font-size:12px;border:1px solid #fca5a5;display:inline-flex;align-items:center;gap:5px;}");
        out.println(".del-btn:hover{background:#ef4444;color:#ffffff;}");
        out.println(".badge-tag{display:inline-block;padding:3px 10px;border-radius:12px;font-size:11.5px;font-weight:700;background:#e0f2fe;color:#0369a1;}");
        out.println(".alert-success{background:#def7ec;color:#03543f;padding:14px 20px;border-radius:8px;margin-bottom:20px;font-weight:600;display:flex;align-items:center;gap:8px;border:1px solid #84e1bc;}");
        out.println("@media(max-width:768px){.form-grid{grid-template-columns:1fr;}.form-group.full{grid-column:span 1;}.tab-bar{flex-direction:column;}}");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");

        // Top Navigation Header with official emblem logo
        out.println("<header style='background:#075b75; color:white; padding:10px 3%; display:flex; justify-content:space-between; align-items:center; position:sticky; top:0; z-index:1000; box-shadow:0 4px 16px rgba(0,0,0,0.12);'>");
        out.println("<div style='display:flex; align-items:center; gap:12px;'>");
        out.println("<div style='width:42px; height:42px; min-width:42px; max-width:42px; background:white; border-radius:10px; display:flex; align-items:center; justify-content:center; padding:2px; box-shadow:0 2px 8px rgba(0,0,0,0.15); flex-shrink:0;'>");
        out.println("<img src='images/korde-logo.png' alt='Korde Hospital Logo' style='width:36px; height:36px; max-width:36px; max-height:36px; object-fit:contain; display:block;'>");
        out.println("</div>");
        out.println("<div>");
        out.println("<h1 style='font-size:18px; font-weight:800; color:white; margin:0; text-transform:uppercase; letter-spacing:-0.2px;'>KORDE MULTISPECIALITY</h1>");
        out.println("<p style='font-size:11px; color:#bfeaf4; margin:1px 0 0; font-weight:600; text-transform:uppercase; letter-spacing:0.3px;'>MOTHER & CHILD CARE UNIT | Content Manager</p>");
        out.println("</div>");
        out.println("</div>");
        out.println("<nav id='mainNav'>");
        out.println("<a href='AdminDashboardServlet' style='color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;'><i class='fa-solid fa-chart-line'></i> Dashboard</a>");
        out.println("<a href='AdminAppointmentsServlet' style='color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;'><i class='fa-solid fa-calendar-check'></i> Appointments</a>");
        out.println("<a href='PatientListServlet' style='color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;'><i class='fa-solid fa-users'></i> Patients</a>");
        out.println("<a href='patient-entry.html' style='color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;'><i class='fa-solid fa-user-plus'></i> New Registration</a>");
        out.println("<a href='AdminContentServlet' style='color:#ffffff; text-decoration:none; padding:7px 11px; background:rgba(255,255,255,0.22); border-radius:8px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;'><i class='fa-solid fa-file-pen'></i> Content Manager</a>");
        out.println("<a href='index.html' style='color:#ffffff; text-decoration:none; padding:7px 11px; font-size:13px; font-weight:600; display:inline-flex; align-items:center; gap:6px;'><i class='fa-solid fa-house'></i> View Website</a>");
        out.println("<a href='AdminLogoutServlet' style='background:white; color:#075b75; text-decoration:none; padding:7px 14px; border-radius:8px; font-size:13px; font-weight:700; display:inline-flex; align-items:center; gap:6px; margin-left:6px;'><i class='fa-solid fa-right-from-bracket'></i> Logout</a>");
        out.println("</nav>");
        out.println("</header>");

        out.println("<div class='content-container'>");

        if ("blog_added".equals(msg)) {
            out.println("<div class='alert-success'><i class='fa-solid fa-circle-check'></i> New health blog article was published successfully! It is now live on the website.</div>");
        } else if ("service_added".equals(msg)) {
            out.println("<div class='alert-success'><i class='fa-solid fa-circle-check'></i> New hospital specialty service was added successfully!</div>");
        } else if ("deleted".equals(msg)) {
            out.println("<div class='alert-success'><i class='fa-solid fa-circle-check'></i> Item deleted successfully!</div>");
        }

        out.println("<div class='tab-bar'>");
        out.println("<a href='AdminContentServlet?tab=blogs' class='tab-btn " + ("blogs".equals(tab) ? "active" : "") + "'><i class='fa-solid fa-newspaper'></i> Health Blog Articles</a>");
        out.println("<a href='AdminContentServlet?tab=services' class='tab-btn " + ("services".equals(tab) ? "active" : "") + "'><i class='fa-solid fa-stethoscope'></i> Hospital Services & OPD</a>");
        out.println("<a href='AdminContentServlet?tab=gallery' class='tab-btn " + ("gallery".equals(tab) ? "active" : "") + "'><i class='fa-solid fa-images'></i> Facility Gallery Photos</a>");
        out.println("</div>");

        try (Connection con = DBConnection.getConnection()) {

            if ("blogs".equals(tab)) {
                // ADD BLOG FORM
                out.println("<div class='card-box'>");
                out.println("<h2 style='color:#075b75; margin-bottom:18px; display:flex; align-items:center; gap:10px;'><i class='fa-solid fa-pen-nib'></i> Add New Health Blog Article</h2>");
                out.println("<form action='AdminContentServlet' method='post'>");
                out.println("<input type='hidden' name='action' value='add_blog'>");
                out.println("<div class='form-grid'>");

                out.println("<div class='form-group full'>");
                out.println("<label>Blog Article Title *</label>");
                out.println("<input type='text' name='title' placeholder='e.g. Benefits of Suvarnaprashan for Child Immunity' required>");
                out.println("</div>");

                out.println("<div class='form-group'>");
                out.println("<label>Author / Doctor *</label>");
                out.println("<select name='author' required>");
                out.println("<option value='Dr. Ankush Ashokrao Korde (Child Specialist)'>Dr. Ankush Ashokrao Korde (Child Specialist)</option>");
                out.println("<option value='Dr. Shweta Ankush Korde (Gynaecologist & Physician)'>Dr. Shweta Ankush Korde (Gynaecologist & Physician)</option>");
                out.println("<option value='Dr. Paresh A. Korde (Neurosurgeon)'>Dr. Paresh A. Korde (Neurosurgeon)</option>");
                out.println("<option value='Korde Hospital Clinical Team'>Korde Hospital Clinical Team</option>");
                out.println("</select>");
                out.println("</div>");

                out.println("<div class='form-group'>");
                out.println("<label>Category *</label>");
                out.println("<select name='category' required>");
                out.println("<option value='Pediatric & Newborn Care'>Pediatric &amp; Newborn Care</option>");
                out.println("<option value='Ayurveda & Pediatric Immunity'>Ayurveda &amp; Pediatric Immunity</option>");
                out.println("<option value='Maternity & Gynaecology'>Maternity &amp; Gynaecology</option>");
                out.println("<option value='Child Nutrition & Growth'>Child Nutrition &amp; Growth</option>");
                out.println("<option value='General Healthcare & Prevention'>General Healthcare &amp; Prevention</option>");
                out.println("</select>");
                out.println("</div>");

                out.println("<div class='form-group'>");
                out.println("<label>Estimated Read Time</label>");
                out.println("<input type='text' name='read_time' value='5 Min Read'>");
                out.println("</div>");

                out.println("<div class='form-group'>");
                out.println("<label>Featured Cover Image URL</label>");
                out.println("<select name='image_url'>");
                out.println("<option value='images/slide-nicu-picu.jpg'>Pediatric ICU Facility (slide-nicu-picu.jpg)</option>");
                out.println("<option value='images/slide-maternity-suite.jpg'>Maternity & Labor Suite (slide-maternity-suite.jpg)</option>");
                out.println("<option value='images/slide-child-clinic.jpg'>Child Clinic & Play Area (slide-child-clinic.jpg)</option>");
                out.println("<option value='images/slide-building-day.jpg'>Hospital Campus (slide-building-day.jpg)</option>");
                out.println("<option value='images/slide-pharmacy-24x7.jpg'>24x7 Pharmacy (slide-pharmacy-24x7.jpg)</option>");
                out.println("<option value='images/hospital-facade.png'>Hospital Entrance (hospital-facade.png)</option>");
                out.println("</select>");
                out.println("</div>");

                out.println("<div class='form-group full'>");
                out.println("<label>Short Excerpt / Summary (Appears on blog card) *</label>");
                out.println("<textarea name='excerpt' rows='2' placeholder='Brief 1-2 sentence overview for the blog preview card...' required></textarea>");
                out.println("</div>");

                out.println("<div class='form-group full'>");
                out.println("<label>Full Blog Article Content / Guidance Details *</label>");
                out.println("<textarea name='content' rows='6' placeholder='Write complete detailed advice, recommendations, dosage, or medical explanations...' required></textarea>");
                out.println("</div>");

                out.println("</div>"); // form-grid
                out.println("<button type='submit' class='submit-btn'><i class='fa-solid fa-cloud-arrow-up'></i> Publish Health Blog Article</button>");
                out.println("</form>");
                out.println("</div>");

                // EXISTING BLOGS TABLE
                out.println("<div class='card-box'>");
                out.println("<h2 style='color:#075b75; margin-bottom:12px; display:flex; align-items:center; gap:10px;'><i class='fa-solid fa-list-check'></i> Published Health Blogs</h2>");
                out.println("<div style='overflow-x:auto;'>");
                out.println("<table>");
                out.println("<thead><tr><th>ID</th><th>Title</th><th>Category</th><th>Author</th><th>Read Time</th><th>Published Date</th><th>Actions</th></tr></thead>");
                out.println("<tbody>");

                String bSql = "SELECT id, title, category, author, read_time, created_at FROM hospital_blogs ORDER BY id DESC";
                try (PreparedStatement bps = con.prepareStatement(bSql); ResultSet brs = bps.executeQuery()) {
                    while (brs.next()) {
                        out.println("<tr>");
                        out.println("<td>#" + brs.getInt("id") + "</td>");
                        out.println("<td style='font-weight:700; color:#075b75; max-width:320px;'>" + brs.getString("title") + "</td>");
                        out.println("<td><span class='badge-tag'>" + brs.getString("category") + "</span></td>");
                        out.println("<td>" + brs.getString("author") + "</td>");
                        out.println("<td>" + brs.getString("read_time") + "</td>");
                        out.println("<td>" + brs.getTimestamp("created_at") + "</td>");
                        out.println("<td>");
                        out.println("<form action='AdminContentServlet' method='post' style='display:inline;' onsubmit=\"return confirm('Are you sure you want to delete this blog article?');\">");
                        out.println("<input type='hidden' name='action' value='delete_blog'>");
                        out.println("<input type='hidden' name='id' value='" + brs.getInt("id") + "'>");
                        out.println("<button type='submit' class='del-btn'><i class='fa-solid fa-trash'></i> Delete</button>");
                        out.println("</form>");
                        out.println("</td>");
                        out.println("</tr>");
                    }
                }
                out.println("</tbody></table>");
                out.println("</div></div>");

            } else if ("services".equals(tab)) {
                // ADD SERVICE FORM
                out.println("<div class='card-box'>");
                out.println("<h2 style='color:#075b75; margin-bottom:18px; display:flex; align-items:center; gap:10px;'><i class='fa-solid fa-folder-plus'></i> Add New Hospital Service & OPD Program</h2>");
                out.println("<form action='AdminContentServlet' method='post'>");
                out.println("<input type='hidden' name='action' value='add_service'>");
                out.println("<div class='form-grid'>");

                out.println("<div class='form-group'>");
                out.println("<label>Service Title *</label>");
                out.println("<input type='text' name='title' placeholder='e.g. Pediatric Vaccination & Immunization Clinic' required>");
                out.println("</div>");

                out.println("<div class='form-group'>");
                out.println("<label>Badge / Tag</label>");
                out.println("<input type='text' name='badge' value='Speciality'>");
                out.println("</div>");

                out.println("<div class='form-group'>");
                out.println("<label>FontAwesome Icon Class</label>");
                out.println("<select name='icon'>");
                out.println("<option value='fa-baby'>fa-baby (Pediatrics)</option>");
                out.println("<option value='fa-person-pregnant'>fa-person-pregnant (Maternity)</option>");
                out.println("<option value='fa-stethoscope'>fa-stethoscope (General OPD)</option>");
                out.println("<option value='fa-syringe'>fa-syringe (Vaccination)</option>");
                out.println("<option value='fa-prescription-bottle-medical'>fa-prescription-bottle-medical (Pharmacy)</option>");
                out.println("<option value='fa-brain'>fa-brain (Neurosurgery)</option>");
                out.println("<option value='fa-hospital'>fa-hospital (Inpatient / Hospital)</option>");
                out.println("</select>");
                out.println("</div>");

                out.println("<div class='form-group'>");
                out.println("<label>Subtitle / Department</label>");
                out.println("<input type='text' name='subtitle' placeholder='e.g. Department of Pediatrics & Child Health'>");
                out.println("</div>");

                out.println("<div class='form-group full'>");
                out.println("<label>Detailed Service Description *</label>");
                out.println("<textarea name='description' rows='4' placeholder='Explain service features, patient benefits, procedures, and doctor in charge...' required></textarea>");
                out.println("</div>");

                out.println("</div>");
                out.println("<button type='submit' class='submit-btn'><i class='fa-solid fa-plus-circle'></i> Add Hospital Service</button>");
                out.println("</form>");
                out.println("</div>");

                // EXISTING SERVICES TABLE
                out.println("<div class='card-box'>");
                out.println("<h2 style='color:#075b75; margin-bottom:12px; display:flex; align-items:center; gap:10px;'><i class='fa-solid fa-list-check'></i> Active Hospital Services</h2>");
                out.println("<div style='overflow-x:auto;'>");
                out.println("<table>");
                out.println("<thead><tr><th>ID</th><th>Service Name</th><th>Badge</th><th>Subtitle</th><th>Icon</th><th>Actions</th></tr></thead>");
                out.println("<tbody>");

                String sSql = "SELECT id, title, subtitle, badge, icon FROM hospital_services ORDER BY id ASC";
                try (PreparedStatement sps = con.prepareStatement(sSql); ResultSet srs = sps.executeQuery()) {
                    while (srs.next()) {
                        out.println("<tr>");
                        out.println("<td>#" + srs.getInt("id") + "</td>");
                        out.println("<td style='font-weight:700; color:#075b75;'><i class='fa-solid " + srs.getString("icon") + "' style='margin-right:8px; color:#0d9488;'></i>" + srs.getString("title") + "</td>");
                        out.println("<td><span class='badge-tag'>" + srs.getString("badge") + "</span></td>");
                        out.println("<td>" + srs.getString("subtitle") + "</td>");
                        out.println("<td><code>" + srs.getString("icon") + "</code></td>");
                        out.println("<td>");
                        out.println("<form action='AdminContentServlet' method='post' style='display:inline;' onsubmit=\"return confirm('Delete this service?');\">");
                        out.println("<input type='hidden' name='action' value='delete_service'>");
                        out.println("<input type='hidden' name='id' value='" + srs.getInt("id") + "'>");
                        out.println("<button type='submit' class='del-btn'><i class='fa-solid fa-trash'></i> Delete</button>");
                        out.println("</form>");
                        out.println("</td>");
                        out.println("</tr>");
                    }
                }
                out.println("</tbody></table>");
                out.println("</div></div>");

            } else if ("gallery".equals(tab)) {
                // ADD GALLERY PHOTO FORM
                out.println("<div class='card-box'>");
                out.println("<h2 style='color:#075b75; margin-bottom:18px; display:flex; align-items:center; gap:10px;'><i class='fa-solid fa-camera-retro'></i> Add Photo to Hospital Facility Showcase</h2>");
                out.println("<form action='AdminContentServlet' method='post'>");
                out.println("<input type='hidden' name='action' value='add_gallery'>");
                out.println("<div class='form-grid'>");

                out.println("<div class='form-group'>");
                out.println("<label>Photo Caption / Title *</label>");
                out.println("<input type='text' name='title' placeholder='e.g. Modern Pediatric ICU & Incubators' required>");
                out.println("</div>");

                out.println("<div class='form-group'>");
                out.println("<label>Image File / Path *</label>");
                out.println("<select name='image_url' required>");
                out.println("<option value='images/slide-building-day.jpg'>Modern Hospital Building (slide-building-day.jpg)</option>");
                out.println("<option value='images/slide-nicu-picu.jpg'>Pediatric ICU & Incubators (slide-nicu-picu.jpg)</option>");
                out.println("<option value='images/slide-maternity-suite.jpg'>Luxury Maternity Suite (slide-maternity-suite.jpg)</option>");
                out.println("<option value='images/slide-child-clinic.jpg'>Pediatric Clinic & Play Area (slide-child-clinic.jpg)</option>");
                out.println("<option value='images/slide-pharmacy-24x7.jpg'>24x7 Pharmacy & Emergency (slide-pharmacy-24x7.jpg)</option>");
                out.println("<option value='images/hospital-facade.png'>Hospital Entrance (hospital-facade.png)</option>");
                out.println("<option value='images/hospital-entrance-board.jpg'>Entrance Board (hospital-entrance-board.jpg)</option>");
                out.println("</select>");
                out.println("</div>");

                out.println("<div class='form-group'>");
                out.println("<label>Category</label>");
                out.println("<input type='text' name='category' value='Hospital Facilities'>");
                out.println("</div>");

                out.println("<div class='form-group'>");
                out.println("<label>Description / Note</label>");
                out.println("<input type='text' name='caption' placeholder='e.g. 24x7 emergency monitoring facility'>");
                out.println("</div>");

                out.println("</div>");
                out.println("<button type='submit' class='submit-btn'><i class='fa-solid fa-upload'></i> Save Facility Photo</button>");
                out.println("</form>");
                out.println("</div>");

                // EXISTING GALLERY PHOTOS
                out.println("<div class='card-box'>");
                out.println("<h2 style='color:#075b75; margin-bottom:16px;'><i class='fa-solid fa-images'></i> Facility Photos</h2>");
                out.println("<div style='display:grid; grid-template-columns:repeat(auto-fill, minmax(240px, 1fr)); gap:18px;'>");

                String gSql = "SELECT id, title, image_url, category, caption FROM hospital_gallery ORDER BY id DESC";
                try (PreparedStatement gps = con.prepareStatement(gSql); ResultSet grs = gps.executeQuery()) {
                    boolean hasGallery = false;
                    while (grs.next()) {
                        hasGallery = true;
                        out.println("<div style='border:1px solid #e2e8f0; border-radius:10px; overflow:hidden; background:#ffffff; box-shadow:0 2px 8px rgba(0,0,0,0.06);'>");
                        out.println("<img src='" + grs.getString("image_url") + "' alt='" + grs.getString("title") + "' style='width:100%; height:150px; object-fit:cover; display:block;'>");
                        out.println("<div style='padding:12px;'>");
                        out.println("<h4 style='font-size:14px; color:#075b75; margin-bottom:4px; font-weight:700;'>" + grs.getString("title") + "</h4>");
                        out.println("<p style='font-size:12px; color:#64748b; margin-bottom:8px;'>" + grs.getString("caption") + "</p>");
                        out.println("<form action='AdminContentServlet' method='post' onsubmit=\"return confirm('Delete this photo?');\">");
                        out.println("<input type='hidden' name='action' value='delete_gallery'>");
                        out.println("<input type='hidden' name='id' value='" + grs.getInt("id") + "'>");
                        out.println("<button type='submit' class='del-btn' style='width:100%; justify-content:center;'><i class='fa-solid fa-trash'></i> Remove Photo</button>");
                        out.println("</form>");
                        out.println("</div></div>");
                    }
                    if (!hasGallery) {
                        out.println("<p style='color:#64748b; font-size:14px;'>No extra gallery photos yet. Add one above!</p>");
                    }
                }
                out.println("</div></div>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<div style='color:red; padding:20px;'>Database error: " + e.getMessage() + "</div>");
        }

        out.println("</div>"); // content-container
        out.println("</body>");
        out.println("</html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("admin-login.html");
            return;
        }

        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        try (Connection con = DBConnection.getConnection()) {
            if ("add_blog".equals(action)) {
                String title = request.getParameter("title");
                String author = request.getParameter("author");
                String category = request.getParameter("category");
                String readTime = request.getParameter("read_time");
                String excerpt = request.getParameter("excerpt");
                String content = request.getParameter("content");
                String imageUrl = request.getParameter("image_url");

                String sql = "INSERT INTO hospital_blogs (title, author, category, read_time, excerpt, content, image_url, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'Published')";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, title);
                    ps.setString(2, author);
                    ps.setString(3, category);
                    ps.setString(4, readTime);
                    ps.setString(5, excerpt);
                    ps.setString(6, content);
                    ps.setString(7, imageUrl);
                    ps.executeUpdate();
                }
                response.sendRedirect("AdminContentServlet?tab=blogs&msg=blog_added");
                return;

            } else if ("delete_blog".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                String sql = "DELETE FROM hospital_blogs WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                response.sendRedirect("AdminContentServlet?tab=blogs&msg=deleted");
                return;

            } else if ("add_service".equals(action)) {
                String title = request.getParameter("title");
                String subtitle = request.getParameter("subtitle");
                String icon = request.getParameter("icon");
                String description = request.getParameter("description");
                String badge = request.getParameter("badge");

                String sql = "INSERT INTO hospital_services (title, subtitle, icon, description, badge, status) VALUES (?, ?, ?, ?, ?, 'Active')";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, title);
                    ps.setString(2, subtitle);
                    ps.setString(3, icon);
                    ps.setString(4, description);
                    ps.setString(5, badge);
                    ps.executeUpdate();
                }
                response.sendRedirect("AdminContentServlet?tab=services&msg=service_added");
                return;

            } else if ("delete_service".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                String sql = "DELETE FROM hospital_services WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                response.sendRedirect("AdminContentServlet?tab=services&msg=deleted");
                return;

            } else if ("add_gallery".equals(action)) {
                String title = request.getParameter("title");
                String imageUrl = request.getParameter("image_url");
                String category = request.getParameter("category");
                String caption = request.getParameter("caption");

                String sql = "INSERT INTO hospital_gallery (title, image_url, category, caption) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, title);
                    ps.setString(2, imageUrl);
                    ps.setString(3, category);
                    ps.setString(4, caption);
                    ps.executeUpdate();
                }
                response.sendRedirect("AdminContentServlet?tab=gallery&msg=service_added");
                return;

            } else if ("delete_gallery".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                String sql = "DELETE FROM hospital_gallery WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                response.sendRedirect("AdminContentServlet?tab=gallery&msg=deleted");
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("AdminContentServlet?tab=blogs&error=" + e.getMessage());
            return;
        }

        response.sendRedirect("AdminContentServlet");
    }
}
